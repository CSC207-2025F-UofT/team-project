package tensor;

import tensor.backend.BackendProvider;
import tensor.backend.TensorBackend;

import java.util.Arrays;
import java.util.Objects;

/**
 * Defines tensor operations and registers backward rules for automatic differentiation.
 */
public class TensorOps {

    private static BackendProvider backendProvider = new HardwareConfig();

    /**
     * Configures the provider used to select numerical backends.
     *
     * @param backendProvider the backend provider
     */
    public static void configureBackendProvider(BackendProvider backendProvider) {
        TensorOps.backendProvider = Objects.requireNonNull(backendProvider);
    }

    /**
     * Looks up the configured numerical backend for a device.
     *
     * @param device the requested device
     * @return the numerical backend
     */
    private static TensorBackend backendFor(Device device) {
        return Objects.requireNonNull(backendProvider, "Backend provider has not been configured.").backendFor(device);
    }

    /**
     * Checks that two tensors are stored on the same device.
     *
     * @param a the first tensor
     * @param b the second tensor
     * @throws InvalidDeviceException if the devices differ
     */
    private static void sameDevice(Tensor a, Tensor b) {
        if (a.getDevice() != b.getDevice()) {
            throw new InvalidDeviceException("Devices do not match.");
        }
    }

    /**
     * Checks that two tensors have identical shapes.
     *
     * @param a the first tensor
     * @param b the second tensor
     * @throws IllegalArgumentException if the shapes differ
     */
    private static void sameShape(Tensor a, Tensor b) {
        if (!Arrays.equals(a.getShape(), b.getShape())) {
            throw new IllegalArgumentException("Tensor shapes do not match.");
        }
    }

