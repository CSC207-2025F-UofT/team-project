package demos;

import tensor.Tensor;
import tensor.TensorOps;
import tensor.Device;
import tensor.backend.BackendFactory;
import tensor.backend.TensorBackend;

import java.util.Random;

public class SinTrainingDemo {

    public static void main(String[] args) {
        TensorBackend backend = BackendFactory.backendFor(Device.CPU);
        Random rng = new Random(207);

        int m = 64;
        int n = 64;
        float learningRate = 0.0005f;

        Tensor A = Tensor.random(new int[]{m}, Device.CPU, true);
        Tensor B = Tensor.random(new int[]{m}, Device.CPU, true);
        Tensor C = Tensor.random(new int[]{m}, Device.CPU, true);
        Tensor D = Tensor.zeroes(new int[]{m}, Device.CPU, true);

        Tensor lr = Tensor.zeroes(new int[]{m}, Device.CPU, false);
        backend.fill_(lr, learningRate);
        Tensor sumScale = new Tensor((float) m);

        for (int epoch = 0; epoch <= 5000; epoch++) {
            float totalLoss = 0.0f;

            for (int i = 0; i < n; i++) {
                float x = (float) (2 * Math.PI * rng.nextFloat());
                float y = (float) Math.sin(x);

                float[] values = new float[m];
                java.util.Arrays.fill(values, x);

                Tensor input = new Tensor(new int[]{m}, values);
                Tensor target = new Tensor(new int[]{1}, new float[]{y});

                Tensor h = TensorOps.relu(TensorOps.add(TensorOps.multiply(A, input), B));
                Tensor output = TensorOps.add(TensorOps.multiply(C, h), D);
                Tensor prediction = TensorOps.multiply(TensorOps.mean(output), sumScale);

                Tensor error = TensorOps.subtract(prediction, target);
                Tensor loss = TensorOps.mean(TensorOps.multiply(error, error));

                loss.backward();

                backend.subtract_(A, backend.multiply(lr, A.getGrad()));
                backend.subtract_(B, backend.multiply(lr, B.getGrad()));
                backend.subtract_(C, backend.multiply(lr, C.getGrad()));
                backend.subtract_(D, backend.multiply(lr, D.getGrad()));

                A.zeroGrad();
                B.zeroGrad();
                C.zeroGrad();
                D.zeroGrad();

                totalLoss += loss.get(new int[]{0});
            }

            if (epoch % 100 == 0) {
                System.out.printf("Epoch %d | Loss: %.6f%n", epoch, totalLoss / n);
            }
        }

        System.out.println("\nActual vs Predicted:");

        for (int i = 1; i < 16; i++) {
            float x = (float) (i * Math.PI / 8);

            float[] values = new float[m];
            java.util.Arrays.fill(values, x);
            Tensor input = new Tensor(new int[]{m}, values);
            Tensor h = TensorOps.relu(TensorOps.add(TensorOps.multiply(A, input), B));
            Tensor output = TensorOps.add(TensorOps.multiply(C, h), D);
            Tensor prediction = TensorOps.multiply(TensorOps.mean(output), sumScale);
            System.out.printf("x=%.2f | sin(x)=%.4f | predicted=%.4f%n", x, Math.sin(x), prediction.get(new int[]{0}));
        }
    }
}