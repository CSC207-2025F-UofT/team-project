package data_access;

import use_case.wardrobe.ImageStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Saves clothing pictures as PNG files in a local folder. */
public final class LocalImageStore implements ImageStore {
    private final Path directory;

    public LocalImageStore(Path directory) {
        this.directory = directory;
    }

    @Override public String storePng(byte[] png) {
        if (!PngSignature.isPng(png)) {
            throw new IllegalArgumentException("The processed image is not a valid PNG. Please retry.");
        }
        try {
            Files.createDirectories(directory);
            Path destination = directory.resolve(UUID.randomUUID() + ".png");
            Files.write(destination, png);
            return destination.toAbsolutePath().toString();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}