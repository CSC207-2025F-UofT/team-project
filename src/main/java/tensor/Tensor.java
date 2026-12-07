
package tensor;

import tensor.storage.Storage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


/**
 * Represents a multidimensional tensor and its automatic-differentiation state.
 */
public class Tensor {

    private static TensorProvider tensorProvider = new HardwareConfig();
    private Storage storage;
    private int[] shape;
    private int[] strides;
    private boolean requiresGrad;
    private Tensor grad;
    private Set<Tensor> parents;
    private Runnable backwardFunction;

    /**
     * Sets the provider used for storage allocation and gradient accumulation.
     *
     * @param provider the tensor provider
     */
    public static void configureProvider(TensorProvider provider) {
        Tensor.tensorProvider = Objects.requireNonNull(provider);
    }

    /**
     * Returns the currently configured tensor provider.
     *
     * @return the configured provider
     */
    private static TensorProvider provider() {
        return Objects.requireNonNull(tensorProvider, "Tensor provider has not been configured.");
    }

    /**
     * Constructs a tensor by copying supplied values into allocated device storage.
     *
     * @param shape the tensor dimensions
     * @param data the flattened tensor values
     * @param device the storage device
     * @param requiresGrad whether gradients are tracked
     * @throws IllegalArgumentException if the shape and data length disagree
     */
    public Tensor(int[] shape, float[] data, Device device, boolean requiresGrad) {
        int flatDim = flatDimension(shape);
        if (data.length != flatDim) {
            throw new IllegalArgumentException(
                    "Shape and Data mismatch : (shape flat dim) " + flatDim +
                            "!= " + data.length + " data length"
            );
        }

        this.storage = provider().allocate(device, flatDim);
        this.storage.copyFromHost(data);
        this.shape = shape.clone();
        this.strides = contiguousStrides(shape);
        this.requiresGrad = requiresGrad;
        this.grad = null;
        this.parents = new HashSet<>();
        this.backwardFunction = () -> {
        };

    }

    /**
     * Constructs a tensor view using existing storage and explicit strides.
     *
     * @param shape the tensor dimensions
     * @param strides the strides used to index storage
     * @param storage the storage shared by this tensor
     * @param requiresGrad whether gradients are tracked
     */
    private Tensor(int[] shape, int[] strides, Storage storage, boolean requiresGrad) {
        this.shape = shape;
        this.strides = strides;
        this.storage = storage;
        this.requiresGrad = requiresGrad;
        this.grad = null;
        this.parents = new HashSet<>();
        this.backwardFunction = () -> {
        };
    }

    /**
     * Constructs a CPU tensor that does not require gradients.
     *
     * @param shape the tensor dimensions
     * @param data the flattened tensor values
     */
    public Tensor(int[] shape, float[] data) {
        this(shape, data, Device.CPU, false);
    }

    /**
     * Constructs a tensor on the specified device without gradient tracking.
     *
     * @param shape the tensor dimensions
     * @param data the flattened tensor values
     * @param device the storage device
     */
    public Tensor(int[] shape, float[] data, Device device) {
        this(shape, data, device, false);
    }

    /**
     * Constructs a CPU tensor with optional gradient tracking.
     *
     * @param shape the tensor dimensions
     * @param data the flattened tensor values
     * @param requiresGrad whether gradients are tracked
     */
    public Tensor(int[] shape, float[] data, boolean requiresGrad) {
        this(shape, data, Device.CPU, requiresGrad);
    }

    /**
     * Constructs a one-element CPU tensor without gradient tracking.
     *
     * @param scalar the single tensor value
     */
    public Tensor(float scalar) {
        this(new int[]{1}, new float[]{scalar});
    }

    /**
     * Creates a tensor with every element equal to one.
     *
     * @param shape the tensor dimensions
     * @param device the storage device
     * @param requiresGrad whether gradients are tracked
     * @return the initialized tensor
     */
    public static Tensor ones(int[] shape, Device device, boolean requiresGrad) {
        float data[] = new float[flatDimension(shape)];
        Arrays.fill(data, 1.0f);

        return new Tensor(shape, data, device, requiresGrad);
    }

    /**
     * Creates a tensor whose elements are sampled from a standard normal distribution.
     *
     * @param shape the tensor dimensions
     * @param device the storage device
     * @param requiresGrad whether gradients are tracked
     * @return the randomly initialized tensor
     */
    public static Tensor random(int[] shape, Device device, boolean requiresGrad) {
        float data[] = new float[flatDimension(shape)];

        for (int i = 0; i < data.length; i++) {
            data[i] = (float) ThreadLocalRandom.current().nextGaussian();
        }

        return new Tensor(shape, data, device, requiresGrad);
    }

