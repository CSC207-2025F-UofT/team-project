package use_case.edit_quiz;

import entity.AnswerOption;
import entity.Library;
import entity.Question;
import entity.Quiz;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Runs the Edit quiz use case.
 * Changes go to a draft. Before each change, the old state is pushed onto the history,
 * so undo() can bring it back. save() hands the draft to data access.
 */
public class EditQuizInteractor implements EditQuizInputBoundary {
    private final EditQuizDataAccessInterface quizDataAccess;
    private final EditQuizOutputBoundary presenter;
    private final QuizDraft draft;
    private final EditHistory history = new EditHistory();

    public EditQuizInteractor(EditQuizDataAccessInterface quizDataAccess,
                              EditQuizOutputBoundary presenter) {
        this.quizDataAccess = quizDataAccess;
        this.presenter = presenter;
        this.draft = new QuizDraft(quizDataAccess.getQuiz());
    }

    @Override
    public void loadQuiz() {
        draft.restore(quizDataAccess.getQuiz());
        history.clear();
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void updateQuestion(EditQuizInputData inputData) {
        String error = findError(inputData);
        if (error != null) {
            presenter.prepareFailView(error);
            return;
        }
        history.push(draft.snapshot());
        draft.replaceQuestion(inputData.getQuestionIndex(), toQuestion(inputData));
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void addQuestion() {
        history.push(draft.snapshot());
        draft.addQuestion(new Question("New question", List.of(
                new AnswerOption("Option 1", Map.of()),
                new AnswerOption("Option 2", Map.of()))));
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void removeQuestion(int questionIndex) {
        if (questionIndex < 0 || questionIndex >= draft.getQuestionCount()) {
            presenter.prepareFailView("There is no question " + (questionIndex + 1) + ".");
            return;
        }
        if (draft.getQuestionCount() == 1) {
            presenter.prepareFailView("The quiz needs at least one question.");
            return;
        }
        history.push(draft.snapshot());
        draft.removeQuestion(questionIndex);
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void undo() {
        if (!history.canUndo()) {
            presenter.prepareFailView("There is nothing to undo.");
            return;
        }
        draft.restore(history.pop());
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void save() {
        quizDataAccess.saveQuiz(draft.snapshot());
        presenter.prepareSavedView(buildOutput());
    }

    /** Returns a message describing what is wrong with the input. */
    private String findError(EditQuizInputData input) {
        int index = input.getQuestionIndex();
        if (index < 0 || index >= draft.getQuestionCount()) {
            return "There is no question " + (index + 1) + ".";
        }
        if (isBlank(input.getQuestionText())) {
            return "The question can't be empty.";
        }
        List<String> optionTexts = input.getOptionTexts();
        List<List<Integer>> weights = input.getWeights();
        if (optionTexts.size() < 2) {
            return "A question needs at least 2 options.";
        }
        if (weights.size() != optionTexts.size()) {
            return "Every option needs a row of weights.";
        }
        int libraryCount = Library.values().length;
        for (int o = 0; o < optionTexts.size(); o++) {
            if (isBlank(optionTexts.get(o))) {
                return "Option " + (o + 1) + " can't be empty.";
            }
            if (weights.get(o).size() != libraryCount) {
                return "Option " + (o + 1) + " needs a weight for every library.";
            }
            for (int weight : weights.get(o)) {
                if (weight < 0) {
                    return "Weights can't be negative (option " + (o + 1) + ").";
                }
            }
        }
        return null;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    /** Builds a Question from input that has already been checked. */
    private static Question toQuestion(EditQuizInputData input) {
        Library[] libraries = Library.values();
        List<AnswerOption> options = new ArrayList<>();
        for (int o = 0; o < input.getOptionTexts().size(); o++) {
            Map<Library, Integer> optionWeights = new EnumMap<>(Library.class);
            for (int l = 0; l < libraries.length; l++) {
                optionWeights.put(libraries[l], input.getWeights().get(o).get(l));
            }
            options.add(new AnswerOption(input.getOptionTexts().get(o).trim(), optionWeights));
        }
        return new Question(input.getQuestionText().trim(), options);
    }

    /** Turns the draft into plain text and numbers. */
    private EditQuizOutputData buildOutput() {
        Quiz quiz = draft.snapshot();

        List<String> libraryNames = new ArrayList<>();
        for (Library library : Library.values()) {
            libraryNames.add(library.getDisplayName());
        }

        List<String> questionTexts = new ArrayList<>();
        List<List<String>> optionTexts = new ArrayList<>();
        List<List<List<Integer>>> weights = new ArrayList<>();
        for (Question question : quiz.getQuestions()) {
            questionTexts.add(question.getText());
            List<String> texts = new ArrayList<>();
            List<List<Integer>> questionWeights = new ArrayList<>();
            for (AnswerOption option : question.getOptions()) {
                texts.add(option.getText());
                List<Integer> row = new ArrayList<>();
                for (Library library : Library.values()) {
                    row.add(option.getWeight(library));
                }
                questionWeights.add(List.copyOf(row));
            }
            optionTexts.add(List.copyOf(texts));
            weights.add(List.copyOf(questionWeights));
        }

        return new EditQuizOutputData(quiz.getTitle(), libraryNames, questionTexts,
                optionTexts, weights, history.canUndo());
    }
}
