package interface_adapter.outfit;

import use_case.outfit.OutfitInputBoundary;
import javax.swing.SwingWorker;
import java.util.List;

/** Serialize requests and run storage work off the Swing event thread. */
public final class OutfitController {
    private final OutfitInputBoundary input;
    private final OutfitViewModel model;
    private boolean busy;
    private Runnable pendingFilter;
    public OutfitController(OutfitInputBoundary input, OutfitViewModel model) {
        this.input = input; this.model = model;
    }
    public void load(String tagId) {
        submit(() -> input.load(tagId));
    }
    /** Keeps the latest filter request when another operation is running. */
    public void filterOutfits(String query, String tagId) {
        Runnable action = () -> input.filterOutfits(query, tagId);
        if (busy) {
            pendingFilter = action;
            return;
        }
        submit(action);
    }

    public void createTag(String name) {
        submit(() -> input.createTag(name));
    }
    public void deleteOutfit(String id) {
        submit(() -> input.deleteOutfit(id));
    }
    public void editOutfit(String id, String name, List<String> items, List<String> tags) {
        List<String> itemSnapshot = List.copyOf(items);
        List<String> tagSnapshot = List.copyOf(tags);
        submit(() -> input.editOutfit(id, name, itemSnapshot, tagSnapshot));
    }
    public void createOutfit(String name, List<String> items, List<String> tags) {
        List<String> itemSnapshot = List.copyOf(items);
        List<String> tagSnapshot = List.copyOf(tags);
        submit(() -> input.createOutfit(name, itemSnapshot, tagSnapshot));
    }
    private void submit(Runnable action) {
        if (busy) {
            return;
        }
        busy = true;
        model.setBusy(true);
        new SwingWorker<Void, Void>() {
            protected Void doInBackground() {
                action.run(); return null;
            }
            protected void done() {
                try {
                    get();
                } catch (Exception ex) {
                    model.showError("Unexpected error. Please retry.");
                } finally {
                    busy = false;
                    model.setBusy(false);
                    Runnable next = pendingFilter;
                    pendingFilter = null;
                    if (next != null) {
                        submit(next);
                    }
                }
            }
        }.execute();
    }
}
