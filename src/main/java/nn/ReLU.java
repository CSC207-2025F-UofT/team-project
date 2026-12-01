package nn;

import tensor.Tensor;

import java.util.List;

public class ReLU extends Module {
    @Override
    public Tensor forward(Tensor input) {
        return Functions.relu(input);
    }

    @Override
    public List<Tensor> parameters() {
        return List.of();
    }
}
