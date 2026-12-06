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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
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
 * The View for voting on a day's activity ideas. It shows what the voted ideas cost against the
 * daily budget, how many votes the user has left, and the day's ideas ranked by votes. Clicking
 * Vote spends a vote on an idea and clicking Voted takes it back.
 */
public class ActivitiesView extends JPanel implements ActivitiesViewModelListener {

  private static final float TITLE_SIZE = 22f;
  private static final float HEADING_SIZE = 16f;
  private static final float STAT_SIZE = 26f;
  private static final int BADGE_SIZE = 28;
  private static final int CARD_ARC = 22;
  private static final int ROW_ARC = 18;
  private static final int DAY_PICKER_WIDTH = 140;
  private static final int TRIP_PICKER_WIDTH = 240;
  private static final int GAP = 8;
  private static final int CARD_PADDING = 16;
  private static final int ROW_HEIGHT = 64;
  private static final int LIST_WIDTH = 760;
  private static final int MIN_ROW_WIDTH = 400;
  private static final int VISIBLE_ROWS = 4;
  private static final Color VOTED_FILL = new Color(0xE9F6EE);

  private final ActivitiesViewModel activitiesViewModel;
  private VoteController voteController;
  private SuggestIdeaController suggestIdeaController;
  private Runnable backAction = () -> {};

  private final JLabel title = new JLabel("Activities");
  private final JComboBox<ActivitiesState.TripChoice> tripPicker = new JComboBox<>();
  private final JComboBox<LocalDate> dayPicker = new JComboBox<>();
  private final JLabel plannedValue = new JLabel(" ");
  private final MeterBar plannedBar = new MeterBar();
  private final JLabel plannedNote = new JLabel(" ");
  private final JLabel votesValue = new JLabel(" ");
  private final MeterBar votesBar = new MeterBar();
  private final JLabel votesNote = new JLabel(" ");
  private final JLabel status = new JLabel(" ");
  private final JPanel ideaList = new JPanel();
  private final JButton back = new JButton("← Back");
  private final JTextField newTitle = new JTextField(14);
  private final JTextField newCost = new JTextField(6);
  private final JLabel costLabel = new JLabel("Cost");
  private final JButton addIdea = new JButton("+ Add idea");

  /** True while the view fills the pickers, so that doing so does not count as a user pick. */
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

