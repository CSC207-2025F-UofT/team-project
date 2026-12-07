package use_case.add_course;

import entity.Student;
import use_case.undo.Command;

/**
 * Adding courses to a student, remembering the student before the change so it can be undone.
 */
public class AddCourseCommand implements Command {

    private final FileCourseDataAccessInterface dataAccess;
    private final Student studentBefore;
    private final Student studentAfter;

    public AddCourseCommand(FileCourseDataAccessInterface dataAccess,
                            Student studentBefore,
                            Student studentAfter) {
        this.dataAccess = dataAccess;
        this.studentBefore = studentBefore;
        this.studentAfter = studentAfter;
    }

    @Override
    public void execute() {
        dataAccess.save(studentAfter);
    }

    @Override
    public void undo() {
        dataAccess.save(studentBefore);
    }
}