    /**
     * Computes row-major contiguous strides for a shape.
     *
     * @param shape the tensor dimensions
     * @return the contiguous strides
     */
    private static int[] contiguousStrides(int[] shape) {
        int acc = 1;
        int[] strides = new int[shape.length];
        for (int i = shape.length - 1; i >= 0; i--) {
            strides[i] = acc;
            acc *= shape[i];
        }
        return strides;
    }


    /**
     * Returns a storage-sharing view with dimensions and strides reversed, recording a backward rule when needed.
     *
     * @return the transposed tensor view
     */
    public Tensor transpose() {
        int right = shape.length - 1;
        int left = 0;

        int[] shapeCopy = this.shape.clone();
        int[] stridesCopy = this.strides.clone();

        while (right > left) {
            int tempShape = shapeCopy[right];
            shapeCopy[right] = shapeCopy[left];
            shapeCopy[left] = tempShape;

            int tempStride = stridesCopy[right];
            stridesCopy[right] = stridesCopy[left];
            stridesCopy[left] = tempStride;

            left++;
            right--;
        }

        Tensor out = new Tensor(shapeCopy, stridesCopy, this.storage, this.requiresGrad);

        if (this.requiresGrad) {
            out.setBackward(() -> this.addGrad(out.getGrad().transpose()), this);
        }

        return out;
    }

    /**
     * Creates a tensor using storage allocated for the given shape.
     *
     * @param shape the tensor dimensions
     * @param device the storage device
     * @param requiresGrad whether gradients are tracked
     * @return the new tensor
     */
    public static Tensor zeroes(int[] shape, Device device, boolean requiresGrad) {
        Storage storage = provider().allocate(device, flatDimension(shape));
        return new Tensor(shape.clone(), contiguousStrides(shape), storage, requiresGrad);
    }

    /**
     * Calculates the total number of elements described by a shape.
     *
     * @param shape the tensor dimensions
     * @return the element count
     * @throws IllegalArgumentException if any dimension is non-positive
     */
    public static int flatDimension(int[] shape) {
        int dim = 1;
        for (int i : shape) {
            if (i <= 0) {
                throw new IllegalArgumentException("Shape cannot contain non-positive values.");
            }
            dim *= i;
        }
        return dim;
    }

    /**
     * Converts a multidimensional index into a storage offset using tensor strides.
     *
     * @param idx the multidimensional index
     * @return the storage offset
     */
    private int flatIndex(int[] idx) {
        int off = 0;
        for (int i = 0; i < idx.length; i++) {
            off += idx[i] * this.strides[i];
        }
        return off;
    }


    /**
     * Checks whether the tensor uses standard contiguous strides.
     *
     * @return true if the tensor is contiguous
     */
    public boolean isContiguous() {
        return Arrays.equals(this.strides, contiguousStrides(this.shape));
    }

    /**
     * Returns this tensor if contiguous, or copies its logical values into contiguous storage.
     *
     * @return a contiguous tensor
     */
    public Tensor contiguous() {
        if (isContiguous()) {
            return this;
        }

        float src[] = storage.toHostArray();
        float dst[] = new float[flatDimension(shape)];
        int idx[] = new int[shape.length];

        for (int i = 0; i < dst.length; i++) {
            dst[i] = src[flatIndex(idx)];
            for (int j = shape.length - 1; j >= 0; j--) {
                if (++idx[j] < shape[j]) {
                    break;
                }
                idx[j] = 0;
            }
        }

        Tensor out = Tensor.zeroes(shape, getDevice(), requiresGrad);
        out.storage.copyFromHost(dst);
        return out;
    }

    /**
     * Writes an element at a multidimensional index.
     *
     * @param idx the element index
     * @param val the new element value
     */
    public void set(int[] idx, float val) {
        this.storage.set(flatIndex(idx), val);
    }

    /**
     * Reads an element at a multidimensional index.
     *
     * @param idx the element index
     * @return the element value
     */
    public float get(int[] idx) {
        return this.storage.get(flatIndex(idx));
    }

    /**
     * Returns a copy of the tensor strides.
     *
     * @return a copy of the strides
     */
    public int[] getStrides() {
        return this.strides.clone();
    }

    /**
     * Returns a copy of the tensor shape.
     *
     * @return a copy of the shape
     */
    public int[] getShape() {
        return this.shape.clone();
    }

    /**
     * Returns the underlying tensor storage.
     *
     * @return the storage object
     */
    public Storage getStorage() {
        return this.storage;
    }

    /**
     * Returns the device associated with tensor storage.
     *
     * @return the storage device
     */
    public Device getDevice() {
        return this.storage.device();
    }

