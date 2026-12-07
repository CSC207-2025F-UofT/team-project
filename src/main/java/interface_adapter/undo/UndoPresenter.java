package interface_adapter.undo;

import java.util.ArrayList;
import java.util.List;

import interface_adapter.add_course.AddCourseState;
import interface_adapter.add_course.AddCourseViewModel;
import use_case.undo.UndoOutputBoundary;

/**
 * The Presenter for the Undo use case. It updates the Add Course page.
 */
public class UndoPresenter implements UndoOutputBoundary {

    private final AddCourseViewModel addCourseViewModel;

    public UndoPresenter(AddCourseViewModel addCourseViewModel) {
        this.addCourseViewModel = addCourseViewModel;
    }

    @Override
    public void prepareSuccessView(List<String> courses) {
        AddCourseState state = addCourseViewModel.getState();
        state.setCourses(new ArrayList<>(courses));
        state.setMessage("Undone.");
        state.setError(null);
        addCourseViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        AddCourseState state = addCourseViewModel.getState();
        state.setMessage(null);
        state.setError(errorMessage);
        addCourseViewModel.notifyStateChanged();
    }
}