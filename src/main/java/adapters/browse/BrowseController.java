package adapters.browse;

import uses.browse.BrowseInputBoundary;
import uses.browse.BrowseInputData;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Controller for the browse use case, which loads products a block at a time using the user's
 * search and filters: turns the view's request into input data.
 */
public final class BrowseController {
    private final BrowseInputBoundary interactor;
    private final ExecutorService executor;

    public BrowseController(BrowseInputBoundary interactor) {
        this.interactor = interactor;
        this.executor = Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "browse-controller");
            thread.setDaemon(true);
            return thread;
        });
    }

    /** Starts a new search with the given filters. */
    public void loadFirstBlock(int blockSize, FilterForm form) {
        executor.execute(() -> interactor.execute(new BrowseInputData(blockSize, true,
                form.getSearchText(), form.getColors(), form.getGender(),
                form.getMinPrice(), form.getMaxPrice())));
    }

    public void loadNextBlock(int blockSize) {
        executor.execute(() -> interactor.execute(new BrowseInputData(blockSize, false)));
    }
}
