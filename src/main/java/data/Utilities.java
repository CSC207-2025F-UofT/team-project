package data;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.zip.GZIPInputStream;

public class Utilities {
    private static final int IMAGE_MAGIC = 2051;
    private static final int LABEL_MAGIC = 2049;

    private Utilities() {
    }

    public static DataInputStream openGzip(Path path) throws IOException {
        return new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(path))));
    }

    public static void download(String url, Path path) throws IOException {
        Path tmp = path.resolveSibling(path.getFileName() + ".part");
        try (InputStream in = URI.create(url).toURL().openStream()) {
            Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
        }
        Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
    }

    public static Path fetch(Path root, String mirror, String resource) throws IOException {
        Path path = root.resolve(resource);
        if (!Files.exists(path)) {
            Files.createDirectories(root);
            download(mirror + resource, path);
        }
        return path;
    }

    public static byte[] readGzipImages(Path path, int rows, int cols) throws IOException {
        try (DataInputStream in = openGzip(path)) {
            int magic = in.readInt();
            if (magic != IMAGE_MAGIC) {
                throw new IOException("Bad magic number in " + path + ": " + magic);
            }
            int count = in.readInt();
            int fileRows = in.readInt();
            int fileCols = in.readInt();
            if (fileRows != rows || fileCols != cols) {
                throw new IOException("Expected " + rows + "x" + cols + " images, got "
                        + fileRows + "x" + fileCols);
            }
            byte[] data = new byte[count * rows * cols];
            in.readFully(data);
            return data;
        }
    }

    public static byte[] readGzipLabels(Path path) throws IOException {
        try (DataInputStream in = openGzip(path)) {
            int magic = in.readInt();
            if (magic != LABEL_MAGIC) {
                throw new IOException("Bad magic number in " + path + ": " + magic);
            }
            byte[] data = new byte[in.readInt()];
            in.readFully(data);
            return data;
        }
    }

    public static void partialShuffle(int[] indices, int count, Random random) {
        for (int i = 0; i < count; i++) {
            int j = i + random.nextInt(indices.length - i);
            int tmp = indices[i];
            indices[i] = indices[j];
            indices[j] = tmp;
        }
    }

    public static int[] range(int size) {
        int[] indices = new int[size];
        for (int i = 0; i < size; i++) {
            indices[i] = i;
        }
        return indices;
    }

    public static List<float[]> readCSVtoArray(Path path) throws IOException {
        List<float[]> records = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path.toFile()))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] cells = line.split(",");
                float[] values = new float[cells.length];
                for (int i = 0; i < cells.length; i++) {
                    values[i] = Float.parseFloat(cells[i]);
                }
                records.add(values);
            }
        }
        return records;
    }
}
