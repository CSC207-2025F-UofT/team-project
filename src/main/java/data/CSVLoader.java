package data;

import tensor.Device;
import tensor.Tensor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

public class CSVLoader extends Dataloader {
    private final List<float[]> data;
    private final List<float[]> labels;
    private final int[] indices;
    private final int[] data_shape;
    private final int[] label_shape;


    public CSVLoader(Path data_path, Path label_path, int[] data_shape, int[] label_shape, Device device, Random random) throws IOException {
        super(device, random);

        this.data_shape = data_shape;
        this.label_shape = label_shape;
        this.data = Utilities.readCSVtoArray(data_path);
        this.labels = Utilities.readCSVtoArray(label_path);
        this.size = labels.size();

        this.indices = Utilities.range(size);
    }

    @Override
    public Batch getBatch(int batchSize) {
        Utilities.partialShuffle(indices, batchSize, random);

        int data_size = Tensor.flatDimension(data_shape);
        int label_size = Tensor.flatDimension(label_shape);
        float[] bdata = new float[batchSize * data_size];
        float[] blabels = new float[batchSize * label_size];
        for (int b = 0; b < batchSize; b++) {
            int idx = indices[b];
            if (data_size >= 0) System.arraycopy(data.get(idx), 0, bdata, b * data_size, data_size);
            if (label_size >= 0) System.arraycopy(labels.get(idx), 0, blabels, b * label_size, label_size);
        }

        int[] batchDataShape = new int[data_shape.length + 1];
        batchDataShape[0] = batchSize;
        System.arraycopy(data_shape, 0, batchDataShape, 1, data_shape.length);
        int[] batchLabelShape = new int[label_shape.length + 1];
        batchLabelShape[0] = batchSize;
        System.arraycopy(label_shape, 0, batchLabelShape, 1, label_shape.length);


        return new Batch(
                new Tensor(batchDataShape, bdata, device),
                new Tensor(batchLabelShape, blabels, device)
        );
    }
}
