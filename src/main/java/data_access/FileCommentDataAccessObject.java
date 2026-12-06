package data_access;

import entity.Comment;
import entity.CommentVisibility;
import use_case.comments.CommentDataAccessInterface;
import use_case.comments.CommentStorageException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Stores version 1 paper threads. Each write locks and reloads before replacing the JSON file. */
public final class FileCommentDataAccessObject implements CommentDataAccessInterface {
    // Java prohibits overlapping OS file locks within a single JVM.
    private static final Object WRITE_LOCK = new Object();
    private final Path file;

    public FileCommentDataAccessObject(Path file) {
        this.file = file.toAbsolutePath().normalize();
    }

    private Map<String, Comment> load() {
        try {
            JSONObject root = new JSONObject(Files.readString(file, StandardCharsets.UTF_8));
            if (root.getInt("version") != 1) {
                throw new IllegalArgumentException("Unsupported comment file version.");
            }
            JSONArray rows = root.getJSONArray("comments");
            Map<String, Comment> loaded = new LinkedHashMap<>();
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                Comment comment = new Comment(row.getString("id"), row.getString("paperId"),
                        row.getString("author"), row.getString("text"),
                        CommentVisibility.valueOf(row.getString("visibility")),
                        Instant.parse(row.getString("createdAt")), Instant.parse(row.getString("updatedAt")));
                if (loaded.put(comment.getId(), comment) != null) {
                    throw new IllegalArgumentException("Duplicate comment ID.");
                }
            }
            return loaded;
        }
        catch (NoSuchFileException exception) {
            return new LinkedHashMap<>();
        }
        catch (IOException | JSONException | IllegalArgumentException | DateTimeParseException exception) {
            throw new CommentStorageException("Could not read comments.", exception);
        }
    }

    @Override
    public List<Comment> findByPaper(String paperId) {
        return thread(load(), paperId);
    }

    private List<Comment> thread(Map<String, Comment> all, String paperId) {
        return all.values().stream().filter(comment -> comment.getPaperId().equals(paperId))
                .collect(Collectors.toList());
    }

    @Override
    public Comment findById(String id) {
        return load().get(id);
    }

    @Override
    public List<Comment> add(Comment comment) {
        return write(comment.getPaperId(), all -> {
            if (all.putIfAbsent(comment.getId(), comment) != null) {
                throw new CommentStorageException("A comment with that ID already exists.", null);
            }
        });
    }

    @Override
    public List<Comment> update(Comment original, String text, Instant editedAt) {
        return write(original.getPaperId(), all -> {
            Comment current = matching(all, original);
            all.put(current.getId(), current.withText(text, editedAt));
        });
    }

    @Override
    public List<Comment> delete(Comment original) {
        return write(original.getPaperId(), all -> all.remove(matching(all, original).getId()));
    }

    private Comment matching(Map<String, Comment> all, Comment expected) {
        Comment current = all.get(expected.getId());
        if (current == null || !current.getText().equals(expected.getText())
                || !current.getUpdatedAt().equals(expected.getUpdatedAt())
                || !current.getPaperId().equals(expected.getPaperId())
                || !current.getAuthor().equals(expected.getAuthor())
                || current.getVisibility() != expected.getVisibility()
                || !current.getCreatedAt().equals(expected.getCreatedAt())) {
            throw new IllegalArgumentException("This comment has changed. Refresh before editing or deleting it.");
        }
        return current;
    }

    private List<Comment> write(String paperId, Consumer<Map<String, Comment>> change) {
        synchronized (WRITE_LOCK) {
            try {
                Files.createDirectories(file.getParent());
                Path lockFile = file.resolveSibling(file.getFileName() + ".lock");
                // A stable sibling lock survives the atomic replacement of the data file.
                try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                     FileLock ignored = channel.lock()) {
                    Map<String, Comment> all = load();
                    change.accept(all);
                    persist(all);
                    return thread(all, paperId);
                }
            }
            catch (IOException exception) {
                throw new CommentStorageException("Could not save comments.", exception);
            }
        }
    }

    private void persist(Map<String, Comment> next) throws IOException {
        JSONArray rows = new JSONArray();
        for (Comment comment : next.values()) {
            rows.put(new JSONObject().put("id", comment.getId()).put("paperId", comment.getPaperId())
                    .put("author", comment.getAuthor()).put("text", comment.getText())
                    .put("visibility", comment.getVisibility().name())
                    .put("createdAt", comment.getCreatedAt().toString())
                    .put("updatedAt", comment.getUpdatedAt().toString()));
        }
        String json = new JSONObject().put("version", 1).put("comments", rows).toString(2);
        Path temporary = null;
        try {
            temporary = Files.createTempFile(file.getParent(), "comments-", ".tmp");
            Files.writeString(temporary, json, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            if (temporary != null) {
                try { Files.deleteIfExists(temporary); }
                catch (IOException ignored) { /* Preserve the original storage error. */ }
            }
        }
    }
}
