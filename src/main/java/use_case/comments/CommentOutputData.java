package use_case.comments;

import entity.Comment;
import entity.CommentVisibility;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * A safe display snapshot; only authorized comments are put in this output.
 */
public final class CommentOutputData {
    private final String viewer;
    private final String paperId;
    private final CommentVisibility visibility;
    private final List<Entry> entries;
    private final String selectedId;
    private final String message;

    public CommentOutputData(String viewer, CommentInputData input, List<Comment> comments,
                             String selectedId, String message) {
        this.viewer = viewer;
        this.paperId = input.getPaperId();
        this.visibility = input.getVisibility();
        this.entries = comments.stream().map(comment -> new Entry(comment, viewer))
                .collect(Collectors.toUnmodifiableList());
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

    public static final class Entry {
        private final String id;
        private final String author;
        private final String text;
        private final Instant createdAt;
        private final Instant updatedAt;
        private final boolean editable;

        private Entry(Comment comment, String viewer) {
            id = comment.getId();
            author = comment.getAuthor();
            text = comment.getText();
            createdAt = comment.getCreatedAt();
            updatedAt = comment.getUpdatedAt();
            editable = author.equals(viewer);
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

        public Instant getCreatedAt() {
            return createdAt;
        }

        public Instant getUpdatedAt() {
            return updatedAt;
        }

        public boolean isEditable() {
            return editable;
        }
    }
}
