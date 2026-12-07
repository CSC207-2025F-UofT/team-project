package use_case.undo;

import entity.Student;

/**
 * Lets the Undo use case read the current student after undoing.
 */
public interface UndoDataAccessInterface {

    /**
     * Returns the username of the student who is logged in.
     * @return the current username
     */
    String getCurrentUsername();

    /**
     * Returns the student with the given username.
     * @param username the username to look up
     * @return the student
     */
    Student get(String username);
}