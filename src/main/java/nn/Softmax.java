package nn;

import tensor.Tensor;
import tensor.TensorOps;

import java.util.List;

public class Softmax extends Module{
    @Override
    public Tensor forward(Tensor input) {
        Tensor exp = TensorOps.exp(input);
        return TensorOps.divide(exp, TensorOps.dot(exp, Tensor.ones(input.getShape(), input.getDevice(), true)));
    }

    @Override
    public List<Tensor> parameters() {
        return List.of();
    }
}
