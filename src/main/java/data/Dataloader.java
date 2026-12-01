package data;

import tensor.Device;
import tensor.Tensor;

import java.util.Random;

public abstract class Dataloader {
    protected final Device device;
    protected final Random random;
    protected int size;

    protected Dataloader(Device device, Random random) {
        this.device = device;
        this.random = random;
    }

    public int size() {
        return size;
    }

    public abstract Batch getBatch(int batch_size);

    public static class Batch {
        private final Tensor images;
        private final Tensor labels;

        Batch(Tensor images, Tensor labels) {
            this.images = images;
            this.labels = labels;
        }

        public Tensor getImages() {
            return images;
        }

        public Tensor getLabels() {
            return labels;
        }
    }
}
