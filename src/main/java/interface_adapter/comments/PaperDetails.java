package interface_adapter.comments;

import java.util.Objects;

/**
 * Paper metadata supplied by the paper feature; comments only store its stable ID.
 */
public final class PaperDetails {
    private final String id;
    private final String title;
    private final String abstractText;

    public PaperDetails(String id, String title, String abstractText) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.abstractText = Objects.requireNonNull(abstractText);
        if (id.isBlank()) {
            throw new IllegalArgumentException("A paper needs an ID.");
        }
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAbstractText() {
        return abstractText;
    }

    @Override
    public String toString() {
        return title;
    }
}
