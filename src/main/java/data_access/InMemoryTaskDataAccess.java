package data_access;

import entity.StudentTask;
import use_case.delete_task.DeleteTaskUserDataAccessInterface;
import use_case.edit_task.EditTaskUserDataAccessInterface;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import use_case.create_task.CreateTaskUserDataAccessInterface;
import use_case.monitoring.MonitoringDataAccessInterface;

public class InMemoryTaskDataAccess implements EditTaskUserDataAccessInterface, CreateTaskUserDataAccessInterface, MonitoringDataAccessInterface, DeleteTaskUserDataAccessInterface {
    private final Map<Integer, Map<Integer, StudentTask>> tasksByUser = new HashMap<>();
    private final Set<Integer> registeredUsers = new HashSet<>();
    private final Map<Integer, String> countryCodesByUser = new HashMap<>();

    public InMemoryTaskDataAccess(List<StudentTask> initialTasks) {
        if (initialTasks != null) {
            for (StudentTask task : initialTasks) {
                if (task == null) {
                    continue;
                }
                int userId = task.getUniqueUserId();
                int taskId = task.getUniqueTaskId();

                registeredUsers.add(userId);
                tasksByUser
                        .computeIfAbsent(userId, k -> new HashMap<>())
                        .put(taskId, task);
            }
        }
    }

    public void registerUser(int userId) {
        registeredUsers.add(userId);
        tasksByUser.computeIfAbsent(userId, k -> new HashMap<>());
    }

    /** Registers an in-memory user with a country code for monitoring. */
    public void registerUser(int userId, String countryCode) {
        registerUser(userId);
        countryCodesByUser.put(userId, countryCode);
    }

    @Override
    public List<StudentTask> getTasksByUserId(int userId) {
        return List.copyOf(tasksByUser.getOrDefault(userId, Map.of()).values());
    }

    @Override
    public String getCountryCodeByUserId(int userId) {
        return countryCodesByUser.get(userId);
    }

    @Override
    public boolean existsByUserId(int userId) {
        return registeredUsers.contains(userId) || tasksByUser.containsKey(userId);
    }

    @Override
    public void saveTask(int userId, StudentTask task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }
        registeredUsers.add(userId);
        tasksByUser
                .computeIfAbsent(userId, k -> new HashMap<>())
                .put(task.getUniqueTaskId(), task);
    }

    @Override
    public Optional<StudentTask> findById(int userId, int taskId) {
        Map<Integer, StudentTask> userTasks = tasksByUser.get(userId);

        if (userTasks == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(userTasks.get(taskId));
    }

    @Override
    public boolean update(StudentTask updatedTask) {
        if (updatedTask == null) {
            return false;
        }

        int userId = updatedTask.getUniqueUserId();
        int taskId = updatedTask.getUniqueTaskId();

        Map<Integer, StudentTask> userTasks = tasksByUser.get(userId);

        if (userTasks == null || !userTasks.containsKey(taskId)) {
            return false;
        }

        userTasks.put(taskId, updatedTask);
        return true;
    }

    /** Removes only the task belonging to the specified user. No IDs are recycled. */
    @Override
    public boolean delete(int userId, int taskId) {
        Map<Integer, StudentTask> userTasks = tasksByUser.get(userId);
        return userTasks != null && userTasks.remove(taskId) != null;
    }
}