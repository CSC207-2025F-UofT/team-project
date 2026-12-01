package nn;

import java.io.*;
import java.util.List;

import tensor.Tensor;

public abstract class Module {
    public abstract Tensor forward(Tensor input);
    public abstract List<Tensor> parameters();

    public void toFile(String path) throws IOException {
        try(var out = new BufferedOutputStream(new FileOutputStream(path))) {
            save(out);
        }
    }

    public void fromFile(String path) throws FileNotFoundException {
        try(var in = new BufferedInputStream(new FileInputStream(path))) {
            load(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void save(BufferedOutputStream out) throws IOException {
        for (Tensor t : parameters()) {
            t.save(out);
        };
    }

    private void load(BufferedInputStream in) throws IOException {
        for (Tensor t : parameters()) {
            t.load(in);
        };
    }
}
