package tensor;

import tensor.backend.BackendProvider;
import tensor.backend.TensorBackend;

import java.util.Arrays;
import java.util.Objects;

public class TensorOps {

    private static BackendProvider backendProvider;

    public static void configureBackendProvider(BackendProvider backendProvider) {
        TensorOps.backendProvider = Objects.requireNonNull(backendProvider);
    }

    private static TensorBackend backendFor(Device device) {
        return Objects.requireNonNull(backendProvider, "Backend provider has not been configured.").backendFor(device);
    }

    private static void sameDevice(Tensor a, Tensor b) {
        if (a.getDevice() != b.getDevice()) {
            throw new InvalidDeviceException("Devices do not match.");
        }
    }

    private static void sameShape(Tensor a, Tensor b) {
        if (!Arrays.equals(a.getShape(), b.getShape())) {
            throw new IllegalArgumentException("Tensor shapes do not match.");
        }
    }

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

    public static void add_(Tensor a, Tensor b) {
        sameDevice(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            throw new IllegalStateException(
                    "In-place operations are not supported during autograd."
            );
        }

        backendFor(a.getDevice()).add_(a, b);
    }

    public static void subtract_(Tensor a, Tensor b) {
        sameDevice(a, b);

        if (a.requiresGrad() || b.requiresGrad()) {
            throw new IllegalStateException(
                    "In-place operations are not supported during autograd."
            );
        }

        backendFor(a.getDevice()).subtract_(a, b);
    }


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
