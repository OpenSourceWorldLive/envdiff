package dev.envdiff;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/** Command-line interface for envdiff. */
public final class Main {

    static final String VERSION = "0.1.0";

    private Main() {}

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    /** Runs the CLI and returns the process exit code (0 ok, 1 diff found, 2 usage/file error). */
    static int run(String[] args, PrintStream out, PrintStream err) {
        String example = ".env.example";
        String env = ".env";
        boolean strict = false;
        boolean json = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--example" -> {
                    if (++i >= args.length) return usage(err, "--example needs a value");
                    example = args[i];
                }
                case "--env" -> {
                    if (++i >= args.length) return usage(err, "--env needs a value");
                    env = args[i];
                }
                case "--strict" -> strict = true;
                case "--json" -> json = true;
                case "--version" -> {
                    out.println("envdiff " + VERSION);
                    return 0;
                }
                case "-h", "--help" -> {
                    printHelp(out);
                    return 0;
                }
                default -> {
                    return usage(err, "unknown option: " + args[i]);
                }
            }
        }

        String exampleText;
        String envText;
        try {
            exampleText = Files.readString(Path.of(example), StandardCharsets.UTF_8);
            envText = Files.readString(Path.of(env), StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            err.println("envdiff: file not found: " + e.getFile());
            return 2;
        } catch (IOException e) {
            err.println("envdiff: could not read file: " + e.getMessage());
            return 2;
        }

        Diff diff = EnvDiff.compare(exampleText, envText);
        boolean failed = !diff.missing().isEmpty() || (strict && !diff.extra().isEmpty());

        if (json) {
            out.println("{");
            out.println("  \"missing\": " + jsonArray(diff.missing()) + ",");
            out.println("  \"extra\": " + jsonArray(diff.extra()) + ",");
            out.println("  \"ok\": " + !failed);
            out.println("}");
        } else {
            diff.missing().forEach(k -> out.println("MISSING  " + k));
            diff.extra().forEach(k -> out.println("EXTRA    " + k));
            if (diff.isOk()) {
                out.println("OK: env matches example");
            }
        }
        return failed ? 1 : 0;
    }

    // Variable names are validated as [A-Za-z0-9_], so no JSON escaping is needed.
    private static String jsonArray(List<String> items) {
        return items.stream().map(s -> "\"" + s + "\"").collect(Collectors.joining(", ", "[", "]"));
    }

    private static int usage(PrintStream err, String message) {
        err.println("envdiff: " + message);
        err.println("Try 'envdiff --help'.");
        return 2;
    }

    private static void printHelp(PrintStream out) {
        out.println("Usage: envdiff [options]");
        out.println();
        out.println("  --example <file>  template file (default: .env.example)");
        out.println("  --env <file>      real env file (default: .env)");
        out.println("  --strict          also fail on variables not listed in the example");
        out.println("  --json            print machine-readable JSON");
        out.println("  --version         print version");
        out.println("  -h, --help        show this help");
    }
}
