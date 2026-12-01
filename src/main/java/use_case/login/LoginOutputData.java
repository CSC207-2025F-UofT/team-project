package use_case.login;

import entity.StudentTask;
import java.util.Collections;
import java.util.List;

public class LoginOutputData {
    private final int userId;
    private final String username;
    private final List<StudentTask> tasks;

    public LoginOutputData(int userId, String username, List<StudentTask> tasks) {
        this.userId = userId;
        this.username = username;
        this.tasks = tasks == null ? Collections.emptyList() : List.copyOf(tasks);
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public List<StudentTask> getTasks() {
        return tasks;
    }
}