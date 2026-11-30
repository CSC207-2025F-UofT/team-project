package interface_adapter.companion;

import use_case.companion.CompanionService;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CompanionController implements AutoCloseable {
    private final CompanionService service;
    private final CompanionPresenter presenter;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    public CompanionController(CompanionService service, CompanionPresenter presenter) {
        this.service = service;
        this.presenter = presenter;
    }

    public void initialize() { worker.execute(() -> presenter.present(service, "Hello!")); }

    public void rename(String name) {
        worker.execute(() -> {
            try {
                service.rename(name);
                presenter.present(service, "Companion name saved.");
            } catch (IllegalArgumentException | IOException e) {
                presenter.present(service, "Could not save companion name: " + e.getMessage());
            }
        });
    }

    public void interact() {
        worker.execute(() -> presenter.present(service, service.interact()));
    }

    /** Call only for a newly completed focus session, never when loading history. */
    public void completedSession(String sessionId) {
        worker.execute(() -> {
            try {
                boolean awarded = service.completedSession(sessionId);
                presenter.present(service, awarded ? "Great work completing your focus session!"
                        : "This session was already counted.");
            } catch (IllegalArgumentException | IOException e) {
                presenter.present(service, "Could not save progress: " + e.getMessage());
            }
        });
    }

    @Override
    public void close() { worker.shutdown(); }
}
