package use_case.task;

import entity.Task;
import java.io.IOException;
import java.util.List;

/** Stores the whole task list as one update; failure leaves the prior list saved. */
public interface TaskStorage {
    List<Task> load() throws IOException;

    void save(List<Task> tasks) throws IOException;
}