    /**
     * Adds tensors elementwise and records the corresponding gradient rules.
     *
     * @param a the first operand
     * @param b the second operand
     * @return the elementwise sum
     */
    public static Tensor add(Tensor a, Tensor b) {
        sameDevice(a, b);
        sameShape(a, b);

        Tensor out = backendFor(a.getDevice()).add(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                if (a.requiresGrad()) {
                    a.addGrad(out.getGrad());
                }

                if (b.requiresGrad()) {
                    b.addGrad(out.getGrad());
                }
            }, a, b);
        }

        return out;
    }

    /**
     * Subtracts the second tensor from the first elementwise and records gradient rules.
     *
     * @param a the first operand
     * @param b the second operand
     * @return the elementwise difference
     */
    public static Tensor subtract(Tensor a, Tensor b) {
        sameDevice(a, b);
        sameShape(a, b);

        Tensor out = backendFor(a.getDevice()).subtract(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                if (a.requiresGrad()) {
                    a.addGrad(out.getGrad());
                }

                if (b.requiresGrad()) {
                    TensorBackend backend = backendFor(b.getDevice());
                    Tensor zeros = Tensor.zeroes(b.getShape(), b.getDevice(), false);
                    Tensor gradB = backend.subtract(zeros, out.getGrad());
                    b.addGrad(gradB);
                }
            }, a, b);
        }

        return out;
    }

    /**
     * Divides tensors elementwise and records quotient-rule gradients.
     *
     * @param a the numerator tensor
     * @param b the denominator tensor
     * @return the elementwise quotient
     */
    public static Tensor divide(Tensor a, Tensor b) {
        sameDevice(a, b);
        sameShape(a, b);

        Tensor out = backendFor(a.getDevice()).divide(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                TensorBackend backend = backendFor(a.getDevice());
                Tensor gradOut = out.getGrad();

                if (a.requiresGrad()) {
                    Tensor gradA = backend.divide(gradOut, b);
                    a.addGrad(gradA);
                }

                if (b.requiresGrad()) {
                    Tensor numerator = backend.multiply(gradOut, a);
                    Tensor denominator = backend.multiply(b, b);
                    Tensor quotient = backend.divide(numerator, denominator);
                    Tensor zeros = Tensor.zeroes(b.getShape(), b.getDevice(), false);
                    Tensor gradB = backend.subtract(zeros, quotient);
                    b.addGrad(gradB);
                }
            }, a, b);
        }

        return out;
    }

    /**
     * Performs matrix multiplication and records its gradient rules.
     *
     * @param a the left matrix
     * @param b the right matrix
     * @return the matrix product
     */
    public static Tensor matmul(Tensor a, Tensor b) {
        sameDevice(a, b);

        Tensor out = backendFor(a.getDevice()).matmul(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                if (a.requiresGrad()) {
                    Tensor gradA = backendFor(a.getDevice())
                            .matmul(out.getGrad(), b.transpose());

                    a.addGrad(gradA);
                }

                if (b.requiresGrad()) {
                    Tensor gradB = backendFor(b.getDevice())
                            .matmul(a.transpose(), out.getGrad());

                    b.addGrad(gradB);
                }
            }, a, b);
        }

        return out;
    }

    /**
     * Computes a dot product and registers backward propagation.
     *
     * @param a the first operand
     * @param b the second operand
     * @return the dot-product tensor
     */
    public static Tensor dot(Tensor a, Tensor b) {
        sameDevice(a, b);
        sameShape(a, b);

        TensorBackend backend = backendFor(a.getDevice());

        Tensor out = backend.dot(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                if (a.requiresGrad()) {
                    a.addGrad(backend.multiply(backend.broadcast(b.getShape(), out.getGrad()), b));
                }

                if (b.requiresGrad()) {
                    b.addGrad(backend.multiply(backend.broadcast(a.getShape(), out.getGrad()), a));
                }
            }, a, b);
        }

        return out;
    }

    /**
     * Adds the second tensor into the first tensor in place without autograd tracking.
     *
     * @param a the destination tensor
     * @param b the tensor to add
     * @throws IllegalStateException if either operand requires gradients
     */
    public static void add_(Tensor a, Tensor b) {
        sameDevice(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            throw new IllegalStateException(
                    "In-place operations are not supported during autograd."
            );
        }

        backendFor(a.getDevice()).add_(a, b);
    }

    /**
     * Subtracts the second tensor from the first in place without autograd tracking.
     *
     * @param a the destination tensor
     * @param b the tensor to subtract
     * @throws IllegalStateException if either operand requires gradients
     */
    public static void subtract_(Tensor a, Tensor b) {
        sameDevice(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            throw new IllegalStateException(
                    "In-place operations are not supported during autograd."
            );
        }

        backendFor(a.getDevice()).subtract_(a, b);
    }


    /**
     * Multiplies tensors elementwise and records product-rule gradients.
     *
     * @param a the first operand
     * @param b the second operand
     * @return the elementwise product
     */
    public static Tensor multiply(Tensor a, Tensor b) {
        sameDevice(a, b);
        sameShape(a, b);

        TensorBackend backend = backendFor(a.getDevice());
        Tensor out = backend.multiply(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                if (a.requiresGrad()) {
                    Tensor gradA = backend.multiply(out.getGrad(), b);
                    a.addGrad(gradA);
                }

                if (b.requiresGrad()) {
                    Tensor gradB = backend.multiply(out.getGrad(), a);
                    b.addGrad(gradB);
                }
            }, a, b);
        }

        return out;
    }

    /**
     * Applies the rectified linear unit activation and registers its backward rule.
     *
     * @param a the input tensor
     * @return the ReLU output tensor
     */
    public static Tensor relu(Tensor a) {
        TensorBackend backend = backendFor(a.getDevice());
        Tensor out = backend.relu(a);

        if (a.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                Tensor gradA = backend.reluBackward(a, out.getGrad());
                a.addGrad(gradA);
            }, a);
        }

        return out;
    }

    /**
     * Computes the mean of the tensor elements and registers its backward rule.
     *
     * @param a the input tensor
     * @return the mean tensor
     */
    public static Tensor mean(Tensor a) {
        TensorBackend backend = backendFor(a.getDevice());
        Tensor out = backend.mean(a);

        if (a.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                Tensor gradA = backend.meanBackward(a, out.getGrad());
                a.addGrad(gradA);
            }, a);
        }

        return out;
    }

    /**
     * Applies the elementwise exponential function and registers its backward rule.
     *
     * @param a the input tensor
     * @return the exponential tensor
     */
    public static Tensor exp(Tensor a) {
        TensorBackend backend = backendFor(a.getDevice());
        Tensor out = backend.exp(a);

        if (a.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                Tensor gradA = backend.multiply(out.getGrad(), out);
                a.addGrad(gradA);
            }, a);
        }

        return out;
    }

    /**
     * Applies the elementwise natural logarithm and registers its backward rule.
     *
     * @param a the input tensor
     * @return the logarithm tensor
     */
    public static Tensor log(Tensor a) {
        TensorBackend backend = backendFor(a.getDevice());
        Tensor out = backend.log(a);

        if (a.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                Tensor ones = Tensor.ones(out.getShape(), out.getDevice(), true);
                Tensor gradA = backend.multiply(out.getGrad(), backend.divide(ones, a));
                a.addGrad(gradA);
            }, a);
        }

        return out;
    }

    /**
     * Broadcasts tensor values to a target shape and registers its backward rule.
     *
     * @param shape the requested output shape
     * @param a the input tensor
     * @return the broadcast tensor
     */
    public static Tensor broadcast(int[] shape, Tensor a) {
        TensorBackend backend = backendFor(a.getDevice());
        Tensor out = backend.broadcast(shape, a);

        if (a.requiresGrad()) {
            out.setRequiresGrad(true);

            out.setBackward(() -> {
                a.addGrad(backend.dot(out.getGrad(), Tensor.ones(shape, a.getDevice(), true)));
            }, a);
        }
        return out;
    }
}