    final JPanel pickers = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, 0));
    pickers.setOpaque(false);
    final int pickerHeight = dayPicker.getPreferredSize().height;
    dayPicker.setPreferredSize(new Dimension(DAY_PICKER_WIDTH, pickerHeight));
    tripPicker.setPreferredSize(new Dimension(TRIP_PICKER_WIDTH, pickerHeight));
    pickers.add(new JLabel("Trip"));
    pickers.add(tripPicker);
    pickers.add(new JLabel("Day"));
    pickers.add(dayPicker);

    final JPanel stats = new JPanel(new GridLayout(1, 2, GAP * 2, 0));
    stats.setOpaque(false);
    stats.add(buildStatCard("Planned spending", plannedValue, plannedBar, plannedNote));
    stats.add(buildStatCard("Votes remaining", votesValue, votesBar, votesNote));

    final JLabel ideasHeading = new JLabel("Activity ideas");
    Theme.heading(ideasHeading, HEADING_SIZE);
    final JLabel rankedLabel = new JLabel("Ranked by votes");
    rankedLabel.setForeground(Theme.SKY_DARK);
    rankedLabel.setFont(rankedLabel.getFont().deriveFont(Font.BOLD));
    final JPanel ideasHeader = new JPanel(new BorderLayout());
    ideasHeader.setOpaque(false);
    ideasHeader.add(ideasHeading, BorderLayout.WEST);
    ideasHeader.add(rankedLabel, BorderLayout.EAST);

    final JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.setOpaque(false);
    for (JComponent part : new JComponent[] {title, pickers, stats, status, ideasHeader}) {
      part.setAlignmentX(Component.LEFT_ALIGNMENT);
      header.add(part);
      header.add(Box.createVerticalStrut(GAP));
    }

    ideaList.setLayout(new BoxLayout(ideaList, BoxLayout.Y_AXIS));
    ideaList.setOpaque(false);

    // The list takes all the room the window gives it and scrolls when there are more ideas than
    // fit. Its preferred size shows a few rows, so the window is big enough even before any idea
    // is loaded, and the Suggest card and the Back button below are always visible.
    final JScrollPane ideaScroll = new JScrollPane(ideaList);
    ideaScroll.setBorder(BorderFactory.createEmptyBorder());
    ideaScroll.setOpaque(false);
    ideaScroll.getViewport().setOpaque(false);
    ideaScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    ideaScroll.getVerticalScrollBar().setUnitIncrement(ROW_HEIGHT);
    ideaScroll.setPreferredSize(
        new Dimension(LIST_WIDTH, VISIBLE_ROWS * (ROW_HEIGHT + GAP / 2)));

    Theme.secondary(back);
    Theme.accent(addIdea);
    back.addActionListener(evt -> backAction.run());
    final JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    backRow.setOpaque(false);
    backRow.add(back);
    final JPanel footer = new JPanel(new BorderLayout(0, GAP));
    footer.setOpaque(false);
    footer.add(buildSuggestCard(), BorderLayout.NORTH);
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
    add(ideaScroll, BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);
  }

  /** A white card with a small caption, a big value, a progress bar and a note underneath. */
  private JPanel buildStatCard(String caption, JLabel value, MeterBar bar, JLabel note) {
    final JPanel card = new RoundedPanel(new BorderLayout(), CARD_ARC, Theme.CARD, Theme.MIST, 2);
    card.setBorder(
        BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));
    final JPanel content = new JPanel();
    content.setOpaque(false);
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    final JLabel captionLabel = new JLabel(caption);
    captionLabel.setForeground(Theme.SKY_DARK);
    value.setFont(value.getFont().deriveFont(Font.BOLD, STAT_SIZE));
    for (JComponent part : new JComponent[] {captionLabel, value, bar, note}) {
      part.setAlignmentX(Component.LEFT_ALIGNMENT);
      content.add(part);
      content.add(Box.createVerticalStrut(GAP / 2));
    }
    card.add(content, BorderLayout.CENTER);
    return card;
  }

  /** The "Suggest a new activity" card: a name, a cost and an Add idea button. */
  private JPanel buildSuggestCard() {
    final JPanel card = new RoundedPanel(new BorderLayout(), CARD_ARC, Theme.CARD, Theme.MIST, 2);
    card.setBorder(
        BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));
    final JLabel heading = new JLabel("Suggest a new activity");
    Theme.heading(heading, HEADING_SIZE);

    final JPanel form = new JPanel(new GridBagLayout());
    form.setOpaque(false);
    final GridBagConstraints c = new GridBagConstraints();
    c.anchor = GridBagConstraints.WEST;
    c.insets = new Insets(GAP / 2, 0, 0, GAP);
    c.gridy = 0;
    c.gridx = 0;
    form.add(new JLabel("Activity name"), c);
    c.gridx = 1;
    form.add(costLabel, c);
    c.gridy = 1;
    c.gridx = 0;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.weightx = 1;
    form.add(newTitle, c);
    c.gridx = 1;
    c.weightx = 0;
    form.add(newCost, c);
    c.gridx = 2;
    c.insets = new Insets(GAP / 2, 0, 0, 0);
    form.add(addIdea, c);

    card.add(heading, BorderLayout.NORTH);
    card.add(form, BorderLayout.CENTER);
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
    return card;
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
    showPlannedSpending(state);
    showVotesRemaining(state);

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

  /** Shows what the voted ideas cost against the daily budget, in red when it is over. */
  private void showPlannedSpending(ActivitiesState state) {
    final String currency = state.getHomeCurrency();
    final double planned = state.getPlannedCost();
    final double budget = state.getDailyBudget();
    final boolean over = planned > budget;
    final Color color = over ? Theme.ERROR : Theme.MINT_DARK;
    plannedValue.setText(String.format("%.2f / %.2f %s", planned, budget, currency));
    plannedValue.setForeground(over ? Theme.ERROR : Theme.INK);
    double ratio = 0;
    if (budget > 0) {
      ratio = planned / budget;
    } else if (planned > 0) {
      ratio = 1;
    }
    plannedBar.setMeter(ratio, color);
    plannedNote.setForeground(over ? Theme.ERROR : Theme.SUCCESS);
    plannedNote.setText(
        over
            ? String.format("%.2f %s over budget", planned - budget, currency)
            : String.format("%.2f %s left in the daily budget", budget - planned, currency));
  }

  /** Shows how many of the user's votes for the day are left. */
  private void showVotesRemaining(ActivitiesState state) {
    final int perDay = state.getVotesPerDay();
    final int left = state.getVotesLeft();
    votesValue.setText(left + " of " + perDay);
    votesValue.setForeground(Theme.INK);
    votesBar.setMeter(perDay == 0 ? 0 : (double) (perDay - left) / perDay, Theme.MINT_DARK);
    votesNote.setForeground(Theme.SUCCESS);
    votesNote.setText(left == 0 ? "All votes used" : left + " left to spend");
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
    final boolean voted = idea.isVotedByUser();
    final JPanel row =
        new RoundedPanel(
            new BorderLayout(GAP, 0),
            ROW_ARC,
            voted ? VOTED_FILL : Theme.CARD,
            voted ? Theme.MINT : Theme.MIST,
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
    ideaTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
    text.add(ideaTitle);
    text.add(buildDetailLine(idea, state));

    final int count = idea.getVoteCount();
    final JLabel votes = new JLabel(count + (count == 1 ? " vote" : " votes"));
    votes.setForeground(Theme.SKY_DARK);
    votes.setFont(votes.getFont().deriveFont(Font.BOLD));

    final JButton button = new JButton(voted ? "✓ Voted" : "Vote");
    if (voted) {
      Theme.accent(button);
      button.setToolTipText("Click to take your vote back");
    } else {
      Theme.secondary(button);
    }
    button.addActionListener(
        evt ->
            voteController.vote(
                state.getTripId(), state.getDay(), idea.getId(), state.getUsername()));

    final JPanel right = new JPanel(new GridBagLayout());
    right.setOpaque(false);
    final GridBagConstraints gap = new GridBagConstraints();
    gap.insets = new Insets(0, 0, 0, GAP);
    right.add(buildVoterBalls(idea, state), gap);
    right.add(votes, gap);
    right.add(button, new GridBagConstraints());

    final JPanel badgeHolder = new JPanel(new GridBagLayout());
    badgeHolder.setOpaque(false);
    badgeHolder.add(badge);

    final JPanel left = new JPanel(new BorderLayout(GAP, 0));
    left.setOpaque(false);
    left.add(badgeHolder, BorderLayout.WEST);
    final JPanel textHolder = new JPanel(new GridBagLayout());
    textHolder.setOpaque(false);
    final GridBagConstraints west = new GridBagConstraints();
    west.anchor = GridBagConstraints.WEST;
    west.weightx = 1;
    textHolder.add(text, west);
    left.add(textHolder, BorderLayout.CENTER);

    row.add(left, BorderLayout.CENTER);
    row.add(right, BorderLayout.EAST);
    return row;
  }

  /** A row of round badges, one per member who voted, each showing the member's initial. */
  private JPanel buildVoterBalls(ActivitiesState.IdeaRow idea, ActivitiesState state) {
    final JPanel balls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
    balls.setOpaque(false);
    for (String voter : idea.getVoters()) {
      final String shown = voter.equals(state.getUsername()) ? voter + " (you)" : voter;
      balls.add(new InitialBall(voter, shown));
    }
    return balls;
  }

  /** The line under an idea's title: its cost, then a tag if it is a group favourite. */
  private JPanel buildDetailLine(ActivitiesState.IdeaRow idea, ActivitiesState state) {
    final JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    line.setOpaque(false);
    line.setAlignmentX(Component.LEFT_ALIGNMENT);
    line.add(
        new JLabel(
            idea.getEstimatedCost() == 0
                ? "Free"
                : String.format("%.2f %s", idea.getEstimatedCost(), state.getHomeCurrency())));
    if (state.getFavouriteIdeaIds().contains(idea.getId())) {
      final JLabel tag =
          new JLabel(
              state.getFavouriteIdeaIds().size() > 1
                  ? "  ·  Tied for group favourite"
                  : "  ·  Group favourite");
      tag.setForeground(Theme.MINT_DARK);
      tag.setFont(tag.getFont().deriveFont(Font.BOLD));
      line.add(tag);
    }
    return line;
  }

  /** A small coloured ball showing a member's first initial; hover shows the full username. */
  private static final class InitialBall extends JComponent {

    private static final int SIZE = 28;
    private static final Color[] COLOURS = {
      new Color(0x5B78C8), new Color(0x7BA05B), new Color(0xE07A4F),
      new Color(0x8E6BBF), new Color(0x2FA5A0), new Color(0xD9922B)
    };

    private final String initial;
    private final Color colour;

    InitialBall(String username, String tooltip) {
      this.initial = username.isEmpty() ? "?" : username.substring(0, 1).toUpperCase();
      this.colour = COLOURS[Math.floorMod(username.toLowerCase().hashCode(), COLOURS.length)];
      setToolTipText(tooltip);
      setPreferredSize(new Dimension(SIZE, SIZE));
    }

    @Override
    protected void paintComponent(Graphics g) {
      final Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setRenderingHint(
          RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g2.setColor(colour);
      g2.fillOval(0, 0, SIZE - 1, SIZE - 1);
      g2.setColor(Color.WHITE);
      g2.setFont(getFont().deriveFont(Font.BOLD));
      final int width = g2.getFontMetrics().stringWidth(initial);
      final int ascent = g2.getFontMetrics().getAscent();
      final int descent = g2.getFontMetrics().getDescent();
      g2.drawString(initial, (SIZE - width) / 2, (SIZE + ascent - descent) / 2);
      g2.dispose();
    }
  }
}
