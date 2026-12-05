package dev.envdiff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EnvDiffTest {

    @Test
    void ignoresCommentsAndBlankLines() {
        assertEquals(Set.of("A"), EnvDiff.parseKeys("# hi\n\nA=1\n"));
    }

    @Test
    void supportsExportPrefix() {
        assertEquals(Set.of("TOKEN"), EnvDiff.parseKeys("export TOKEN=abc"));
    }

    @Test
    void ignoresInvalidKeysAndLinesWithoutEquals() {
        assertEquals(Set.of("GOOD"), EnvDiff.parseKeys("1BAD=x\nnoequals\nGOOD=y"));
    }

    @Test
    void emptyValueStillCounts() {
        assertEquals(Set.of("EMPTY"), EnvDiff.parseKeys("EMPTY="));
    }

    @Test
    void handlesWindowsLineEndings() {
        assertEquals(Set.of("A", "B"), EnvDiff.parseKeys("A=1\r\nB=2\r\n"));
    }

    @Test
    void reportsMissingAndExtra() {
        Diff diff = EnvDiff.compare("A=\nB=\n", "B=1\nC=2\n");
        assertEquals(List.of("A"), diff.missing());
        assertEquals(List.of("C"), diff.extra());
        assertFalse(diff.isOk());
    }

    @Test
    void matchingFilesAreOk() {
        assertTrue(EnvDiff.compare("A=\n", "A=1\n").isOk());
    }
}
