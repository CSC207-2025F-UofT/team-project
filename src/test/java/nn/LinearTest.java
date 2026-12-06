package nn;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tensor.Device;
import tensor.Tensor;
import tensor.HardwareConfig;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;

public class LinearTest {
    @BeforeAll
    static void setUp() {
        HardwareConfig.initialize();
    }

    @TempDir
    Path tmp;

    private static float[] flat(Tensor t) {
        return t.getStorage().toHostArray();
    }

    @Test
    void parametersAreWeightsThenBias() {
        Linear layer = new Linear(3, 2, Device.CPU);

        List<Tensor> params = layer.parameters();

        assertEquals(2, params.size());
        assertArrayEquals(new int[]{2, 3}, params.get(0).getShape());
        assertArrayEquals(new int[]{2, 1}, params.get(1).getShape());
    }

    @Test
    void forwardIsWeightsTimesInputPlusBias() {
        Linear layer = new Linear(3, 2, Device.CPU);
        layer.parameters().get(0).getStorage().copyFromHost(new float[]{1f, 2f, 3f, 4f, 5f, 6f});
        layer.parameters().get(1).getStorage().copyFromHost(new float[]{10f, 20f});

        Tensor out = layer.forward(new Tensor(new int[]{3, 1}, new float[]{1f, 1f, 1f}));

        assertArrayEquals(new int[]{2, 1}, out.getShape());
        assertArrayEquals(new float[]{16f, 35f}, flat(out), 1e-5f);
    }

    @Test
    void forwardBackwardGivesOuterProductAndBiasGradient() {
        Linear layer = new Linear(3, 2, Device.CPU);
        Tensor x = new Tensor(new int[]{3, 1}, new float[]{1f, 2f, 3f});

        layer.forward(x).backward(new Tensor(new int[]{2, 1}, new float[]{1f, -2f}));

        // dW = upstream * x^T, db = upstream
        assertArrayEquals(new float[]{1f, 2f, 3f, -2f, -4f, -6f},
                flat(layer.parameters().get(0).getGrad()), 1e-5f);
        assertArrayEquals(new float[]{1f, -2f}, flat(layer.parameters().get(1).getGrad()), 1e-5f);
    }

    @Test
    void gradientsAccumulateAcrossBackwardCalls() {
        Linear layer = new Linear(2, 2, Device.CPU);
        Tensor x = new Tensor(new int[]{2, 1}, new float[]{1f, 1f});
        Tensor up = new Tensor(new int[]{2, 1}, new float[]{1f, 1f});

        layer.forward(x).backward(up);
        layer.forward(x).backward(up);

        // Parameters are leaves, so a second backward adds to the first.
        assertArrayEquals(new float[]{2f, 2f}, flat(layer.parameters().get(1).getGrad()), 1e-5f);
        assertArrayEquals(new float[]{2f, 2f, 2f, 2f},
                flat(layer.parameters().get(0).getGrad()), 1e-5f);
    }

    @Test
    void zeroGradClearsAccumulatedGradients() {
        Linear layer = new Linear(2, 2, Device.CPU);
        Tensor x = new Tensor(new int[]{2, 1}, new float[]{1f, 1f});
        layer.forward(x).backward(new Tensor(new int[]{2, 1}, new float[]{1f, 1f}));

        for (Tensor p : layer.parameters()) {
            p.zeroGrad();
        }

        assertArrayEquals(new float[4], flat(layer.parameters().get(0).getGrad()), 1e-6f);
        assertArrayEquals(new float[2], flat(layer.parameters().get(1).getGrad()), 1e-6f);
    }

    @Test
    void weightsAreInitialisedWithFanInScaledStd() {
        int in = 400;
        float[] w = flat(new Linear(in, 100, Device.CPU).parameters().get(0));

        double mean = 0;
        for (float v : w) {
            mean += v;
        }
        mean /= w.length;
        double var = 0;
        for (float v : w) {
            var += (v - mean) * (v - mean);
        }

        assertEquals(0.0, mean, 0.005);
        assertEquals(Math.sqrt(2.0 / in), Math.sqrt(var / w.length), 0.003);
    }

