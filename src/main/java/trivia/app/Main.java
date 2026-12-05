package trivia.app;

import trivia.data_access.InMemoryQuizDataAccessObject;
import trivia.data_access.JsonFileQuizResultDataAccessObject;
import trivia.entity.Quiz;
import trivia.interface_adapter.take_quiz.QuizController;
import trivia.interface_adapter.take_quiz.QuizPresenter;
import trivia.interface_adapter.take_quiz.QuizViewModel;
import trivia.interface_adapter.view_results.ResultsController;
import trivia.interface_adapter.view_results.ResultsPresenter;
import trivia.interface_adapter.view_results.ResultsViewModel;
import trivia.use_case.take_quiz.QuizInteractor;
import trivia.use_case.view_results.ResultsInteractor;
import trivia.view.QuizView;

import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import trivia.interface_adapter.create_quiz.CreateQuizController;
import trivia.interface_adapter.create_quiz.CreateQuizPresenter;
import trivia.use_case.create_quiz.CreateQuizInteractor;
import trivia.data_access.QuizFileStore;
import trivia.view.ResultsView;

import javax.swing.JOptionPane;
import trivia.data_access.OpenTriviaDbClient;
import trivia.interface_adapter.generate_quiz.GenerateQuizController;
import trivia.interface_adapter.generate_quiz.GenerateQuizPresenter;
import trivia.interface_adapter.generate_quiz.GenerateQuizViewModel;
import trivia.use_case.generate_quiz.GenerateQuizInteractor;
import trivia.view.GenerateQuizDialog;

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
            GenerateQuizViewModel generateViewModel = new GenerateQuizViewModel();
            GenerateQuizPresenter generatePresenter = new GenerateQuizPresenter(generateViewModel,
                    quizId -> quizRepository.findById(quizId).ifPresent(view::selectSavedQuiz));
            GenerateQuizInteractor generateInteractor = new GenerateQuizInteractor(
                    new OpenTriviaDbClient(),
                    quiz -> {
                        store.save(quiz);
                        quizRepository.save(quiz);
                    },
                    generatePresenter);
            GenerateQuizController generateController =
                    new GenerateQuizController(generateInteractor);
            menu.add("Generate from Open Trivia DB").addActionListener(event ->
                    new GenerateQuizDialog(view, generateController, generateViewModel)
                            .setVisible(true));
            view.setJMenuBar(menuBar);


            javax.swing.JMenu resultsMenu = new javax.swing.JMenu("Quiz Results");
            menuBar.add(resultsMenu);

            //Creates the Controller, Interactor, ViewModel, Presenter
            ResultsViewModel resultsViewModel = new ResultsViewModel();
            ResultsPresenter resultsPresenter = new ResultsPresenter(resultsViewModel);
            ResultsInteractor resultsInteractor = new ResultsInteractor(resultsPresenter, resultRepository,quizRepository);
            ResultsController resultsController = new ResultsController(resultsInteractor);

            List<String> quiz_names = new ArrayList<>();
            List<String> quiz_ids = new ArrayList<>();

            for (Quiz quiz: quizRepository.getAvailableQuizzes()) {
                quiz_names.add(quiz.getTitle());
                quiz_ids.add(quiz.getId());
            }


            resultsMenu.add("View Results").addActionListener(e ->
                    new ResultsView(resultsController, resultsViewModel).display(quiz_names, quiz_ids));


            view.setVisible(true);
        });
    }
}
