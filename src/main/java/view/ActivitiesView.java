package view;

import interface_adapter.suggest_idea.SuggestIdeaController;
import interface_adapter.vote.ActivitiesState;
import interface_adapter.vote.ActivitiesViewModel;
import interface_adapter.vote.ActivitiesViewModelListener;
import interface_adapter.vote.VoteController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

/**
 * The View for voting on a day's activity ideas: pick a day, see its ideas ranked by votes, and
 * click Vote or Unvote on an idea. Each member has a few votes per day.
 */
public class ActivitiesView extends JPanel implements ActivitiesViewModelListener {

  private static final float TITLE_SIZE = 22f;
  private static final float HEADING_SIZE = 16f;
  private static final int BADGE_SIZE = 28;
  private static final int CARD_ARC = 18;
  private static final int DAY_PICKER_WIDTH = 140;
  private static final int TRIP_PICKER_WIDTH = 240;
  private static final int GAP = 8;
  private static final int ROW_HEIGHT = 56;
  private static final int LIST_WIDTH = 760;
  private static final int MIN_ROW_WIDTH = 400;
  private static final int VISIBLE_ROWS = 4;

  private final ActivitiesViewModel activitiesViewModel;
  private VoteController voteController;
  private SuggestIdeaController suggestIdeaController;
  private Runnable backAction = () -> {};

  private final JLabel title = new JLabel("Activities");
  private final JComboBox<ActivitiesState.TripChoice> tripPicker = new JComboBox<>();
  private final JComboBox<LocalDate> dayPicker = new JComboBox<>();
  private final JLabel votesLeft = new JLabel();
  private final JLabel status = new JLabel(" ");
  private final JPanel ideaList = new JPanel();
  private final JButton back = new JButton("Back");
  private final JTextField newTitle = new JTextField(14);
  private final JTextField newCost = new JTextField(6);
  private final JLabel costLabel = new JLabel("Cost");
  private final JButton addIdea = new JButton("Add idea");

  /** True while the view fills the day picker, so that doing so does not count as a user pick. */
  private boolean updating;

