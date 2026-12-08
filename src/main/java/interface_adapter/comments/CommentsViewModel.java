package interface_adapter.comments;

import java.util.ArrayList;
import java.util.List;

public final class CommentsViewModel {
    private final List<Runnable> listeners = new ArrayList<>();
    private CommentsState state;
    private String error;

    public CommentsState getState() {
        return state;
    }

    public String getError() {
        return error;
    }

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    public void show(CommentsState state) {
        this.state = state;
        this.error = null;
        notifyListeners();
    }

    public void fail(String error) {
        this.error = error;
        notifyListeners();
    }

    public void clear() {
        state = null;
        error = null;
        notifyListeners();
    }

    private void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
