package tensor.backend;

import tensor.Device;

public class BackendFactory {

    private static final TensorBackend CUDA_BACKEND = new CudaBackend();
    private static final TensorBackend CPU_BACKEND = new CpuBackend();


    public static TensorBackend backendFor(Device device) {
        switch (device) {
            case CPU:
                return CPU_BACKEND;
            case CUDA:
                return CUDA_BACKEND;
            default:
                throw new IllegalArgumentException("Invalid Device");
        }
    }
}
