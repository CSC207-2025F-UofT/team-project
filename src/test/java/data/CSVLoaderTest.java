package data;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tensor.Device;
import tensor.HardwareConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;

public class CSVLoaderTest {
    @BeforeAll
    static void setUp() {
        HardwareConfig.initialize();
    }

    private static final int ROWS = 10;

    @TempDir
    Path tmp;

    /**
     * Writes rows of "i,i+0.25,i+0.5" for data and "2i" for labels.
     */
    private CSVLoader loader(int rows, int[] dataShape, int[] labelShape, long seed)
            throws IOException {
        StringBuilder data = new StringBuilder();
        StringBuilder labels = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            data.append(i).append(',').append(i + 0.25).append(',').append(i + 0.5).append('\n');
            labels.append(2 * i).append('\n');
        }
        Files.writeString(tmp.resolve("data.csv"), data.toString());
        Files.writeString(tmp.resolve("labels.csv"), labels.toString());
        return new CSVLoader(tmp.resolve("data.csv"), tmp.resolve("labels.csv"),
                dataShape, labelShape, Device.CPU, new Random(seed));
    }

    private CSVLoader defaultLoader(long seed) throws IOException {
        return loader(ROWS, new int[]{3}, new int[]{1}, seed);
    }

    private static float[] flat(tensor.Tensor t) {
        return t.getStorage().toHostArray();
    }

    // construction

    @Test
    void sizeIsNumberOfLabelRows() throws IOException {
        assertEquals(ROWS, defaultLoader(1).size());
        assertEquals(4, loader(4, new int[]{3}, new int[]{1}, 1).size());
    }

    @Test
    void missingFileThrows() {
        assertThrows(IOException.class, () -> new CSVLoader(
                tmp.resolve("nope.csv"), tmp.resolve("nope2.csv"),
                new int[]{3}, new int[]{1}, Device.CPU, new Random()));
    }

    @Test
    void nonNumericCellThrows() throws IOException {
        Files.writeString(tmp.resolve("data.csv"), "1,2,abc\n");
        Files.writeString(tmp.resolve("labels.csv"), "1\n");

        assertThrows(NumberFormatException.class, () -> new CSVLoader(
                tmp.resolve("data.csv"), tmp.resolve("labels.csv"),
                new int[]{3}, new int[]{1}, Device.CPU, new Random()));
    }

    // batches

    @Test
    void batchShapesPrependBatchSize() throws IOException {
        Dataloader.Batch batch = defaultLoader(1).getBatch(4);

        assertArrayEquals(new int[]{4, 3}, batch.getImages().getShape());
        assertArrayEquals(new int[]{4, 1}, batch.getLabels().getShape());
    }

    @Test
    void multiDimensionalShapesAreSupported() throws IOException {
        Files.writeString(tmp.resolve("data.csv"), "1,2,3,4\n5,6,7,8\n9,10,11,12\n");
        Files.writeString(tmp.resolve("labels.csv"), "0,1\n1,0\n0,0\n");
        CSVLoader loader = new CSVLoader(tmp.resolve("data.csv"), tmp.resolve("labels.csv"),
                new int[]{2, 2}, new int[]{2}, Device.CPU, new Random(1));

        Dataloader.Batch batch = loader.getBatch(2);

        assertArrayEquals(new int[]{2, 2, 2}, batch.getImages().getShape());
        assertArrayEquals(new int[]{2, 2}, batch.getLabels().getShape());
    }

    @Test
    void batchLivesOnLoaderDeviceWithoutGrad() throws IOException {
        Dataloader.Batch batch = defaultLoader(1).getBatch(3);

        assertEquals(Device.CPU, batch.getImages().getDevice());
        assertEquals(Device.CPU, batch.getLabels().getDevice());
        assertFalse(batch.getImages().requiresGrad());
        assertFalse(batch.getLabels().requiresGrad());
    }

    @Test
    void dataRowsComeThroughUnchanged() throws IOException {
        Dataloader.Batch batch = defaultLoader(1).getBatch(5);

        for (int b = 0; b < 5; b++) {
            float first = batch.getImages().get(new int[]{b, 0});
            assertEquals(first + 0.25f, batch.getImages().get(new int[]{b, 1}), 1e-6f);
            assertEquals(first + 0.5f, batch.getImages().get(new int[]{b, 2}), 1e-6f);
        }
    }

    @Test
    void labelsAreStoredInTheLabelTensor() throws IOException {
        Dataloader.Batch batch = defaultLoader(1).getBatch(ROWS);

        float sum = 0;
        for (float v : flat(batch.getLabels())) {
            sum += v;
        }

        // labels are 0, 2, ..., 18 which sum to 90, in any order
        assertEquals(90f, sum, 1e-6f);
    }

    @Test
    void labelsMatchTheirDataRows() throws IOException {
        Dataloader.Batch batch = defaultLoader(1).getBatch(7);

        for (int b = 0; b < 7; b++) {
            float row = batch.getImages().get(new int[]{b, 0});
            assertEquals(2 * row, batch.getLabels().get(new int[]{b, 0}), 1e-6f);
        }
    }

    @Test
    void labelsDoNotOverwriteData() throws IOException {
        Dataloader.Batch batch = defaultLoader(1).getBatch(ROWS);

        // data rows start at 0, 1, ..., 9; the sum of first columns is 45
        float sum = 0;
        for (int b = 0; b < ROWS; b++) {
            sum += batch.getImages().get(new int[]{b, 0});
        }
        assertEquals(45f, sum, 1e-6f);
    }

    @Test
    void batchNeverRepeatsARow() throws IOException {
        CSVLoader loader = defaultLoader(7);

        for (int round = 0; round < 20; round++) {
            Dataloader.Batch batch = loader.getBatch(8);
            Set<Float> seen = new HashSet<>();
            for (int b = 0; b < 8; b++) {
                assertTrue(seen.add(batch.getImages().get(new int[]{b, 0})));
            }
        }
    }

    @Test
    void fullSizeBatchContainsEveryRowOnce() throws IOException {
        Dataloader.Batch batch = defaultLoader(3).getBatch(ROWS);

        Set<Float> seen = new HashSet<>();
        for (int b = 0; b < ROWS; b++) {
            seen.add(batch.getImages().get(new int[]{b, 0}));
        }

        assertEquals(ROWS, seen.size());
    }

    @Test
    void everyRowIsEventuallyDrawn() throws IOException {
        CSVLoader loader = defaultLoader(11);
        Set<Float> seen = new HashSet<>();

        for (int round = 0; round < 100; round++) {
            seen.add(loader.getBatch(1).getImages().get(new int[]{0, 0}));
        }

        assertEquals(ROWS, seen.size());
    }

    @Test
    void sameSeedGivesSameBatchSequence() throws IOException {
        CSVLoader a = defaultLoader(42);
        CSVLoader b = defaultLoader(42);

        for (int round = 0; round < 5; round++) {
            assertArrayEquals(flat(a.getBatch(4).getImages()), flat(b.getBatch(4).getImages()));
        }
    }

    @Test
    void differentSeedsGiveDifferentBatches() throws IOException {
        float[] a = flat(defaultLoader(1).getBatch(8).getImages());
        float[] b = flat(defaultLoader(2).getBatch(8).getImages());

        assertFalse(java.util.Arrays.equals(a, b));
    }

    @Test
    void singleRowDatasetServesThatRow() throws IOException {
        CSVLoader loader = loader(1, new int[]{3}, new int[]{1}, 1);

        Dataloader.Batch batch = loader.getBatch(1);

        assertArrayEquals(new float[]{0f, 0.25f, 0.5f}, flat(batch.getImages()), 1e-6f);
        assertArrayEquals(new float[]{0f}, flat(batch.getLabels()), 1e-6f);
    }
}