    @Test
    void outputScaleDoesNotGrowWithInputWidth() {
        for (int in : new int[]{16, 256, 4096}) {
            Linear layer = new Linear(in, 64, Device.CPU);
            float[] ones = new float[in];
            java.util.Arrays.fill(ones, 1f);

            float[] out = flat(layer.forward(new Tensor(new int[]{in, 1}, ones)));

            double sq = 0;
            for (float v : out) {
                sq += v * v;
            }
            // For a unit-variance input the output std stays near sqrt(2), not sqrt(in).
            assertTrue(Math.sqrt(sq / out.length) < 5.0, "in=" + in + " rms=" + Math.sqrt(sq / out.length));
        }
    }

    @Test
    void parametersRequireGrad() {
        for (Tensor p : new Linear(3, 2, Device.CPU).parameters()) {
            assertTrue(p.requiresGrad());
        }
    }

    @Test
    void biasStartsAtZero() {
        Linear layer = new Linear(4, 3, Device.CPU);

        assertArrayEquals(new float[3], flat(layer.parameters().get(1)));
    }

    @Test
    void roundTripRestoresWeightsAndBias() throws IOException {
        Linear saved = new Linear(3, 2, Device.CPU);
        saved.parameters().get(1).set(new int[]{0}, 0.5f);
        saved.parameters().get(1).set(new int[]{1}, -1.25f);
        Path file = tmp.resolve("linear.bin");

        saved.toFile(file.toString());

        Linear loaded = new Linear(3, 2, Device.CPU);
        assertNotEquals(flat(saved.parameters().get(0))[0], flat(loaded.parameters().get(0))[0]);

        loaded.fromFile(file.toString());

        assertArrayEquals(flat(saved.parameters().get(0)), flat(loaded.parameters().get(0)));
        assertArrayEquals(flat(saved.parameters().get(1)), flat(loaded.parameters().get(1)));
    }

    @Test
    void roundTripKeepsShapesAndGradFlags() throws IOException {
        Linear saved = new Linear(4, 3, Device.CPU);
        Path file = tmp.resolve("linear.bin");
        saved.toFile(file.toString());

        Linear loaded = new Linear(4, 3, Device.CPU);
        loaded.fromFile(file.toString());

        assertArrayEquals(new int[]{3, 4}, loaded.parameters().get(0).getShape());
        assertArrayEquals(new int[]{3, 1}, loaded.parameters().get(1).getShape());
        assertTrue(loaded.parameters().get(0).requiresGrad());
        assertTrue(loaded.parameters().get(1).requiresGrad());
    }

    @Test
    void loadingTwiceGivesSameValues() throws IOException {
        Linear saved = new Linear(3, 2, Device.CPU);
        Path file = tmp.resolve("linear.bin");
        saved.toFile(file.toString());

        Linear loaded = new Linear(3, 2, Device.CPU);
        loaded.fromFile(file.toString());
        loaded.fromFile(file.toString());

        assertArrayEquals(flat(saved.parameters().get(0)), flat(loaded.parameters().get(0)));
    }

    @Test
    void savedFileHoldsExactlyTheParameterFloats() throws IOException {
        Path file = tmp.resolve("linear.bin");

        new Linear(3, 2, Device.CPU).toFile(file.toString());

        assertEquals(4L * (3 * 2 + 2), Files.size(file));
    }

    @Test
    void saveOverwritesExistingFile() throws IOException {
        Path file = tmp.resolve("linear.bin");
        new Linear(8, 8, Device.CPU).toFile(file.toString());

        new Linear(3, 2, Device.CPU).toFile(file.toString());

        assertEquals(4L * (3 * 2 + 2), Files.size(file));
    }

    @Test
    void loadingMissingFileThrows() {
        Linear layer = new Linear(3, 2, Device.CPU);

        assertThrows(FileNotFoundException.class,
                () -> layer.fromFile(tmp.resolve("nope.bin").toString()));
    }

    @Test
    void loadingFileThatIsTooShortThrows() throws IOException {
        Path file = tmp.resolve("small.bin");
        new Linear(1, 1, Device.CPU).toFile(file.toString());
        Linear bigger = new Linear(3, 2, Device.CPU);

        assertThrows(IOException.class, () -> bigger.fromFile(file.toString()));
    }

    @Test
    void failedLoadLeavesNothingBehindInFile() throws IOException {
        Path file = tmp.resolve("small.bin");
        new Linear(1, 1, Device.CPU).toFile(file.toString());
        long before = Files.size(file);

        try {
            new Linear(3, 2, Device.CPU).fromFile(file.toString());
        } catch (IOException expected) {
            // reading must never modify the file
        }

        assertEquals(before, Files.size(file));
    }
}
