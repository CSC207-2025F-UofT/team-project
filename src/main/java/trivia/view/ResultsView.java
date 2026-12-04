package trivia.view;

import trivia.interface_adapter.view_results.ResultsController;
import trivia.interface_adapter.view_results.ResultsViewModel;
import trivia.interface_adapter.view_results.ResultsViewModelListener;
import trivia.use_case.view_results.ResultsInteractor;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;


public class ResultsView extends JPanel implements ResultsViewModelListener {

    private ResultsController controller;
    private ResultsViewModel resultsViewModel;

    private final DefaultListModel<String> quizListModel = new DefaultListModel<>();
    private final JList<String> quizList = new JList<>(quizListModel);

    private final JButton viewResultsButton;
    private final JButton refreshButton;
    private final JButton cancelButton;

    public ResultsView(ResultsController controller, ResultsViewModel resultsViewModel) {
        this.resultsViewModel = resultsViewModel;
        this.controller = controller;
        this.resultsViewModel.addListener(this);

        JPanel panel = new JPanel();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        quizList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(quizList), BorderLayout.CENTER);

        this.viewResultsButton = new JButton("View Results");
        this.refreshButton = new JButton("Refresh");
        this.cancelButton = new JButton("Cancel");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.add(viewResultsButton);
        buttons.add(refreshButton);
        buttons.add(cancelButton);
        add(buttons, BorderLayout.SOUTH);



    }

    @Override
    public void stateChanged() {
        String errorMessage =  resultsViewModel.getState().getErrorMessage();
        if (errorMessage.isEmpty()){

        }else {

        }

    }
}