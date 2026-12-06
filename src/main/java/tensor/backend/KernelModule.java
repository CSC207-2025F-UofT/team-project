package tensor.backend;

public enum KernelModule {
    ELEMENTWISE("/ptx/elementwise.ptx"),
    MATMUL("/ptx/matmul.ptx");

    private final String path;

    KernelModule(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}
