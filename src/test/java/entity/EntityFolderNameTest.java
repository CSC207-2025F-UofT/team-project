package entity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Guards against the old capitalized {@code Entity/} source folder coming back.
 *
 * <p>The {@code entity} package must live in a folder named exactly {@code entity}. On macOS and
 * Windows the file system ignores case, so {@code Entity/} and {@code entity/} look like one
 * folder on disk while git tracks them as two. A branch that diverged before the move can bring
 * {@code Entity/...} files back on merge without anyone noticing, so this test checks git's
 * tracked paths as well as the disk.
 */
class EntityFolderNameTest {

    private static final String EXPECTED = "entity";

    private static final String HOW_TO_FIX =
            "\nThe entity package must live in src/main/java/entity/ (or src/test/java/entity/),"
                    + " all lowercase. Move each file with, for example:\n"
                    + "    git mv src/main/java/Entity/Foo.java src/main/java/entity/Foo.java\n"
                    + "and make sure it starts with 'package entity;'.";

    @Test
    void gitTracksNoMiscasedEntityFolder() throws IOException, InterruptedException {
        List<String> tracked = gitTrackedPaths();
        assumeTrue(tracked != null, "git is not available here; skipping the tracked-path check");

        List<String> offenders = tracked.stream()
                .filter(EntityFolderNameTest::hasMiscasedEntitySegment)
                .collect(Collectors.toList());

        assertTrue(offenders.isEmpty(),
                "git tracks files under a wrongly-cased 'entity' folder:\n  "
                        + String.join("\n  ", offenders) + HOW_TO_FIX);
    }

    @Test
    void diskHasNoMiscasedEntityFolder() throws IOException {
        List<String> offenders = new ArrayList<>();
        for (String root : new String[] {"src/main/java", "src/test/java"}) {
            Path rootPath = Paths.get(root);
            if (!Files.isDirectory(rootPath)) {
                continue;
            }
            try (Stream<Path> dirs = Files.walk(rootPath)) {
                dirs.filter(Files::isDirectory)
                        .filter(dir -> dir.getFileName() != null)
                        .filter(dir -> isMiscasedEntity(dir.getFileName().toString()))
                        .forEach(dir -> offenders.add(dir.toString()));
            }
        }

        assertTrue(offenders.isEmpty(),
                "Found a wrongly-cased 'entity' folder on disk:\n  "
                        + String.join("\n  ", offenders)
                        + "\nOn macOS, rename it in two steps (Entity -> entity_tmp -> entity)."
                        + HOW_TO_FIX);
    }

    private static boolean hasMiscasedEntitySegment(String path) {
        if (!path.startsWith("src/")) {
            return false;
        }
        for (String segment : path.split("/")) {
            if (isMiscasedEntity(segment)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isMiscasedEntity(String name) {
        return name.equalsIgnoreCase(EXPECTED) && !name.equals(EXPECTED);
    }

    /**
     * Returns the paths git tracks under src/, or null if git can't be run here.
     */
    private static List<String> gitTrackedPaths() throws InterruptedException {
        try {
            Process process = new ProcessBuilder("git", "ls-files", "--", "src")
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
