package dev.envdiff;

import java.util.List;

/**
 * Result of comparing an example file against a real env file.
 *
 * @param missing variable names present in the example but absent from the env file
 * @param extra   variable names present in the env file but absent from the example
 */
public record Diff(List<String> missing, List<String> extra) {

    public boolean isOk() {
        return missing.isEmpty() && extra.isEmpty();
    }
}
