
package tensor;

import tensor.storage.Storage;

public interface TensorProvider {
    Storage allocate(Device device, int size);
    void add(Tensor a, Tensor b);
}
