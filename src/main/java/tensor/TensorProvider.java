
package tensor;

import tensor.storage.Storage;

/**
 * Supplies tensor storage allocation and gradient-accumulation operations.
 */
public interface TensorProvider {
    /**
     * Allocates storage for a specified number of tensor elements.
     *
     * @param device the target device
     * @param size the number of elements
     * @return the allocated storage
     */
    Storage allocate(Device device, int size);
    /**
     * Adds the second tensor into the first tensor in place.
     *
     * @param a the tensor to modify
     * @param b the tensor whose values are added
     */
    void add_(Tensor a, Tensor b);
}
