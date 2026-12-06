package entity;

import java.time.Instant;
import java.util.Objects;

/**
 * An immutable comment attached to a stable paper ID and an author.
 */
public final class Comment {
    public static final int MAX_TEXT_LENGTH = 2000;
    private final String id;
    private final String paperId;
    private final String author;
    private final String text;
    private final CommentVisibility visibility;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Comment(String id, String paperId, String author, String text,
                   CommentVisibility visibility, Instant createdAt, Instant updatedAt) {
        this.id = required(id);
        this.paperId = required(paperId);
        this.author = required(author);
        this.text = required(text).trim();
        if (this.text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("Comments must be at most 2000 characters.");
        }
        this.visibility = Objects.requireNonNull(visibility);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("An edit cannot predate its comment.");
        }
    }

    private static String required(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Comment fields must not be blank.");
        }
        return value;
    }

    public Comment withText(String updatedText, Instant time) {
        return new Comment(id, paperId, author, updatedText, visibility, createdAt,
                time.isBefore(updatedAt) ? updatedAt : time);
    }

    public String getId() {
        return id;
    }

    public String getPaperId() {
        return paperId;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public CommentVisibility getVisibility() {
        return visibility;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
