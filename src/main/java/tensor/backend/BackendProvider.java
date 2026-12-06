
package tensor.backend;

import tensor.Device;

/**
 * Provides numerical backends for tensor devices.
 */
public interface BackendProvider {
    /**
     * Returns the numerical backend for a device.
     *
     * @param device the target device
     * @return the backend for the specified device
     */
    TensorBackend backendFor(Device device);
}
