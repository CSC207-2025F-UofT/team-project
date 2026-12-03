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
    private final int[] dataShape;
    private final int[] labelShape;


    public CSVLoader(Path data_path, Path label_path, int[] dataShape, int[] labelShape,
                     Device device, Random random) throws IOException {
        super(device, random);

        this.dataShape = dataShape;
        this.labelShape = labelShape;
        this.data = Utilities.readCSVtoArray(data_path);
        this.labels = Utilities.readCSVtoArray(label_path);
        this.size = labels.size();

        this.indices = Utilities.range(size);
    }

    @Override
    public Batch getBatch(int batchSize) {
        Utilities.partialShuffle(indices, batchSize, random);

        int dataSize = Tensor.flatDimension(dataShape);
        int labelSize = Tensor.flatDimension(labelShape);
        float[] bdata = new float[batchSize * dataSize];
        float[] blabels = new float[batchSize * labelSize];
        for (int b = 0; b < batchSize; b++) {
            int idx = indices[b];
            if (dataSize >= 0) {
                System.arraycopy(data.get(idx), 0, bdata, b * dataSize, dataSize);
            }
            if (labelSize >= 0) {
                System.arraycopy(labels.get(idx), 0, blabels, b * labelSize, labelSize);
            }
        }

        int[] batchDataShape = new int[dataShape.length + 1];
        batchDataShape[0] = batchSize;
        System.arraycopy(dataShape, 0, batchDataShape, 1, dataShape.length);
        int[] batchLabelShape = new int[labelShape.length + 1];
        batchLabelShape[0] = batchSize;
        System.arraycopy(labelShape, 0, batchLabelShape, 1, labelShape.length);


        return new Batch(
                new Tensor(batchDataShape, bdata, device),
                new Tensor(batchLabelShape, blabels, device)
        );
    }
}
