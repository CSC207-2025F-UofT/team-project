package tensor;

import tensor.backend.BackendFactory;
import tensor.backend.BackendProvider;
import tensor.backend.TensorBackend;
import tensor.storage.Storage;
import tensor.storage.StorageFactory;

/**
 * Connects tensor allocation and operations to the configured storage and backend factories.
 */
public class HardwareConfig implements TensorProvider, BackendProvider {

    /**
     * Allocates storage on the requested device.
     *
     * @param device the storage device
     * @param size the number of elements
     * @return the allocated storage
     */
    @Override
    public Storage allocate(Device device, int size) {
        return StorageFactory.alloc(device, size);
    }

    /**
     * Adds a tensor into another tensor in place using the appropriate backend.
     *
     * @param a the destination tensor
     * @param b the tensor to add
     */
    @Override
    public void add_(Tensor a, Tensor b) {
        BackendFactory.backendFor(a.getDevice()).add_(a, b);
    }

    /**
     * Looks up the numerical backend associated with a device.
     *
     * @param device the requested device
     * @return the matching backend
     */
    @Override
    public TensorBackend backendFor(Device device) {
        return BackendFactory.backendFor(device);
    }

    /**
     * Configures the tensor and tensor-operation providers with these hardware bindings.
     */
    public static void initialize() {
        HardwareConfig bindings = new HardwareConfig();

        Tensor.configureProvider(bindings);
        TensorOps.configureBackendProvider(bindings);
    }
}
