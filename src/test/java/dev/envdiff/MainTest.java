package dev.envdiff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainTest {

    @TempDir
    Path dir;

    private int run(String example, String env, String... flags) throws IOException {
        Path ex = dir.resolve("example");
        Path en = dir.resolve("env");
        Files.writeString(ex, example);
        Files.writeString(en, env);
        String[] args = new String[flags.length + 4];
        args[0] = "--example";
        args[1] = ex.toString();
        args[2] = "--env";
        args[3] = en.toString();
        System.arraycopy(flags, 0, args, 4, flags.length);
        return Main.run(args, new PrintStream(new ByteArrayOutputStream()), new PrintStream(new ByteArrayOutputStream()));
    }

    @Test
    void okWhenMatching() throws IOException {
        assertEquals(0, run("A=\n", "A=1\n"));
    }

    @Test
    void failsWhenMissing() throws IOException {
        assertEquals(1, run("A=\nB=\n", "A=1\n"));
    }

    @Test
    void extraOnlyFailsInStrictMode() throws IOException {
        assertEquals(0, run("A=\n", "A=1\nB=2\n"));
        assertEquals(1, run("A=\n", "A=1\nB=2\n", "--strict"));
    }

    @Test
    void missingFileReturnsTwo() {
        int code = Main.run(new String[] {"--example", "nope1", "--env", "nope2"},
                new PrintStream(new ByteArrayOutputStream()), new PrintStream(new ByteArrayOutputStream()));
        assertEquals(2, code);
    }

    @Test
    void jsonOutputContainsKeys() throws IOException {
        Path ex = dir.resolve("ex2");
        Path en = dir.resolve("en2");
        Files.writeString(ex, "A=\n");
        Files.writeString(en, "B=\n");
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        Main.run(new String[] {"--example", ex.toString(), "--env", en.toString(), "--json"},
                new PrintStream(buf), new PrintStream(new ByteArrayOutputStream()));
        String out = buf.toString();
        assertTrue(out.contains("\"missing\": [\"A\"]"));
        assertTrue(out.contains("\"extra\": [\"B\"]"));
    }
}
