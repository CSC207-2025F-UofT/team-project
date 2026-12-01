package nn;

import tensor.Tensor;

import java.util.List;

public class LogSoftmax extends Module {
    @Override
    public Tensor forward(Tensor input) {
        return Functions.log_softmax(input);
    }

    @Override
    public List<Tensor> parameters() {
        return List.of();
    }
}
