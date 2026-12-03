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
    private Quiz savedQuiz;

    public EditQuizInteractor(EditQuizDataAccessInterface quizDataAccess,
                              EditQuizOutputBoundary presenter) {
        this.quizDataAccess = quizDataAccess;
        this.presenter = presenter;
        this.draft = new QuizDraft(quizDataAccess.getQuiz());
        this.savedQuiz = draft.snapshot();
    }

    @Override
    public void loadQuiz() {
        draft.restore(quizDataAccess.getQuiz());
        history.clear();
        savedQuiz = draft.snapshot();
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void updateQuestion(EditQuizInputData inputData) {
        checkShape(inputData);
        String error = findUserError(inputData);
        if (error != null) {
            presenter.prepareFailView(error);
            return;
        }
        history.push(draft.snapshot());
        draft.replaceQuestion(inputData.getQuestionIndex(), toQuestion(inputData));
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void addQuestionAfter(int questionIndex) {
        checkQuestionIndex(questionIndex);
        history.push(draft.snapshot());
        draft.insertQuestion(questionIndex + 1, new Question("New question", List.of(
                new AnswerOption("Option 1", Map.of()),
                new AnswerOption("Option 2", Map.of()))));
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void removeQuestion(int questionIndex) {
        checkQuestionIndex(questionIndex);
        // The Remove question button is disabled when only one question is left
        if (draft.getQuestionCount() == 1) {
            throw new IllegalStateException("The quiz needs at least one question.");
        }
        history.push(draft.snapshot());
        draft.removeQuestion(questionIndex);
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void undo() {
        // The Undo button is disabled when there is nothing to undo
        if (!history.canUndo()) {
            throw new IllegalStateException("There is nothing to undo.");
        }
        draft.restore(history.pop());
        presenter.prepareEditorView(buildOutput());
    }

    @Override
    public void save() {
        quizDataAccess.saveQuiz(draft.snapshot());
        savedQuiz = draft.snapshot();
        presenter.prepareSavedView(buildOutput());
    }

    /**
     * Checks the Edit quiz screen: a real question, 2 to 8 options,
     * one row of weights per option, a weight for every library, and no negative weights.
     *
     * @throws IllegalArgumentException if the input breaks one of these rules
     */
    private void checkShape(EditQuizInputData input) {
        checkQuestionIndex(input.getQuestionIndex());
        List<String> optionTexts = input.getOptionTexts();
        List<List<Integer>> weights = input.getWeights();
        if (optionTexts.size() < Question.MIN_OPTIONS || optionTexts.size() > Question.MAX_OPTIONS) {
            throw new IllegalArgumentException("A question needs"
                    + Question.MIN_OPTIONS + " to " + Question.MAX_OPTIONS + " options.");
        }
        if (weights.size() != optionTexts.size()) {
            throw new IllegalArgumentException("Every option needs a row of weights.");
        }
        int libraryCount = Library.values().length;
        for (int o = 0; o < optionTexts.size(); o++) {
            if (weights.get(o).size() != libraryCount) {
                throw new IllegalArgumentException("Option " + (o + 1) + " needs a weight for every library.");
            }
            for (int weight : weights.get(o)) {
                if (weight < 0) {
                    throw new IllegalArgumentException("Option " + (o + 1) + " has a negative weight.");
                }
            }
        }
    }

    /**
     * @throws IllegalArgumentException if there is no question at this index
     */
    private void checkQuestionIndex(int index) {
        if (index < 0 || index >= draft.getQuestionCount()) {
            throw new IllegalArgumentException("There is no question at index " + index + ".");
        }
    }

    /** Returns a message for a mistake the user can make. */
    private String findUserError(EditQuizInputData input) {
        if (isBlank(input.getQuestionText())) {
            return "The question can't be empty.";
        }
        List<String> optionTexts = input.getOptionTexts();
        for (int o = 0; o < optionTexts.size(); o++) {
            if (isBlank(optionTexts.get(o))) {
                return "Option " + (o + 1) + " can't be empty.";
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

    /**
     * The draft has unsaved changes when it is not the saved Quiz object.
     */
    private boolean hasUnsavedChanges() {
        return draft.snapshot() != savedQuiz;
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
                optionTexts, weights, Question.MIN_OPTIONS, Question.MAX_OPTIONS, history.canUndo(), hasUnsavedChanges());
    }
}