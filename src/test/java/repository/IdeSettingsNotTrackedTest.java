package repository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Guards against personal IntelliJ settings being committed.
 *
 * <p>Most files in {@code .idea/} differ per machine. For example, {@code misc.xml} names the
 * committer's own JDK, and every teammate without a JDK of that exact name then gets a
 * "JDK is missing" warning. {@code .gitignore} stops new files from being added, but it does not
 * stop a branch that diverged earlier from bringing them back on merge, or a forced
 * {@code git add -f}. This test catches both.
 */
class IdeSettingsNotTrackedTest {

    /**
     * The only .idea files that are the same on every machine and may be committed.
     */
    private static final Set<String> ALLOWED = Set.of(
            ".idea/.gitignore",
            ".idea/vcs.xml",
            ".idea/encodings.xml");

    @Test
    void onlyAllowlistedIdeFilesAreTracked() throws InterruptedException {
        List<String> tracked = gitTrackedPaths(".idea");
        assumeTrue(tracked != null, "git is not available here; skipping");

        List<String> offenders = tracked.stream()
                .filter(path -> !ALLOWED.contains(path))
                .collect(Collectors.toList());

        assertTrue(offenders.isEmpty(),
                "These personal IntelliJ files are tracked by git:\n  "
                        + String.join("\n  ", offenders)
                        + "\nThey differ per machine and break teammates' setups."
                        + " Stop tracking them (the files stay on your disk) with:\n"
                        + "    git rm --cached " + String.join(" ", offenders) + "\n"
                        + "Only " + ALLOWED + " may be committed.");
    }

    /**
     * Returns the paths git tracks under {@code dir}, or null if git can't be run here.
     */
    private static List<String> gitTrackedPaths(String dir) throws InterruptedException {
        try {
            Process process = new ProcessBuilder("git", "ls-files", "--", dir)
                    .redirectErrorStream(true)
                    .start();
            List<String> lines;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                lines = reader.lines().collect(Collectors.toList());
            }
            if (!process.waitFor(30, TimeUnit.SECONDS) || process.exitValue() != 0) {
                return null;
            }
            return lines;
        } catch (IOException e) {
            return null;
        }
    }
}
