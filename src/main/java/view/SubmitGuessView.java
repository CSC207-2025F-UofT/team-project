package view;

import entity.Round;
import interface_adapter.submit_guess.SubmitGuessController;
import interface_adapter.submit_guess.SubmitGuessState;
import interface_adapter.submit_guess.SubmitGuessViewModel;
import interface_adapter.submit_guess.SubmitGuessViewModelListener;

import javax.swing.*;
import java.awt.*;

public class SubmitGuessView extends JPanel implements SubmitGuessViewModelListener {
  private final SubmitGuessViewModel viewModel;
  private SubmitGuessController controller;

  private final JLabel zoomLabel = new JLabel();
  private final JLabel remainingLabel = new JLabel();
  private final JLabel failureLabel = new JLabel();
  private final DefaultListModel<String> guessedModel = new DefaultListModel<>();
  private final JTextField guessField = new JTextField(20);
  private final JButton guessButton = new JButton(SubmitGuessViewModel.GUESS_BUTTON_LABEL);

  public SubmitGuessView(SubmitGuessViewModel viewModel) {
    this.viewModel = viewModel;
    this.viewModel.addListener(this);
    this.setName(SubmitGuessViewModel.VIEW_NAME);

    setLayout(new BorderLayout(8, 8));

    JLabel title = new JLabel(SubmitGuessViewModel.TITLE_LABEL, SwingConstants.CENTER);

    JPanel info = new JPanel(new GridLayout(0, 1));
    info.add(zoomLabel);
    info.add(remainingLabel);
    failureLabel.setForeground(Color.RED);
    info.add(failureLabel);

    JPanel input = new JPanel(new FlowLayout());
    input.add(guessField);
    input.add(guessButton);

    JPanel top = new JPanel(new BorderLayout());
    top.add(title, BorderLayout.NORTH);
    top.add(info, BorderLayout.CENTER);

    add(top, BorderLayout.NORTH);
    add(new JScrollPane(new JList<>(guessedModel)), BorderLayout.CENTER);
    add(input, BorderLayout.SOUTH);

    guessButton.addActionListener(e -> submit());
    guessField.addActionListener(e -> submit());

    render();
  }

  public void setController(SubmitGuessController controller) {
    this.controller = controller;
  }

  private void submit() {
    String guess = guessField.getText().trim();
    Round round = viewModel.getState().getRound();
    if (controller == null || round == null || guess.isEmpty()) {
      return;
    }
    controller.execute(guess, round);
    guessField.setText("");
    guessField.requestFocusInWindow();
  }

  @Override
  public void stateChanged() {
    if (SwingUtilities.isEventDispatchThread()) {
      render();
    } else {
      SwingUtilities.invokeLater(this::render);
    }
  }

  private void render() {
    SubmitGuessState state = viewModel.getState();

    zoomLabel.setText("Zoom step: " + state.getZoomStep());
    remainingLabel.setText("Guesses remaining: " + state.getGuessesRemaining());

    String failure = state.getFailure();
    failureLabel.setText(failure == null ? " " : failure);

    guessedModel.clear();
    for (String guess : state.getPreviouslyGuessed()) {
      guessedModel.addElement(guess);
    }
  }
}