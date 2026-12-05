package dev.envdiff;

import java.util.ArrayList;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Core parsing and comparison logic. Only variable names are ever inspected. */
public final class EnvDiff {

    private static final Pattern KEY = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");

    private EnvDiff() {}

    /**
     * Returns the sorted set of variable names defined in dotenv-style text.
     * Blank lines and comments are ignored, a leading {@code export} is allowed,
     * and values are deliberately never read or returned.
     */
    public static Set<String> parseKeys(String text) {
        Set<String> keys = new TreeSet<>();
        for (String raw : text.split("\\R")) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).stripLeading();
            }
            int eq = line.indexOf('=');
            if (eq < 0) {
                continue;
            }
            String key = line.substring(0, eq).strip();
            if (KEY.matcher(key).matches()) {
                keys.add(key);
            }
        }
        return keys;
    }

    /** Compares example text with real env text. */
    public static Diff compare(String exampleText, String envText) {
        Set<String> example = parseKeys(exampleText);
        Set<String> env = parseKeys(envText);

        Set<String> missing = new TreeSet<>(example);
        missing.removeAll(env);
        Set<String> extra = new TreeSet<>(env);
        extra.removeAll(example);

        return new Diff(new ArrayList<>(missing), new ArrayList<>(extra));
    }
}
