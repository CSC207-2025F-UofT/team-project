package interface_adapter.companion;

import use_case.companion.CompanionService;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

public final class CompanionController implements AutoCloseable {
    private final CompanionService service;
    private final CompanionPresenter presenter;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    public CompanionController(CompanionService service, CompanionPresenter presenter) {
        this.service = service;
        this.presenter = presenter;
    }

    public void initialize() { worker.execute(() -> presenter.present(service, "Hello!")); }

    public void setUserName(String name) {
        worker.execute(() -> {
            try {
                service.setUserName(name);
                presenter.present(service, "Your name was saved.");
            } catch (IllegalArgumentException | IOException e) {
                presenter.present(service, "Could not save your name: " + e.getMessage());
            }
        });
    }

    /** Reports save success or an error on the EDT for the first-use flow. */
    public void saveUserName(String name, Consumer<String> completion) {
        worker.execute(() -> {
            String error = null;
            try {
                service.setUserName(name);
                presenter.present(service, "Your name was saved.");
            } catch (IllegalArgumentException | IOException | SecurityException failure) {
                error = "Could not save your name: " + failure.getMessage();
                presenter.present(service, error);
            }
            String result = error;
            SwingUtilities.invokeLater(() -> completion.accept(result));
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
                presenter.present(service, awarded ? service.encouragement()
                        : "This session was already counted.");
            } catch (IllegalArgumentException | IOException e) {
                presenter.present(service, "Could not save progress: " + e.getMessage());
            }
        });
    }

    public void recoverRewards(List<String> sessionIds, boolean reportEmpty) {
        List<String> eligible = List.copyOf(sessionIds);
        worker.execute(() -> {
            try {
                int recovered = service.recoverRewards(eligible);
                if (recovered > 0) {
                    presenter.present(service, "Recovered " + recovered + " focus reward(s).");
                } else if (reportEmpty) {
                    presenter.present(service, "No pending focus rewards.");
                }
            } catch (IllegalArgumentException | IOException failure) {
                presenter.present(service, "Could not recover focus rewards. Use Retry rewards after fixing storage.");
            }
        });
    }

    @Override
    public void close() { worker.shutdown(); }
}