  /**
   * Creates the activities screen and listens to its view model.
   *
   * @param activitiesViewModel the view model that holds what the screen shows
   */
  public ActivitiesView(ActivitiesViewModel activitiesViewModel) {
    this.activitiesViewModel = activitiesViewModel;
    this.activitiesViewModel.addListener(this);

    setLayout(new BorderLayout(0, GAP));
    setBorder(BorderFactory.createEmptyBorder(GAP * 2, GAP * 2, GAP * 2, GAP * 2));

    Theme.heading(title, TITLE_SIZE);
    final JLabel heading = new JLabel("Vote on activities");
    Theme.heading(heading, HEADING_SIZE);
    votesLeft.setForeground(Theme.INK);
    votesLeft.setFont(votesLeft.getFont().deriveFont(Font.BOLD));

    final JPanel dayRow = new JPanel(new BorderLayout());
    final JPanel dayChooser = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, 0));
    final int pickerHeight = dayPicker.getPreferredSize().height;
    dayPicker.setPreferredSize(new Dimension(DAY_PICKER_WIDTH, pickerHeight));
    tripPicker.setPreferredSize(new Dimension(TRIP_PICKER_WIDTH, pickerHeight));
    dayChooser.add(new JLabel("Trip"));
    dayChooser.add(tripPicker);
    dayChooser.add(new JLabel("Day"));
    dayChooser.add(dayPicker);
    dayRow.add(dayChooser, BorderLayout.WEST);
    dayRow.add(votesLeft, BorderLayout.EAST);

    final JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    for (JComponent part : new JComponent[] {title, heading, dayRow, status}) {
      part.setAlignmentX(Component.LEFT_ALIGNMENT);
      header.add(part);
    }

    ideaList.setLayout(new BoxLayout(ideaList, BoxLayout.Y_AXIS));

    // The list takes all the room the window gives it and scrolls when there are more ideas than
    // fit. Its preferred size shows a few rows, so the window is big enough even before any idea
    // is loaded, and the Suggest row and the Back button below are always visible.
    final JScrollPane ideaScroll = new JScrollPane(ideaList);
    ideaScroll.setBorder(BorderFactory.createEmptyBorder());
    ideaScroll.setOpaque(false);
    ideaScroll.getViewport().setOpaque(false);
    ideaScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    ideaScroll.getVerticalScrollBar().setUnitIncrement(ROW_HEIGHT);
    ideaScroll.setPreferredSize(
        new Dimension(LIST_WIDTH, VISIBLE_ROWS * (ROW_HEIGHT + GAP / 2)));

    final JLabel rankedLabel = new JLabel("Ranked by votes");
    rankedLabel.setForeground(Theme.SKY_DARK);
    rankedLabel.setFont(rankedLabel.getFont().deriveFont(Font.BOLD));
    final JPanel listSection = new JPanel(new BorderLayout(0, GAP / 2));
    listSection.setOpaque(false);
    listSection.add(rankedLabel, BorderLayout.NORTH);
    listSection.add(ideaScroll, BorderLayout.CENTER);

    Theme.secondary(back);
    Theme.accent(addIdea);
    back.addActionListener(evt -> backAction.run());
    final JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    backRow.setOpaque(false);
    backRow.add(back);
    final JPanel footer = new JPanel(new BorderLayout(0, GAP));
    footer.setOpaque(false);
    footer.add(buildSuggestPanel(), BorderLayout.NORTH);
    footer.add(backRow, BorderLayout.SOUTH);

    tripPicker.addActionListener(
        evt -> {
          if (!updating && tripPicker.getSelectedItem() != null) {
            // Another trip: show it from its first day with ideas, using that trip's own dates.
            final ActivitiesState.TripChoice choice =
                (ActivitiesState.TripChoice) tripPicker.getSelectedItem();
            voteController.showDay(
                choice.getId(), null, activitiesViewModel.getState().getUsername());
          }
        });
    dayPicker.addActionListener(
        evt -> {
          if (!updating && dayPicker.getSelectedItem() != null) {
            final ActivitiesState state = activitiesViewModel.getState();
            voteController.showDay(
                state.getTripId(), (LocalDate) dayPicker.getSelectedItem(), state.getUsername());
          }
        });

    add(header, BorderLayout.NORTH);
    add(listSection, BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);
  }

  private JPanel buildSuggestPanel() {
    final JPanel panel = new JPanel(new BorderLayout(GAP, 0));
    panel.setOpaque(false);
    final JPanel costPart = new JPanel(new FlowLayout(FlowLayout.RIGHT, GAP, 0));
    costPart.setOpaque(false);
    costPart.add(costLabel);
    costPart.add(newCost);
    costPart.add(addIdea);
    panel.add(new JLabel("Suggest an idea:"), BorderLayout.WEST);
    panel.add(newTitle, BorderLayout.CENTER);
    panel.add(costPart, BorderLayout.EAST);
    addIdea.addActionListener(
        evt -> {
          final ActivitiesState state = activitiesViewModel.getState();
          suggestIdeaController.execute(
              state.getTripId(),
              (LocalDate) dayPicker.getSelectedItem(),
              newTitle.getText(),
              newCost.getText(),
              state.getUsername());
          // The use case runs right away, so the state already says whether it worked.
          if (activitiesViewModel.getState().getError().isEmpty()) {
            newTitle.setText("");
            newCost.setText("");
          }
        });
    return panel;
  }

  public void setVoteController(VoteController voteController) {
    this.voteController = voteController;
  }

  public void setSuggestIdeaController(SuggestIdeaController suggestIdeaController) {
    this.suggestIdeaController = suggestIdeaController;
  }

  /**
   * Sets what the Back button does.
   *
   * @param backAction runs when the user clicks Back
   */
  public void setBackAction(Runnable backAction) {
    this.backAction = backAction;
  }

  @Override
  public void stateChanged() {
    final ActivitiesState state = activitiesViewModel.getState();
    title.setText("Activities - " + state.getTripName());
    costLabel.setText("Cost (" + state.getHomeCurrency() + ")");
    votesLeft.setText(
        "My votes left today: " + state.getVotesLeft() + " of " + state.getVotesPerDay());

    updating = true;
    showTrips(state);
    dayPicker.removeAllItems();
    for (LocalDate tripDay : state.getTripDays()) {
      dayPicker.addItem(tripDay);
    }
    dayPicker.setSelectedItem(state.getDay());
    updating = false;

    if (!state.getError().isEmpty()) {
      status.setForeground(Theme.ERROR);
      status.setText(state.getError());
    } else if (!state.getMessage().isEmpty()) {
      status.setForeground(Theme.SUCCESS);
      status.setText(state.getMessage());
    } else {
      status.setText(" ");
    }

    ideaList.removeAll();
    int rank = 1;
    for (ActivitiesState.IdeaRow idea : state.getRankedIdeas()) {
      ideaList.add(buildRow(rank, idea, state));
      ideaList.add(Box.createVerticalStrut(GAP / 2));
      rank++;
    }
    ideaList.revalidate();
    ideaList.repaint();
  }

  /** Fills the trip picker when the user's trips changed, and selects the trip being shown. */
  private void showTrips(ActivitiesState state) {
    boolean changed = tripPicker.getItemCount() != state.getTrips().size();
    for (int i = 0; i < tripPicker.getItemCount() && !changed; i++) {
      changed = !tripPicker.getItemAt(i).getId().equals(state.getTrips().get(i).getId());
    }
    if (changed) {
      tripPicker.removeAllItems();
      for (ActivitiesState.TripChoice choice : state.getTrips()) {
        tripPicker.addItem(choice);
      }
    }
    for (int i = 0; i < tripPicker.getItemCount(); i++) {
      if (tripPicker.getItemAt(i).getId().equals(state.getTripId())) {
        tripPicker.setSelectedIndex(i);
      }
    }
  }

  private JPanel buildRow(int rank, ActivitiesState.IdeaRow idea, ActivitiesState state) {
    final JPanel row =
        new RoundedPanel(
            new BorderLayout(GAP, 0),
            CARD_ARC,
            Theme.CARD,
            idea.isVotedByUser() ? Theme.MINT_DARK : Theme.MIST,
            2);
    row.setBorder(BorderFactory.createEmptyBorder(GAP / 2, GAP, GAP / 2, GAP));
    row.setAlignmentX(Component.LEFT_ALIGNMENT);
    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_HEIGHT));
    row.setPreferredSize(new Dimension(MIN_ROW_WIDTH, ROW_HEIGHT));

    final JLabel badgeNumber = new JLabel(String.valueOf(rank), SwingConstants.CENTER);
    badgeNumber.setFont(badgeNumber.getFont().deriveFont(Font.BOLD));
    badgeNumber.setForeground(Theme.INK);
    final Color badgeColor = rank == 1 ? Theme.BUTTER : Theme.SKY;
    final JPanel badge =
        new RoundedPanel(new BorderLayout(), BADGE_SIZE, badgeColor, badgeColor, 1);
    badge.add(badgeNumber, BorderLayout.CENTER);
    badge.setPreferredSize(new Dimension(BADGE_SIZE, BADGE_SIZE));

    final JPanel text = new JPanel();
    text.setOpaque(false);
    text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
    final JLabel ideaTitle = new JLabel(idea.getTitle());
    ideaTitle.setFont(ideaTitle.getFont().deriveFont(Font.BOLD));
    text.add(ideaTitle);
    text.add(
        new JLabel(String.format("%.2f %s", idea.getEstimatedCost(), state.getHomeCurrency())));

    final int count = idea.getVoteCount();
    final JLabel votes = new JLabel(count + (count == 1 ? " vote" : " votes"));
    votes.setForeground(Theme.SKY_DARK);
    votes.setFont(votes.getFont().deriveFont(Font.BOLD));

    final JButton button = new JButton(idea.isVotedByUser() ? "Unvote" : "Vote");
    if (idea.isVotedByUser()) {
      Theme.secondary(button);
    } else {
      Theme.accent(button);
    }
    button.addActionListener(
        evt ->
            voteController.vote(
                state.getTripId(), state.getDay(), idea.getId(), state.getUsername()));

    final JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, GAP, 0));
    right.setOpaque(false);
    right.add(votes);
    right.add(button);

    final JPanel badgeHolder = new JPanel(new GridBagLayout());
    badgeHolder.setOpaque(false);
    badgeHolder.add(badge);

    final JPanel left = new JPanel(new BorderLayout(GAP, 0));
    left.setOpaque(false);
    left.add(badgeHolder, BorderLayout.WEST);
    left.add(text, BorderLayout.CENTER);

    row.add(left, BorderLayout.CENTER);
    row.add(right, BorderLayout.EAST);
    return row;
  }
}
