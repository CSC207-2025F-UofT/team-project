package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SystemApiKeyStoreTest {
    @TempDir Path directory;

    @Test
    void aFreshInstallationCanLoadAndForgetWithoutOpeningANativeStore() {
        Path settings = directory.resolve("new-user");
        SystemApiKeyStore store = new SystemApiKeyStore(settings.resolve("api-key.saved"));
        assertEquals(0, store.load().length);
        store.delete();
        store.delete();
        assertFalse(Files.exists(settings));
    }

    @Test
    void anUnreadableMarkerReportsASafeFailureAndNeverCreatesAPlaintextFile() throws IOException {
        Path blocked = Files.writeString(directory.resolve("not-a-directory"), "original");
        SystemApiKeyStore store = new SystemApiKeyStore(blocked.resolve("api-key.saved"));
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> store.save("synthetic-example".toCharArray()));
        assertNull(error.getCause());
        assertFalse(error.getMessage().contains("synthetic-example"));
        assertEquals("original", Files.readString(blocked));
    }
}
