package app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ApiKeysTest {
    @TempDir
    Path tempDir;

    private Path envFile(String content) throws IOException {
        Path file = tempDir.resolve(".env");
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
        return file;
    }

    @Test
    void readsKeyFromEnvFile() throws IOException {
        Path file = envFile("# keys for local runs\nOTHER_KEY=abc\nGEOAPIFY_API_KEY=my-key\n");

        assertEquals("my-key", ApiKeys.readEnvFile(file, "GEOAPIFY_API_KEY"));
    }

    @Test
    void removesQuotesAndSpaces() throws IOException {
        Path file = envFile("  GEOAPIFY_API_KEY = \"quoted-key\"  \n");

        assertEquals("quoted-key", ApiKeys.readEnvFile(file, "GEOAPIFY_API_KEY"));
    }

    @Test
    void skipsCommentedOutKeys() throws IOException {
        Path file = envFile("# GEOAPIFY_API_KEY=old-key\n");

        assertNull(ApiKeys.readEnvFile(file, "GEOAPIFY_API_KEY"));
    }

    @Test
    void emptyValueMeansNoKey() throws IOException {
        Path file = envFile("GEOAPIFY_API_KEY=\n");

        assertNull(ApiKeys.readEnvFile(file, "GEOAPIFY_API_KEY"));
    }

    @Test
    void missingFileMeansNoKey() {
        assertNull(ApiKeys.readEnvFile(tempDir.resolve("missing.env"), "GEOAPIFY_API_KEY"));
    }
}
