package nn;

import org.junit.jupiter.api.Test;
import tensor.Device;
import tensor.Tensor;
import tensor.HardwareConfig;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;

public class ReLUTest {
    @BeforeAll
    static void setUp() {
        HardwareConfig.initialize();
    }

    private static Tensor column(boolean requiresGrad, float... data) {
        return new Tensor(new int[]{data.length, 1}, data, requiresGrad);
    }

    private static float[] flat(Tensor t) {
        return t.getStorage().toHostArray();
    }

    @Test
    void hasNoParameters() {
        assertTrue(new ReLU().parameters().isEmpty());
    }

    @Test
    void forwardZeroesNegativesAndKeepsPositives() {
        Tensor out = new ReLU().forward(column(false, -2f, -0.5f, 0f, 0.5f, 3f));

        assertArrayEquals(new float[]{0f, 0f, 0f, 0.5f, 3f}, flat(out));
    }

    @Test
    void forwardKeepsShape() {
        Tensor in = new Tensor(new int[]{2, 3}, new float[]{-1f, 2f, -3f, 4f, -5f, 6f});

        Tensor out = new ReLU().forward(in);

        assertArrayEquals(new int[]{2, 3}, out.getShape());
        assertArrayEquals(new float[]{0f, 2f, 0f, 4f, 0f, 6f}, flat(out));
    }

    @Test
    void forwardDoesNotMutateInput() {
        Tensor in = column(false, -1f, 1f);

        new ReLU().forward(in);

        assertArrayEquals(new float[]{-1f, 1f}, flat(in));
    }

    @Test
    void backwardPassesGradientOnlyWherePositive() {
        Tensor z = column(true, -2f, 0f, 1f, 3f);

        new ReLU().forward(z).backward(column(false, 5f, 5f, 5f, 5f));

        assertArrayEquals(new float[]{0f, 0f, 5f, 5f}, flat(z.getGrad()));
    }

    @Test
    void propagatesRequiresGrad() {
        assertFalse(new ReLU().forward(column(false, 1f)).requiresGrad());
        assertTrue(new ReLU().forward(column(true, 1f)).requiresGrad());
    }

    @Test
    void workInsideSequentialBetweenLinearLayers() {
        Linear first = new Linear(2, 3, Device.CPU);
        Linear second = new Linear(3, 1, Device.CPU);
        Sequential seq = new Sequential(new Module[]{first, new ReLU(), second});

        Tensor out = seq.forward(new Tensor(new int[]{2, 1}, new float[]{1f, -1f}));

        assertArrayEquals(new int[]{1, 1}, out.getShape());
        assertTrue(seq.parameters().size() == 4);
    }

    @Test
    void sequentialBackwardReachesFirstLayerOnlyThroughActiveUnits() {
        Linear first = new Linear(1, 2, Device.CPU);
        first.parameters().get(0).getStorage().copyFromHost(new float[]{1f, -1f});
        Linear second = new Linear(2, 1, Device.CPU);
        second.parameters().get(0).getStorage().copyFromHost(new float[]{1f, 1f});
        Sequential seq = new Sequential(new Module[]{first, new ReLU(), second});

        // x = 2: hidden = relu([2, -2]) = [2, 0], so only the first unit passes gradient
        seq.forward(new Tensor(new int[]{1, 1}, new float[]{2f})).backward(column(false, 1f));

        assertArrayEquals(new float[]{2f, 0f}, flat(first.parameters().get(0).getGrad()), 1e-5f);
        assertArrayEquals(new float[]{1f, 0f}, flat(first.parameters().get(1).getGrad()), 1e-5f);
    }
}
