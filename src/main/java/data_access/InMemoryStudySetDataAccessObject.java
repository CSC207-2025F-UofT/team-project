package data_access;

import entity.EditTimeline;
import entity.StudySet;
import entity.MementoHistory;
import use_case.edit_study_set.LocalHistory;
import use_case.add_flashcard.AddFlashcardDataAccessInterface;
import use_case.create_study_set.CreateStudySetDataAccessInterface;
import use_case.edit_study_set.EditStudySetDataAccessInterface;
import use_case.delete_flashcard.DeleteFlashcardDataAccessInterface;
import use_case.edit_flashcard.EditFlashcardDataAccessInterface;
import use_case.practice_study_set.PracticeStudySetDataAccessInterface;
import use_case.reorder_flashcards.ReorderFlashcardsDataAccessInterface;
import use_case.view_flashcards.ViewFlashcardsDataAccessInterface;
import use_case.cloud.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Shared local working repository. Its legacy save method registers a draft, never a cloud write. */
public class InMemoryStudySetDataAccessObject implements CreateStudySetDataAccessInterface,
    AddFlashcardDataAccessInterface, ViewFlashcardsDataAccessInterface,
    EditFlashcardDataAccessInterface, DeleteFlashcardDataAccessInterface,
    PracticeStudySetDataAccessInterface, ReorderFlashcardsDataAccessInterface,
    EditStudySetDataAccessInterface, LocalHistory, WorkingStudySets {
  private final Map<String, Map<String, StudySet>> sets = new LinkedHashMap<>();
  private final Map<String, Map<String, SetSummary>> indexes = new LinkedHashMap<>();
  private final Map<String, SetSnapshot> baselines = new LinkedHashMap<>();
  private final Map<String, SaveRequest> pending = new LinkedHashMap<>();

  private final Map<String, MementoHistory<SetEdit>> histories = new LinkedHashMap<>();

  private enum Change { MEMBERSHIP, NAME, POSITION }

  /** Only the affected entry is restored. Other sets keep their current cards and cloud state. */
  private static final class SetEdit {
    final Change change;
    final String id;
    final int position;
    final String name;
    final StudySet loaded;
    final SetSnapshot baseline;
    final SaveRequest pendingSave;

    SetEdit(Change change, String id, int position, String name, StudySet loaded,
            SetSnapshot baseline, SaveRequest pendingSave) {
      this.change = change;
      this.id = id;
      this.position = position;
      this.name = name;
      this.loaded = loaded;
      this.baseline = baseline;
      this.pendingSave = pendingSave;
    }
  }

  private SetEdit capture(String user, String id, Change change) {
    List<SetSummary> list = summaries(user);
    int position = 0;
    while (position < list.size() && !list.get(position).id.equals(id)) { position++; }
    boolean exists = position < list.size();
    return new SetEdit(change, id, exists ? position : -1, exists ? list.get(position).name : null,
        sets.getOrDefault(user, Map.of()).get(id), baselines.get(key(user, id)), pending.get(key(user, id)));
  }

  private void record(String user, SetEdit edit) {
    histories.computeIfAbsent(user, ignored -> new MementoHistory<>()).record(edit);
  }

  public synchronized boolean canUndo(String user) {
    return histories.containsKey(user) && histories.get(user).canUndo();
  }

  public synchronized boolean canRedo(String user) {
    return histories.containsKey(user) && histories.get(user).canRedo();
  }

  public synchronized void undo(String user) {
    if (!canUndo(user)) { return; }
    MementoHistory<SetEdit> history = histories.get(user);
    SetEdit edit = history.previous();
    restore(user, history.undo(capture(user, edit.id, edit.change)));
  }

  public synchronized void redo(String user) {
    if (!canRedo(user)) { return; }
    MementoHistory<SetEdit> history = histories.get(user);
    SetEdit edit = history.next();
    restore(user, history.redo(capture(user, edit.id, edit.change)));
  }

  /** Combines this user's collection changes with edits in every loaded set. */
  public synchronized List<EditTimeline> homeHistories(String user) {
    List<EditTimeline> timelines = new ArrayList<>();
    MementoHistory<SetEdit> collection = histories.get(user);
    if (collection != null) {
      timelines.add(new EditTimeline() {
        public long undoOrder() { return collection.undoOrder(); }
        public long redoOrder() { return collection.redoOrder(); }
        public long lastEdit() { return collection.lastEdit(); }
        public void undo() { InMemoryStudySetDataAccessObject.this.undo(user); }
        public void redo() { InMemoryStudySetDataAccessObject.this.redo(user); }
      });
    }
    for (StudySet set : sets.getOrDefault(user, Map.of()).values()) {
      timelines.add(set.getCardsList());
    }
    return timelines;
  }

  private void restore(String user, SetEdit edit) {
    if (edit.change == Change.NAME) {
      applyName(user, edit.id, edit.name);
    } else if (edit.change == Change.POSITION) {
      applyPosition(user, edit.id, edit.position);
    } else {
      removeEntry(user, edit.id);
      if (edit.position >= 0) {
        indexes.computeIfAbsent(user, ignored -> new LinkedHashMap<>())
            .put(edit.id, new SetSummary(edit.id, edit.name));
        if (edit.loaded != null) { register(user, edit.loaded); }
        if (edit.baseline != null) { baselines.put(key(user, edit.id), edit.baseline); }
        if (edit.pendingSave != null) { pending.put(key(user, edit.id), edit.pendingSave); }
        applyPosition(user, edit.id, edit.position);
      }
    }
  }

  /** Whether any loaded/local sets exist, retained for the login session boundary. */
  public synchronized boolean hasStudySets() {
    return sets.values().stream().anyMatch(owned -> !owned.isEmpty());
  }

  private String key(String user, String id) { return user + "/" + id; }

  @Override public synchronized boolean existsByName(String userId, String name) {
    return summaries(userId).stream().anyMatch(set -> set.name.equalsIgnoreCase(name));
  }
  @Override public synchronized void save(String userId, StudySet set) {
    if (userId == null || userId.isBlank()) { throw new IllegalArgumentException("Login required."); }
    SetEdit before = capture(userId, set.getId(), Change.MEMBERSHIP);
    if (before.position < 0) { record(userId, before); }
    register(userId, set);
  }

  private void register(String userId, StudySet set) {
    sets.computeIfAbsent(userId, ignored -> new LinkedHashMap<>()).put(set.getId(), set);
  }
  @Override public synchronized List<StudySet> getStudySets(String userId) {
    List<StudySet> result = new ArrayList<>();
    for (SetSummary summary : summaries(userId)) {
      StudySet loaded = sets.getOrDefault(userId, Map.of()).get(summary.id);
      result.add(loaded == null ? new StudySet(summary.id, summary.name) : loaded);
    }
    return List.copyOf(result);
  }
  @Override public synchronized StudySet getStudySetById(String setId) {
    for (Map<String, StudySet> owned : sets.values()) {
      if (owned.containsKey(setId)) { return owned.get(setId); }
    }
    return null;
  }
  @Override public synchronized boolean contains(String user, String id) {
    return sets.getOrDefault(user, Map.of()).containsKey(id);
  }
  @Override public synchronized SetSnapshot local(String user, String id) {
    StudySet set = sets.getOrDefault(user, Map.of()).get(id);
    if (set == null) { return null; }
    SetSnapshot base = baselines.get(key(user, id));
    return SetSnapshot.capture(set, base == null ? 0 : base.revision);
  }
  @Override public synchronized boolean isDirty(String user, String id) {
    SetSnapshot current = local(user, id);
    return current != null && (!current.sameContents(baselines.get(key(user, id)))
        || pending.containsKey(key(user, id)));
  }
  @Override public synchronized boolean hasUnsaved(String user) {
    return sets.getOrDefault(user, Map.of()).keySet().stream().anyMatch(id -> isDirty(user, id));
  }
  @Override public synchronized SaveRequest pendingOrCapture(String user, String id) throws CloudException {
    String key = key(user, id);
    if (pending.containsKey(key)) { return pending.get(key); }
    SetSnapshot snapshot = local(user, id);
    if (snapshot == null) { throw new CloudException("Open a study set before saving."); }
    if (!isDirty(user, id)) { return null; }
    SaveRequest request = new SaveRequest(user, snapshot, baselines.get(key));
    pending.put(key, request);
    return request;
  }
  @Override public synchronized void acknowledge(SaveRequest request, long revision) {
    String key = key(request.userId, request.snapshot.id);
    // Ignore a completion from a cleared/replaced working session.
    if (pending.get(key) != request) { return; }
    baselines.put(key, new SetSnapshot(request.snapshot.id, request.snapshot.name,
        revision, request.snapshot.cards));
    pending.remove(key);
  }
  @Override public synchronized void install(String user, SetSnapshot snapshot) throws CloudException {
    if (contains(user, snapshot.id)) { throw new CloudException("A local copy is already open; it was kept."); }
    register(user, snapshot.toEntity());
    baselines.put(key(user, snapshot.id), snapshot);
  }
  @Override public synchronized boolean hasBaseline(String user, String id) {
    return baselines.containsKey(key(user, id));
  }
  @Override public synchronized void replace(String user, SetSnapshot snapshot) throws CloudException {
    if (!hasBaseline(user, snapshot.id)) { throw new CloudException("The local draft was kept. Save it before refreshing."); }
    register(user, snapshot.toEntity());
    baselines.put(key(user, snapshot.id), snapshot);
    pending.remove(key(user, snapshot.id));
  }
  @Override public synchronized void mergeSummaries(String user, List<SetSummary> summaries) {
    Map<String, SetSummary> replacement = new LinkedHashMap<>();
    for (SetSummary summary : summaries) { replacement.put(summary.id, summary); }
    indexes.put(user, replacement);
  }
  @Override public synchronized List<SetSummary> summaries(String user) {
    Map<String, SetSummary> result = new LinkedHashMap<>(indexes.getOrDefault(user, Map.of()));
    for (StudySet set : sets.getOrDefault(user, Map.of()).values()) {
      result.put(set.getId(), new SetSummary(set.getId(), set.getName()));
    }
    return List.copyOf(result.values());
  }
  @Override public synchronized void clear() {
    histories.clear();
    sets.clear(); indexes.clear(); baselines.clear(); pending.clear();
  }
  @Override public synchronized void delete(String userId, String studySetId) {
    SetEdit before = capture(userId, studySetId, Change.MEMBERSHIP);
    if (before.position < 0) { return; }
    record(userId, before);
    removeEntry(userId, studySetId);
  }

  private void removeEntry(String userId, String studySetId) {
    Map<String, StudySet> owned = sets.get(userId);
    if (owned != null) { owned.remove(studySetId); }
    Map<String, SetSummary> index = indexes.get(userId);
    if (index != null) { index.remove(studySetId); }
    baselines.remove(key(userId, studySetId));
    pending.remove(key(userId, studySetId));
  }
  @Override public synchronized void rename(String userId, String studySetId, String newName) {
    SetEdit before = capture(userId, studySetId, Change.NAME);
    if (before.position < 0 || newName.equals(before.name)) { return; }
    record(userId, before);
    applyName(userId, studySetId, newName);
  }

  private void applyName(String userId, String studySetId, String newName) {
    Map<String, StudySet> owned = sets.get(userId);
    StudySet loaded = owned == null ? null : owned.get(studySetId);
    if (loaded != null) {
      // Same key, so the set keeps its position in the map.
      owned.put(studySetId, new StudySet(loaded.getId(), newName, loaded.getCardsList()));
    }
    Map<String, SetSummary> index = indexes.get(userId);
    if (index != null && index.containsKey(studySetId)) {
      index.put(studySetId, new SetSummary(studySetId, newName));
    }
  }
  @Override public synchronized void move(String userId, String studySetId, int newIndex) {
    SetEdit before = capture(userId, studySetId, Change.POSITION);
    if (before.position < 0 || before.position == newIndex) { return; }
    record(userId, before);
    applyPosition(userId, studySetId, newIndex);
  }

  private void applyPosition(String userId, String studySetId, int newIndex) {
    List<SetSummary> order = new ArrayList<>(summaries(userId));
    int from = -1;
    for (int i = 0; i < order.size(); i++) {
      if (order.get(i).id.equals(studySetId)) { from = i; break; }
    }
    if (from < 0) { return; }
    SetSummary moved = order.remove(from);
    order.add(Math.max(0, Math.min(newIndex, order.size())), moved);
    // summaries() lists the index first, so writing the new order there fixes the order
    // for every set, loaded or not.
    Map<String, SetSummary> replacement = new LinkedHashMap<>();
    for (SetSummary summary : order) { replacement.put(summary.id, summary); }
    indexes.put(userId, replacement);
  }
}

