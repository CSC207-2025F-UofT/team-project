package trivia.app;

import trivia.data_access.InMemoryQuizDataAccessObject;
import trivia.data_access.JsonFileQuizResultDataAccessObject;
import trivia.interface_adapter.take_quiz.QuizController;
import trivia.interface_adapter.take_quiz.QuizPresenter;
import trivia.interface_adapter.take_quiz.QuizViewModel;
import trivia.use_case.take_quiz.QuizInteractor;
import trivia.view.QuizView;

import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.io.IOException;
import trivia.interface_adapter.create_quiz.CreateQuizController;
import trivia.interface_adapter.create_quiz.CreateQuizPresenter;
import trivia.use_case.create_quiz.CreateQuizInteractor;
import trivia.data_access.QuizFileStore;
import javax.swing.JOptionPane;

/** Wires the Clean Architecture layers together. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InMemoryQuizDataAccessObject quizRepository =
                    InMemoryQuizDataAccessObject.withSampleQuizzes();
            QuizFileStore store = new QuizFileStore(Path.of("data", "quizzes"));
            try {
                store.load().forEach(quizRepository::save);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Could not load saved quizzes: " + ex.getMessage());
                return;
            }
            JsonFileQuizResultDataAccessObject resultRepository =
                    new JsonFileQuizResultDataAccessObject(Path.of("data", "results.jsonl"));
            QuizViewModel viewModel = new QuizViewModel();
            QuizPresenter presenter = new QuizPresenter(viewModel);
            QuizInteractor interactor = new QuizInteractor(quizRepository, resultRepository, presenter);
            QuizController controller = new QuizController(interactor);
            QuizView view = new QuizView(controller, viewModel, quizRepository.getAvailableQuizzes());
            javax.swing.JMenuBar menuBar = new javax.swing.JMenuBar();
            javax.swing.JMenu menu = new javax.swing.JMenu("Quiz creator");
            menuBar.add(menu);
            CreateQuizPresenter creatorPresenter = new CreateQuizPresenter(
                    view::selectSavedQuiz, message -> JOptionPane.showMessageDialog(view, message));
            CreateQuizInteractor creatorInteractor = new CreateQuizInteractor(quiz -> {
                store.save(quiz);
                quizRepository.save(quiz);
            }, creatorPresenter);
            CreateQuizController creator = new CreateQuizController(creatorInteractor);
            menu.add("Create quiz").addActionListener(event ->
                    trivia.view.QuizEditor.open(view, null, creator));
            menu.add("Edit selected quiz").addActionListener(event ->
                    quizRepository.findById(view.selectedQuizId()).ifPresent(quiz ->
                            trivia.view.QuizEditor.open(view, quiz, creator)));
            view.setJMenuBar(menuBar);
            view.setVisible(true);
        });
    }
}
