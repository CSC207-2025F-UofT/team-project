package trivia.interface_adapter.generate_quiz;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import trivia.use_case.generate_quiz.GenerateQuizOutputBoundary;
import trivia.use_case.generate_quiz.GenerateQuizOutputData;
import trivia.use_case.generate_quiz.TriviaCategory;

/** Converts use-case output into view-model state. */
public final class GenerateQuizPresenter implements GenerateQuizOutputBoundary {
    private final GenerateQuizViewModel viewModel;
    private final Consumer<String> onSaved;

    public GenerateQuizPresenter(GenerateQuizViewModel viewModel, Consumer<String> onSaved) {
        this.viewModel = viewModel;
        this.onSaved = onSaved;
    }

    @Override
    public void presentCategories(List<TriviaCategory> categories) {
        List<Integer> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (TriviaCategory category : categories) {
            ids.add(category.getId());
            names.add(category.getName());
        }
        viewModel.setCategories(ids, names);
    }

    @Override
    public void presentPreview(GenerateQuizOutputData preview) {
        StringBuilder text = new StringBuilder(preview.getTitle()).append("\n\n");
        for (int i = 0; i < preview.getQuestionTexts().size(); i++) {
            text.append(i + 1).append(". ")
                    .append(preview.getQuestionTexts().get(i)).append('\n');
            for (String choice : preview.getAnswerChoices().get(i)) {
                text.append("   ○ ").append(choice).append('\n');
            }
            text.append('\n');
        }
        viewModel.fire(GenerateQuizViewModel.PREVIEW, text.toString());
    }

    @Override
    public void presentSaved(String quizId, String title) {
        onSaved.accept(quizId);
        viewModel.fire(GenerateQuizViewModel.SAVED, "Quiz \"" + title + "\" saved.");
    }

    @Override
    public void presentError(String message) {
        viewModel.fire(GenerateQuizViewModel.ERROR, message);
    }
}
