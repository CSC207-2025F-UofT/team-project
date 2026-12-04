package interface_adapter.create_quiz;

import entity.Question;
import use_case.create_quiz.CreateQuizOutputBoundary;
import view.CreateQuizView;

import java.util.List;

public class CreateQuizPresenter implements CreateQuizOutputBoundary {
    private final CreateQuizView view;

    public CreateQuizPresenter(CreateQuizView view) {
        this.view = view;
    }

    @Override
    public void prepareSuccessView(List<Question> questions) {
        view.showPreview(questions);
    }

    @Override
    public void prepareFailView(String error) {
        view.showError(error);
    }
}