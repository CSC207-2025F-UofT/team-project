package data_access;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserDataDirectoryTest {
    @TempDir Path home;

    @Test
    void freshInstallUsesNewLocation() {
        assertEquals(home.resolve(".pentex/history"), UserDataDirectory.forStore(home, "history"));
    }

    @Test
    void upgradeMovesExistingStoresWithTheirContents() throws IOException {
        for (String store : List.of("history", "canvases", "pdf-documents")) {
            Path legacy = Files.createDirectories(home.resolve(".mathlab").resolve(store));
            Files.writeString(legacy.resolve("record"), store);
            Path expected = home.resolve(".pentex").resolve(store);
            assertEquals(expected, UserDataDirectory.forStore(home, store));
            assertEquals(store, Files.readString(expected.resolve("record")));
            assertFalse(Files.exists(legacy));
            assertEquals(expected, UserDataDirectory.forStore(home, store));
        }
    }

    @Test
    void existingDestinationPreservesBothStores() throws IOException {
        Path legacy = Files.createDirectories(home.resolve(".mathlab/history"));
        Files.writeString(legacy.resolve("record"), "old");
        Path destination = Files.createDirectories(home.resolve(".pentex/history"));
        Files.writeString(destination.resolve("record"), "new");
        assertEquals(destination, UserDataDirectory.forStore(home, "history"));
        assertEquals("old", Files.readString(legacy.resolve("record")));
        assertEquals("new", Files.readString(destination.resolve("record")));
    }

    @Test
    void blockedDestinationKeepsLegacyRecordsAvailable() throws IOException {
        Path legacy = Files.createDirectories(home.resolve(".mathlab/history"));
        Files.writeString(legacy.resolve("record"), "old");
        Files.createFile(home.resolve(".pentex"));
        assertEquals(legacy, UserDataDirectory.forStore(home, "history"));
        assertEquals("old", Files.readString(legacy.resolve("record")));
    }
}
