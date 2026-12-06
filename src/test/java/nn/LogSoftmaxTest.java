package nn;

import org.junit.jupiter.api.Test;
import tensor.Tensor;
import tensor.HardwareConfig;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;

public class LogSoftmaxTest {
    @BeforeAll
    static void setUp() {
        HardwareConfig.initialize();
    }

    private static final float EPS = 1e-4f;

    private static Tensor column(boolean requiresGrad, float... data) {
        return new Tensor(new int[]{data.length, 1}, data, requiresGrad);
    }

    private static Tensor column(float... data) {
        return column(false, data);
    }

    private static float[] flat(Tensor t) {
        return t.getStorage().toHostArray();
    }

    private static float[] referenceLogSoftmax(float... z) {
        double max = z[0];
        for (float v : z) {
            max = Math.max(max, v);
        }
        double sum = 0;
        for (float v : z) {
            sum += Math.exp(v - max);
        }
        float[] out = new float[z.length];
        for (int i = 0; i < z.length; i++) {
            out[i] = (float) (z[i] - max - Math.log(sum));
        }
        return out;
    }

    private static boolean allFinite(float[] values) {
        for (float v : values) {
            if (!Float.isFinite(v)) {
                return false;
            }
        }
        return true;
    }

    // Functions.log_softmax

    @Test
    void logSoftmaxMatchesReference() {
        float[] z = {1f, 2f, 3f};

        assertArrayEquals(referenceLogSoftmax(z), flat(Functions.log_softmax(column(z))), EPS);
    }

    @Test
    void logSoftmaxKeepsShape() {
        Tensor out = Functions.log_softmax(column(1f, 2f, 3f, 4f));

        assertArrayEquals(new int[]{4, 1}, out.getShape());
    }

    @Test
    void logSoftmaxIsNonPositiveAndExponentiatesToProbabilities() {
        float sum = 0;
        for (float v : flat(Functions.log_softmax(column(0.5f, -1f, 2f, 0f)))) {
            assertTrue(v <= 0f);
            sum += (float) Math.exp(v);
        }

        assertEquals(1f, sum, EPS);
    }

    @Test
    void logSoftmaxIsShiftInvariant() {
        float[] a = flat(Functions.log_softmax(column(1f, 2f, 3f)));
        float[] b = flat(Functions.log_softmax(column(101f, 102f, 103f)));

        assertArrayEquals(a, b, EPS);
    }

    @Test
    void logSoftmaxEqualsLogOfSoftmaxForModerateInputs() {
        float[] z = {0.3f, -1.2f, 2f};
        float[] viaSoftmax = flat(Functions.softmax(column(z)));

        float[] direct = flat(Functions.log_softmax(column(z)));

        for (int i = 0; i < z.length; i++) {
            assertEquals((float) Math.log(viaSoftmax[i]), direct[i], EPS);
        }
    }

    @Test
    void logSoftmaxStaysFiniteForLargeLogits() {
        for (float[] z : new float[][]{{1000f, 2000f, 1500f}, {-300f, 0f, 300f}, {1e4f, -1e4f}}) {
            float[] out = flat(Functions.log_softmax(column(z)));

            assertTrue(allFinite(out), "non-finite output for " + java.util.Arrays.toString(z));
            assertArrayEquals(referenceLogSoftmax(z), out, 1e-2f);
        }
    }

    @Test
    void logSoftmaxDoesNotMutateInput() {
        Tensor z = column(1f, 2f, 3f);

        Functions.log_softmax(z);

        assertArrayEquals(new float[]{1f, 2f, 3f}, flat(z));
    }

    @Test
    void logSoftmaxPropagatesRequiresGrad() {
        assertFalse(Functions.log_softmax(column(1f, 2f)).requiresGrad());
        assertTrue(Functions.log_softmax(column(true, 1f, 2f)).requiresGrad());
    }

    @Test
    void logSoftmaxBackwardIsUpstreamMinusProbabilitiesTimesUpstreamSum() {
        float[] z = {1f, 2f, 3f};
        Tensor input = column(true, z);
        float[] p = new float[3];
        float[] logp = referenceLogSoftmax(z);
        for (int i = 0; i < 3; i++) {
            p[i] = (float) Math.exp(logp[i]);
        }

        Functions.log_softmax(input).backward(column(1f, 0f, 0f));

        // d/dz_i sum_j g_j logp_j = g_i - p_i * sum_j g_j, with g = [1, 0, 0]
        assertArrayEquals(new float[]{1f - p[0], -p[1], -p[2]}, flat(input.getGrad()), EPS);
    }

    // Functions.cross_entropy_loss with extreme logits

    @Test
    void crossEntropyIsFiniteForHugeLogitGap() {
        Tensor target = column(0f, 1f, 0f);

        float loss = Functions.cross_entropy_loss(column(1000f, 2000f, 1500f), target).get(new int[]{0});

        assertEquals(0f, loss, 1e-3f);
    }

    @Test
    void crossEntropyOfConfidentWrongPredictionIsLargeNotNaN() {
        Tensor target = column(1f, 0f, 0f);

        float loss = Functions.cross_entropy_loss(column(-300f, 0f, 300f), target).get(new int[]{0});

        assertEquals(600f, loss, 1e-2f);
    }

    @Test
    void crossEntropyGradientIsProbabilitiesMinusTargetForHugeLogits() {
        Tensor logits = column(true, 0f, 400f, 0f);
        Tensor target = column(1f, 0f, 0f);

        Functions.cross_entropy_loss(logits, target).backward();

        assertArrayEquals(new float[]{-1f, 1f, 0f}, flat(logits.getGrad()), 1e-3f);
    }

    // LogSoftmax module

    @Test
    void moduleHasNoParameters() {
        assertTrue(new LogSoftmax().parameters().isEmpty());
    }

    @Test
    void moduleForwardMatchesFunctionalLogSoftmax() {
        Tensor in = column(1f, 2f, 3f, 4f);

        assertArrayEquals(flat(Functions.log_softmax(in)), flat(new LogSoftmax().forward(in)), 1e-6f);
    }

    @Test
    void moduleOutputsAreLogProbabilitiesNotProbabilities() {
        float[] out = flat(new LogSoftmax().forward(column(1f, 2f, 3f)));

        for (float v : out) {
            assertTrue(v < 0f, "log-probabilities must be negative, got " + v);
        }
    }

    @Test
    void moduleWorksInsideSequential() {
        Sequential seq = new Sequential(new Module[]{new LogSoftmax()});

        float[] out = flat(seq.forward(column(0f, 0f)));

        assertArrayEquals(new float[]{(float) Math.log(0.5), (float) Math.log(0.5)}, out, 1e-5f);
    }
}
