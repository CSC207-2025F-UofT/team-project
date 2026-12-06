
package tensor.backend;

import tensor.Device;

public interface BackendProvider {
    TensorBackend backendFor(Device device);
}
