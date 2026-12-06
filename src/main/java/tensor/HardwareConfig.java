package tensor;

import tensor.backend.BackendFactory;
import tensor.backend.BackendProvider;
import tensor.backend.TensorBackend;
import tensor.storage.Storage;
import tensor.storage.StorageFactory;

public class HardwareConfig implements TensorProvider, BackendProvider {

    @Override
    public Storage allocate(Device device, int size) {
        return StorageFactory.alloc(device, size);
    }

    @Override
    public void add(Tensor a, Tensor b) {
        BackendFactory.backendFor(a.getDevice()).add_(a, b);
    }

    @Override
    public TensorBackend backendFor(Device device) {
        return BackendFactory.backendFor(device);
    }

    public static void initialize() {
        HardwareConfig bindings = new HardwareConfig();

        Tensor.configureProvider(bindings);
        TensorOps.configureBackendProvider(bindings);
    }
}
