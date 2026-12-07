package adapters.viewProduct;

import uses.viewProduct.ViewProductInputBoundary;
import uses.viewProduct.ViewProductInputData;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Opens a product's page. The lookup runs off the Swing thread, one request at a time. */
public final class ViewProductController {
    private final ViewProductInputBoundary interactor;
    private final ExecutorService executor;

    public ViewProductController(ViewProductInputBoundary interactor) {
        this.interactor = interactor;
        this.executor = Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "view-product-controller");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Loads the given product's details.
     *
     * @param productId the product's ID
     */
    public void execute(String productId) {
        executor.execute(() -> interactor.execute(new ViewProductInputData(productId)));
    }
}