    /**
     * Reports whether this tensor participates in gradient tracking.
     *
     * @return true if this tensor requires gradients
     */
    public boolean requiresGrad() {
        return this.requiresGrad;
    }

    /**
     * Returns the accumulated gradient tensor, if one exists.
     *
     * @return the gradient tensor, or null if not initialized
     */
    public Tensor getGrad() {
        return this.grad;
    }

    /**
     * Changes whether gradient tracking is enabled for this tensor.
     *
     * @param requiresGrad whether gradients are tracked
     */
    public void setRequiresGrad(boolean requiresGrad) {
        this.requiresGrad = requiresGrad;
    }

    /**
     * Registers a backward function and the tensors that produced this tensor.
     *
     * @param backwardFunction the function that propagates gradients
     * @param parents the input tensors
     */
    public void setBackward(Runnable backwardFunction, Tensor... parents) {
        if (!this.requiresGrad) {
            return;
        }

        this.parents = new HashSet<>(Arrays.asList(parents));
        this.backwardFunction = backwardFunction;
    }

    /**
     * Accumulates an incoming gradient into this tensor using the configured provider.
     *
     * @param gradient the incoming gradient
     * @throws IllegalArgumentException if the gradient shape does not match
     */
    public void addGrad(Tensor gradient) {
        if (!this.requiresGrad) {
            return;
        }

        if (!Arrays.equals(this.shape, gradient.getShape())) {
            throw new IllegalArgumentException("Gradient shape mismatch.");
        }

        if (this.grad == null) {
            this.grad = Tensor.zeroes(this.shape, this.getDevice(), false);
        }

        provider().add_(this.grad, gradient);
    }

    /**
     * Resets an existing gradient tensor to a newly allocated tensor.
     */
    private void resetGrad() {
        if (this.grad == null) {
            return;
        }

        this.grad = Tensor.zeroes(this.shape, this.getDevice(), false);
    }

    /**
     * Adds a tensor and its dependencies to a topologically ordered list.
     *
     * @param tensor the current tensor
     * @param visited the tensors already visited
     * @param topo the resulting topological ordering
     */
    private static void buildTopo(
            Tensor tensor,
            Set<Tensor> visited,
            List<Tensor> topo) {

        if (!visited.contains(tensor)) {
            visited.add(tensor);

            for (Tensor parent : tensor.parents) {
                buildTopo(parent, visited, topo);
            }

            topo.add(tensor);
        }
    }

    /**
     * Runs reverse-mode differentiation starting with a unit gradient for a one-element tensor.
     *
     * @throws IllegalStateException if the output has more than one element
     */
    public void backward() {
        if (flatDimension(this.shape) != 1) {
            throw new IllegalStateException("Require an initial gradient.");
        }

        Tensor gradient = Tensor.zeroes(this.shape, this.getDevice(), false);
        gradient.set(new int[this.shape.length], 1.0f);

        backward(gradient);
    }

    /**
     * Propagates a supplied gradient through the computation graph in reverse topological order.
     *
     * @param gradient the gradient of the output tensor
     */
    public void backward(Tensor gradient) {
        List<Tensor> topo = new ArrayList<>();
        Set<Tensor> visited = new HashSet<>();
        buildTopo(this, visited, topo);

        for (Tensor tensor : topo) {
            if (!tensor.parents.isEmpty()) {
                tensor.resetGrad();
            }
        }

        this.addGrad(gradient);

        for (int i = topo.size() - 1; i >= 0; i--) {
            Tensor tensor = topo.get(i);
            tensor.backwardFunction.run();
        }
    }

    /**
     * Clears existing gradients for this tensor and its reachable graph dependencies.
     */
    public void zeroGrad() {
        List<Tensor> topo = new ArrayList<>();
        Set<Tensor> visited = new HashSet<>();
        buildTopo(this, visited, topo);

        for (Tensor tensor : topo) {
            tensor.resetGrad();
        }
    }

    /**
     * Writes the tensor values in contiguous order to a binary output stream.
     *
     * @param out the destination stream
     * @throws IOException if the tensor values cannot be written
     */
    public void save(OutputStream out) throws IOException {
        DataOutputStream dout = new DataOutputStream(out);

        for (float f : contiguous().getStorage().toHostArray()) {
            dout.writeFloat(f);
        }
        dout.flush();
    }

    /**
     * Reads binary floating-point values into this tensor storage.
     *
     * @param in the source stream
     * @throws IOException if the tensor values cannot be read
     */
    public void load(InputStream in) throws IOException {
        DataInputStream din = new DataInputStream(in);

        float[] data = new float[flatDimension(shape)];
        for (int i = 0; i < data.length; i++) {
            data[i] = din.readFloat();
        }
        storage.copyFromHost(data);
    }
}
