package main.java.trivia.app;

import trivia.data_access.InMemoryQuizDataAccessObject;
import trivia.data_access.JsonFileQuizResultDataAccessObject;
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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.nio.file.Path;
import java.io.IOException;
import trivia.interface_adapter.create_quiz.CreateQuizController;
import trivia.interface_adapter.create_quiz.CreateQuizPresenter;
import trivia.use_case.create_quiz.CreateQuizInteractor;
import trivia.data_access.QuizFileStore;
import trivia.view.ResultsView;

import javax.swing.JOptionPane;
import javax.swing.event.MenuListener;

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


            javax.swing.JMenu resultsMenu = new javax.swing.JMenu("Quiz Results");
            menuBar.add(resultsMenu);

            //Creates the Controller, Interactor, ViewModel, Presenter
            ResultsViewModel resultsViewModel = new ResultsViewModel();
            ResultsPresenter resultsPresenter = new ResultsPresenter(resultsViewModel);
            ResultsInteractor resultsInteractor = new ResultsInteractor(resultsPresenter, resultRepository,quizRepository);
            ResultsController resultsController = new ResultsController(resultsInteractor);

            ResultsView resultsView = new ResultsView(resultsController, resultsViewModel);

            resultsMenu.add("View Results").addActionListener(e ->
                    new ResultsView(resultsController, resultsViewModel));

            resultsMenu.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    //
                    System.out.println("hi");
                    new ResultsView(resultsController, resultsViewModel);
                }
            });





            view.setVisible(true);
        });
    }
}
