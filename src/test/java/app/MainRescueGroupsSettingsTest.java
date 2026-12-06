package app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainRescueGroupsSettingsTest {
    @Test
    void usesTheSavedProjectKeyWhenTheEnvironmentIsMissingOrBlank(@TempDir Path directory) throws Exception {
        Files.writeString(directory.resolve("config.properties"), "RESCUEGROUPS_API_KEY=  local-example  \n");

        assertEquals("local-example", Main.rescueGroupsApiKey(directory, null));
        assertEquals("local-example", Main.rescueGroupsApiKey(directory, " "));
    }

    @Test
    void prefersTheEnvironmentAndWorksWithoutAFile(@TempDir Path directory) throws Exception {
        assertEquals("", Main.rescueGroupsApiKey(directory, null));
        Files.writeString(directory.resolve("config.properties"), "RESCUEGROUPS_API_KEY=local-example\n");

        assertEquals("environment-example", Main.rescueGroupsApiKey(directory, " environment-example "));
    }
}
