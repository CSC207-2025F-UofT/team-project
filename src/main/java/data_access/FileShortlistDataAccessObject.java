package data_access;

import entity.JobPosting;
import entity.Shortlist;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.add_to_shortlist.AddToShortlistDataAccessInterface;
import use_case.ai_resume_tailor.TailorResumeJobDataAccessInterface;
import use_case.remove_from_shortlist.RemoveFromShortlistDataAccessInterface;
import use_case.view_shortlist.ViewShortlistDataAccessInterface;

/** File-based persistence for users' shortlisted job postings. */
public final class FileShortlistDataAccessObject
    implements AddToShortlistDataAccessInterface,
        ViewShortlistDataAccessInterface,
        RemoveFromShortlistDataAccessInterface,
        TailorResumeJobDataAccessInterface {

  private static final ConcurrentMap<Path, Object> PROCESS_LOCKS = new ConcurrentHashMap<>();

  private final Path filePath;
  private final Object processLock;

  /**
   * Constructs a file-based shortlist repository.
   *
   * @param filePath the JSON storage file
   */
  public FileShortlistDataAccessObject(Path filePath) {
    this.filePath = Objects.requireNonNull(filePath).toAbsolutePath().normalize();
    this.processLock = PROCESS_LOCKS.computeIfAbsent(this.filePath, ignored -> new Object());
  }

  @Override
  public boolean saveIfAbsent(String userId, JobPosting posting) {
    Objects.requireNonNull(posting, "Posting must not be null.");

    // Coordinate separate DAO instances within this Java process.
    synchronized (processLock) {
      try {
        Files.createDirectories(filePath.getParent());
        Path lockPath = filePath.resolveSibling(filePath.getFileName() + ".lock");

        // Lock a separate file because the JSON file is atomically replaced.
        try (FileChannel channel =
                FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            FileLock lock = channel.lock()) {

          JSONObject document = readDocument();
          Shortlist shortlist = loadShortlist(document, userId);

          if (!shortlist.addPosting(posting)) {
            return false;
          }

          JSONArray postings = new JSONArray();
          for (JobPosting saved : shortlist.getPostings()) {
            postings.put(SavedJobPostingJsonMapper.toJson(saved));
          }

          document.put(userId, postings);
          writeDocument(document);
          return true;
        }
      } catch (IOException | OverlappingFileLockException | SecurityException exception) {
        throw new IllegalStateException("Cannot save shortlist file.", exception);
      }
    }
  }

  @Override
  public Optional<JobPosting> removeIfPresent(String userId, String postingId) {
    Objects.requireNonNull(userId, "User ID must not be null.");
    Objects.requireNonNull(postingId, "Posting ID must not be null.");

    synchronized (processLock) {
      try {
        Files.createDirectories(filePath.getParent());
        Path lockPath = filePath.resolveSibling(filePath.getFileName() + ".lock");

        // Use the same file lock as saving to prevent concurrent lost updates.
        try (FileChannel channel =
                FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            FileLock lock = channel.lock()) {

          JSONObject document = readDocument();
          Shortlist shortlist = loadShortlist(document, userId);

          // Find the posting before removing it so its details can be returned.
          Optional<JobPosting> removed = shortlist.getPostings().stream()
              .filter(posting -> postingId.equals(posting.getStableId()))
              .findFirst();

          if (removed.isEmpty()) {
            return Optional.empty();
          }

          shortlist.removePosting(postingId);

          // Persist the updated shortlist without changing other users' data.
          JSONArray postings = new JSONArray();
          for (JobPosting saved : shortlist.getPostings()) {
            postings.put(SavedJobPostingJsonMapper.toJson(saved));
          }

          document.put(userId, postings);
          writeDocument(document);

          // Report success only after the updated document has been saved.
          return removed;
        }
      } catch (IOException | OverlappingFileLockException | SecurityException exception) {
        throw new IllegalStateException("Cannot remove saved posting.", exception);
      }
    }
  }

  @Override
  public List<JobPosting> getSavedPostings(String userId) {
    synchronized (processLock) {
      JSONObject document = readDocument();
      return loadShortlist(document, userId).getPostings();
    }
  }

  private Shortlist loadShortlist(JSONObject document, String userId) {
    Shortlist shortlist = new Shortlist(userId);

    if (document.has(userId)) {
      try {
        JSONArray postings = document.getJSONArray(userId);

        for (int i = 0; i < postings.length(); i++) {
          JobPosting posting =
              SavedJobPostingJsonMapper.fromJson(postings.getJSONObject(i));

          if (!shortlist.addPosting(posting)) {
            throw new IllegalStateException("Duplicate saved posting.");
          }
        }
      } catch (JSONException | IllegalArgumentException exception) {
        throw new IllegalStateException("Invalid shortlist data.", exception);
      }
    }

    return shortlist;
  }

  private JSONObject readDocument() {
    try {
      if (Files.notExists(filePath)) {
        return new JSONObject();
      }

      String content = Files.readString(filePath, StandardCharsets.UTF_8);
      return new JSONObject(content);
    } catch (IOException | JSONException exception) {
      throw new IllegalStateException("Cannot read shortlist file.", exception);
    }
  }

  private void writeDocument(JSONObject document) {
    Path temporaryFile = null;

    try {
      Path directory = filePath.getParent();
      Files.createDirectories(directory);

      temporaryFile = Files.createTempFile(directory, "shortlist-", ".tmp");

      Files.writeString(
          temporaryFile, document.toString(2), StandardCharsets.UTF_8);

      Files.move(
          temporaryFile,
          filePath,
          StandardCopyOption.ATOMIC_MOVE,
          StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException exception) {
      throw new IllegalStateException("Cannot save shortlist file.", exception);
    } finally {
      if (temporaryFile != null) {
        try {
          Files.deleteIfExists(temporaryFile);
        } catch (IOException ignored) {
          // The existing shortlist file remains untouched.
        }
      }
    }
  }
}