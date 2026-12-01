package use_case1_interactor;

import entity.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.TaskDataAccessInterface;
import use_case.use_case1_manage_tasks.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ManageTasksInteractorTest {
  private FakeTaskStorage storage;
  private FakePresenter presenter;
  private ManageTasksInteractor interactor;

  private static class FakeTaskStorage implements TaskDataAccessInterface {
    private final Map<String, Task> tasks = new LinkedHashMap<>();

    @Override
    public void saveTask(Task task) {
      tasks.put(task.getId(), task);
    }

    @Override
    public Task getTask(String id) {
      return tasks.get(id);
    }

    @Override
    public boolean deleteTask(String id) {
      return tasks.remove(id) != null;
    }

    @Override
    public List<Task> getAllTasks() {
      return new ArrayList<>(tasks.values());
    }
  }

  private static class FakePresenter implements ManageTasksOutputBoundary {
    ManageTasksOutputData lastOutput;   // set by the most recent success
    String lastError;                   // set by the most recent failure
    int successCalls;
    int failCalls;

    @Override
    public void prepareSuccessView(ManageTasksOutputData output) {
      lastOutput = output;
      successCalls++;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      lastError = errorMessage;
      failCalls++;
    }

    void reset() {
      lastOutput = null;
      lastError = null;
      successCalls = 0;
      failCalls = 0;
    }
  }

  // setup and helpers
  @BeforeEach
  void setUp() {
    storage = new FakeTaskStorage();
    presenter = new FakePresenter();
    interactor = new ManageTasksInteractor(presenter, storage);
  }

  public static ManageTasksInputData newTask (String title, String description, int minutes, String completed) {
    return new ManageTasksInputData(null, title, description, minutes, completed);
  }

  private String addValidTask(String title, int minutes) {
    interactor.addTask(newTask(title, "", minutes, "NO"));
    List<TaskData> tasks = presenter.lastOutput.getTasks();
    return tasks.get(tasks.size() - 1).getId();
  }

  // addTask
  @Test
  void addTask_validTask_isSavedAndListIsShown() {
    interactor.addTask(newTask("Assignment", "intro", 100, "NO"));

    assertEquals(1, presenter.successCalls);
    assertEquals(0, presenter.failCalls);
    assertEquals(1, storage.getAllTasks().size());

    TaskData shown = presenter.lastOutput.getTasks().get(0);
    assertEquals("Assignment", shown.getTitle());
    assertEquals("intro", shown.getDescription());
    assertEquals(100, shown.getEstimatedMinutes());
    assertEquals("NO", shown.getCompleted());
    assertNotNull(shown.getId());
  }

  @Test
  void addTask_twoTasks_getDifferentIds() {
    String first = addValidTask("Essay", 90);
    String second = addValidTask("Lab report", 60);

    assertFalse(first.equals(second), "each new task needs its own id");
    assertEquals(2, storage.getAllTasks().size());
  }

  @Test
  void addTask_totalMinutes_isTheSumOfAllTasks() {
    addValidTask("Essay", 90);
    addValidTask("Lab report", 45);

    assertEquals(135, presenter.lastOutput.getTotalMinutes());
  }

  @Test
  void addTask_statusInAnyCase_isStoredInCapitals() {
    interactor.addTask(newTask("Essay", "", 90, " yes "));

    assertEquals("YES", storage.getAllTasks().get(0).getCompleted());
  }

  @Test
  void addTask_nullDescription_isStoredAsEmptyText() {
    interactor.addTask(newTask("Essay", null, 90, "NO"));

    assertEquals("", storage.getAllTasks().get(0).getDescription());
  }

  @Test
  void addTask_zeroMinutes_fails() {
    interactor.addTask(newTask("Essay", "", 0, "NO"));

    assertEquals(1, presenter.failCalls);
    assertEquals(0, presenter.successCalls);
    assertEquals("Estimated time must be greater than 0 minutes", presenter.lastError);
    assertTrue(storage.getAllTasks().isEmpty());
  }

  @Test
  void addTask_negativeMinutes_fails() {
    interactor.addTask(newTask("Essay", "", -30, "NO"));

    assertEquals(1, presenter.failCalls);
    assertTrue(storage.getAllTasks().isEmpty());
  }

  @Test
  void addTask_nullTitle_fails() {
    interactor.addTask(newTask(null, "", 30, "NO"));

    assertEquals(1, presenter.failCalls);
    assertTrue(storage.getAllTasks().isEmpty());
  }

  @Test
  void addTask_blankTitle_fails() {
    interactor.addTask(newTask("   ", "", 30, "NO"));

    assertEquals(1, presenter.failCalls, "a title of only spaces should be rejected");
    assertTrue(storage.getAllTasks().isEmpty());
  }

  @Test
  void addTask_invalidStatus_fails() {
    interactor.addTask(newTask("Essay", "", 30, "maybe"));

    assertEquals(1, presenter.failCalls);
    assertTrue(storage.getAllTasks().isEmpty());
  }

  @Test
  void addTask_nullStatus_fails() {
    // A null status must become a normal error message, not a NullPointerException.
    interactor.addTask(newTask("Essay", "", 30, null));

    assertEquals(1, presenter.failCalls);
    assertTrue(storage.getAllTasks().isEmpty());
  }

  // editTask
  @Test
  void editTask_existingTask_isReplacedNotDuplicated() {
    String id = addValidTask("Essay", 90);
    presenter.reset();

    interactor.editTask(new ManageTasksInputData(id, "Essay draft", "intro", 120, "NO"));

    assertEquals(1, presenter.successCalls);
    assertEquals(1, storage.getAllTasks().size(), "editing must not add a second task");
    Task saved = storage.getTask(id);
    assertEquals("Essay draft", saved.getTitle());
    assertEquals(120, saved.getEstimatedMinutes());
  }

  @Test
  void editTask_updatesTheTotal() {
    String id = addValidTask("Essay", 90);
    addValidTask("Lab report", 30);

    interactor.editTask(new ManageTasksInputData(id, "Essay", "", 60, "NO"));

    assertEquals(90, presenter.lastOutput.getTotalMinutes());   // 60 + 30
  }

  @Test
  void editTask_invalidValues_failsAndKeepsTheOldTask() {
    String id = addValidTask("Essay", 90);
    presenter.reset();

    interactor.editTask(new ManageTasksInputData(id, "Essay", "", 0, "NO"));

    assertEquals(1, presenter.failCalls);
    assertEquals(90, storage.getTask(id).getEstimatedMinutes(), "the old version must be kept");
  }

  @Test
  void editTask_nullId_failsAndAddsNothing() {
    interactor.editTask(new ManageTasksInputData(null, "Essay", "", 30, "NO"));

    assertEquals(1, presenter.failCalls);
    assertTrue(storage.getAllTasks().isEmpty());
  }

  @Test
  void editTask_unknownId_failsAndAddsNothing() {
    // Editing a task that doesn't exist (e.g. deleted in the meantime) must not create a new one.
    interactor.editTask(new ManageTasksInputData("123", "Essay", "", 30, "NO"));

    assertEquals(1, presenter.failCalls, "editing a missing task should fail");
    assertTrue(storage.getAllTasks().isEmpty(), "editing a missing task must not create it");
  }

  // deleteTask
  @Test
  void deleteTask_existingTask_isRemovedAndListIsShown() {
    String keep = addValidTask("Essay", 90);
    String remove = addValidTask("Lab report", 30);
    presenter.reset();

    interactor.deleteTask(remove);

    assertEquals(1, presenter.successCalls);
    assertNull(storage.getTask(remove));
    assertNotNull(storage.getTask(keep));
    assertEquals(1, presenter.lastOutput.getTasks().size());
    assertEquals(90, presenter.lastOutput.getTotalMinutes());
  }

  @Test
  void deleteTask_unknownId_fails() {
    addValidTask("Essay", 90);
    presenter.reset();

    interactor.deleteTask("no-such-id");

    assertEquals(1, presenter.failCalls);
    assertEquals(0, presenter.successCalls);
    assertEquals(1, storage.getAllTasks().size());
  }

  @Test
  void deleteTask_nullId_fails() {
    interactor.deleteTask(null);

    assertEquals(1, presenter.failCalls);
  }


}
