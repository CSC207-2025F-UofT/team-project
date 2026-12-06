package interface_adapter.comments;

import entity.CommentVisibility;
import java.util.List;

/**
 * Immutable presentation data. The Swing view does not receive use-case output objects.
 */
public final class CommentsState {
    private final String viewer;
    private final String paperId;
    private final CommentVisibility visibility;
    private final List<Entry> entries;
    private final String selectedId;
    private final String message;

    public CommentsState(
            String viewer,
            String paperId,
            CommentVisibility visibility,
            List<Entry> entries,
            String selectedId,
            String message) {
        this.viewer = viewer;
        this.paperId = paperId;
        this.visibility = visibility;
        this.entries = List.copyOf(entries);
        this.selectedId = selectedId;
        this.message = message;
    }

    public String getViewer() {
        return viewer;
    }

    public String getPaperId() {
        return paperId;
    }

    public CommentVisibility getVisibility() {
        return visibility;
    }

    public List<Entry> getEntries() {
        return entries;
    }

    public String getSelectedId() {
        return selectedId;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Full editor text and a separately formatted list row for one authorized comment.
     */
    public static final class Entry {
        private final String id;
        private final String author;
        private final String text;
        private final boolean editable;
        private final String rowText;

        public Entry(String id, String author, String text, boolean editable, String rowText) {
            this.id = id;
            this.author = author;
            this.text = text;
            this.editable = editable;
            this.rowText = rowText;
        }

        public String getId() {
            return id;
        }

        public String getAuthor() {
            return author;
        }

        public String getText() {
            return text;
        }

        public boolean isEditable() {
            return editable;
        }

        public String getRowText() {
            return rowText;
        }
    }
}
