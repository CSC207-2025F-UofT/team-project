package data_access;

import entity.Companion;
import use_case.companion.CompanionStorage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import java.nio.charset.StandardCharsets;

public final class CompanionFileStore implements CompanionStorage {
    private final Path file;

    public CompanionFileStore(Path file) { this.file = file; }

    @Override
    public Companion load() throws IOException {
        if (Files.notExists(file)) {
            return Companion.initial();
        }
        Properties data = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            data.load(input);
            String version = data.getProperty("version");
            String userName = null;
            if ("1".equals(version)) {
                String oldName = decode(data.getProperty("name"));
                if (oldName.isBlank()) {
                    throw new IllegalArgumentException("Invalid old companion name");
                }
            } else if ("2".equals(version)) {
                String savedName = data.getProperty("userName");
                if (savedName != null) {
                    userName = decode(savedName);
                }
            } else {
                throw new IllegalArgumentException("Unknown save version");
            }
            int count = Integer.parseInt(data.getProperty("progress"));
            if (count < 0 || count > 1000000) {
                throw new IllegalArgumentException("Invalid progress");
            }
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < count; i++) {
                if (!ids.add(decode(data.getProperty("id." + i)))) {
                    throw new IllegalArgumentException("Duplicate session ID");
                }
            }
            return new Companion(userName, count, ids);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IOException("Companion save is corrupt: " + file, e);
        }
    }

    @Override
    public void save(Companion companion) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Properties data = new Properties();
        data.setProperty("version", "2");
        if (companion.getUserName() != null) {
            data.setProperty("userName", encode(companion.getUserName()));
        }
        data.setProperty("progress", Integer.toString(companion.getProgress()));
        int index = 0;
        for (String id : companion.getProcessedIds()) {
            data.setProperty("id." + index++, encode(id));
        }
        Path temp = Files.createTempFile(parent, ".companion-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temp)) {
                data.store(output, "Static companion data");
            }
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                throw new IOException("Atomic save is not supported; existing save was retained", e);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
