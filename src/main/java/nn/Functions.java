package nn;

import tensor.Tensor;
import tensor.TensorOps;
import tensor.Device;

public class Functions {
    public static Tensor cross_entropy_loss(Tensor pred, Tensor target) {
        return TensorOps.multiply(TensorOps.dot(target, TensorOps.log(Functions.softmax(pred))), TensorOps.subtract(Tensor.zeroes(pred.getShape(), pred.getDevice(), pred.requiresGrad()), Tensor.ones(pred.getShape(), pred.getDevice(), pred.requiresGrad())));
    }

    public static Tensor mse_loss(Tensor pred, Tensor target) {
        Tensor d = TensorOps.subtract(target, pred);
        return TensorOps.mean(TensorOps.multiply(d, d));
    }

    public static Tensor softmax(Tensor input) {
        Tensor exp = TensorOps.exp(input);
        return TensorOps.divide(exp, TensorOps.dot(exp, Tensor.ones(input.getShape(), input.getDevice(), true)));
    }

    public static Tensor one_hot(int size, int[] indexes, Device device, Boolean requires_grad) {
        Tensor t = Tensor.zeroes(new int[]{size}, device, requires_grad);
        for (int idx : indexes) {
            t.set(new int[]{idx}, 1f);
        }
        return t;
    }

    public static Tensor relu(Tensor input) {
        return TensorOps.relu(input);
    }
}
