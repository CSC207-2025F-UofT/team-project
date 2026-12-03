package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

//import interface_adapter.submit_guess.ResultsState;
//import interface_adapter.submit_guess.ResultsViewModel;
import interface_adapter.submit_guess.SubmitGuessViewModelListener;

//public class ResultsView extends JPanel implements SubmitGuessViewModelListener {
//  private static final Color WIN_COLOR = new Color(0x7ED87E);
//  private static final Color LOSS_COLOR = new Color(0xF08A8A);
//
//  private final ResultsViewModel viewModel;
//  private Runnable playAgainAction;
//  private Runnable viewStatsAction;
//
//  private final JPanel card = new JPanel();
//  private final JLabel cityLabel = new JLabel();
//  private final JLabel messageLabel = new JLabel();
//  private final JPanel guessList = new JPanel();
//  private final JButton playAgainButton = new JButton("play again");
//  private final JButton viewStatsButton = new JButton("view stats");
//
//  public ResultsView(ResultsViewModel viewModel) {
//    this.viewModel = Objects.requireNonNull(viewModel);
//    this.viewModel.addListener(this);
//    this.setName(ResultsViewModel.VIEW_NAME);
//
//    setLayout(new GridBagLayout()); // centers the card, like the wireframe overlay
//
//    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
//    card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
//
//    cityLabel.setFont(cityLabel.getFont().deriveFont(Font.BOLD, 22f));
//    guessList.setLayout(new BoxLayout(guessList, BoxLayout.Y_AXIS));
//    guessList.setOpaque(false);
//
//    for (Component c : new Component[] {cityLabel, messageLabel, guessList, playAgainButton, viewStatsButton}) {
//      ((javax.swing.JComponent) c).setAlignmentX(Component.CENTER_ALIGNMENT);
//    }
//
//    card.add(cityLabel);
//    card.add(Box.createVerticalStrut(8));
//    card.add(messageLabel);
//    card.add(Box.createVerticalStrut(12));
//    card.add(guessList);
//    card.add(Box.createVerticalStrut(12));
//    card.add(playAgainButton);
//    card.add(Box.createVerticalStrut(6));
//    card.add(viewStatsButton);
//    add(card);
//
//    playAgainButton.addActionListener(e -> {
//      if (playAgainAction != null) {
//        playAgainAction.run();
//      }
//    });
//    viewStatsButton.addActionListener(e -> {
//      if (viewStatsAction != null) {
//        viewStatsAction.run();
//      }
//    });
//
//    render();
//  }
//
//  public void setPlayAgainAction(Runnable action) { this.playAgainAction = action; }
//
//  public void setViewStatsAction(Runnable action) { this.viewStatsAction = action; }
//
//  @Override
//  public void stateChanged() {
//    if (SwingUtilities.isEventDispatchThread()) {
//      render();
//    } else {
//      SwingUtilities.invokeLater(this::render);
//    }
//  }
//
//  private void render() {
//    ResultsState state = viewModel.getState();
//    String name = state.getUsername();
//
//    cityLabel.setText(state.getCorrectCity().toUpperCase());
//    card.setBackground(state.isWin() ? WIN_COLOR : LOSS_COLOR);
//
//    guessList.removeAll();
//    if (state.isWin()) {
//      messageLabel.setText(name == null || name.isBlank() ? "Good job!" : "Good job, " + name + "!");
//    } else {
//      messageLabel.setText("Better luck next time");
//      for (String guess : state.getGuesses()) { // wireframe shows the guess list on a loss only
//        guessList.add(new JLabel(guess));
//      }
//    }
//
//    card.revalidate();
//    card.repaint();
//  }
//}