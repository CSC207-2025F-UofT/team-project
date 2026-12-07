package view.questionnaire;

import entity.UserPreferences;
import interface_adapter.recommend.OptionLabels;
import interface_adapter.recommend.RecommendController;
import interface_adapter.recommend.RecommendViewModel;
import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicScrollPaneUI;
import view.homepage.HomePageStyle;
import view.homepage.NavigationBar;

/**
 * The questionnaire page: interests (up to 10), indoor/outdoor, available time and budget.
 * Submitting hands the selections to the controller; errors from the use case show up
 * in the red message label via the view model.
 *
 * <p>The form is taller than some screens allow (the window is capped at the usable screen
 * height), so it sits inside a vertical scroll pane, like the Add Side Quest form.
 */
public final class QuestionnaireView extends JPanel {

  private static final int MARGIN = 18;
  private static final int CONTENT_WIDTH = HomePageStyle.WIDTH - 2 * MARGIN;
  private static final int INTERESTS_HEIGHT = 230;
  private static final int ROW_HEIGHT = 28;
  private static final int SECTION_GAP = 18;
  private static final int SUBMIT_WIDTH = 220;
  private static final int SUBMIT_HEIGHT = 44;
  private static final int PAGE_SCROLLBAR_WIDTH = 8;
  private static final int SCROLL_UNIT = 20;

  /** Holds every field with absolute positions; it is the view of the page's scroll pane. */
  private final JPanel form = new JPanel(null);

  private final RecommendController controller;
  private final List<JCheckBox> interestBoxes = new ArrayList<>();
  private final JLabel interestCountLabel = HomePageStyle.label("0/" + UserPreferences.MAX_INTERESTS
      + " selected", HomePageStyle.UI_FONT.deriveFont(12f));
  private final ButtonGroup activityGroup = new ButtonGroup();
  private final ButtonGroup timeGroup = new ButtonGroup();
  private final ButtonGroup budgetGroup = new ButtonGroup();
  private final JLabel errorLabel = HomePageStyle.label("", HomePageStyle.UI_FONT.deriveFont(13f));

  /**
   * Creates the interest questionnaire screen.
   *
   * @param controller   called when the user presses "Get Recommendations"
   * @param viewModel    listened to, so error messages from the use case are shown
   * @param interestTags the interests to offer, e.g. from QuestDataAccess.getAllTags()
   * @param onBack       called when the back arrow is pressed
   */
  public QuestionnaireView(RecommendController controller, RecommendViewModel viewModel,
      List<String> interestTags, Runnable onBack) {
    this.controller = controller;
    setLayout(new BorderLayout());
    setBackground(HomePageStyle.PAPER);
    setPreferredSize(new Dimension(HomePageStyle.WIDTH,
        HomePageStyle.HEIGHT - NavigationBar.BAR_HEIGHT));
    form.setBackground(HomePageStyle.PAPER);
    HomePageStyle.addPageHeader(form, "Questionnaire");
    addBackButton(onBack);

    int y = 76;
    y = addInterestsSection(y, interestTags);
    // Defaults are the most permissive options, so an untouched form never filters anything out.
    y = addChoiceSection(y, "Indoor or outdoor?", UserPreferences.ACTIVITY_OPTIONS,
        activityGroup, 3, UserPreferences.EITHER);
    y = addChoiceSection(y, "How much time do you have?", UserPreferences.TIME_OPTIONS,
        timeGroup, 2, UserPreferences.TIME_OVER_HOUR);
    y = addChoiceSection(y, "What's your budget?", UserPreferences.BUDGET_OPTIONS,
        budgetGroup, 2, UserPreferences.BUDGET_OVER_50);

    errorLabel.setForeground(HomePageStyle.HEART_FILLED);
    errorLabel.setBounds(MARGIN, y, CONTENT_WIDTH, 22);
    form.add(errorLabel);

    JButton submitButton = HomePageStyle.roundedButton("Get Recommendations",
        HomePageStyle.GREEN, this::submit);
    submitButton.setFont(HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 14f));
    submitButton.setBounds((HomePageStyle.WIDTH - SUBMIT_WIDTH) / 2, y + 34,
        SUBMIT_WIDTH, SUBMIT_HEIGHT);
    form.add(submitButton);

    int formHeight = y + 34 + SUBMIT_HEIGHT + MARGIN;
    form.setPreferredSize(new Dimension(HomePageStyle.WIDTH, formHeight));
    add(createPageScrollPane(), BorderLayout.CENTER);

    viewModel.addPropertyChangeListener(
        event -> errorLabel.setText(viewModel.getState().getErrorMessage()));
  }

  /** Back arrow in the top-left corner (addPageHeader no longer draws one). */
  private void addBackButton(Runnable onBack) {
    JButton backButton = HomePageStyle.paintedButton("Back", (graphics, width, height) -> {
      graphics.translate(width, 0);
      graphics.scale(-1, 1);   // mirror the right-pointing arrow into a left-pointing one
      HomePageStyle.paintNextArrow(graphics, width, height);
    }, onBack);
    backButton.setBounds(18, 24, 32, 32);
    form.add(backButton);
  }

  /** Vertical scroll pane around the form, with a slim bar so the content is not clipped. */
  private JScrollPane createPageScrollPane() {
    JScrollPane pageScroll = new JScrollPane(form,
        ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    pageScroll.setUI(new BasicScrollPaneUI());
    pageScroll.setBorder(BorderFactory.createEmptyBorder());
    pageScroll.getViewport().setBackground(HomePageStyle.PAPER);
    pageScroll.getVerticalScrollBar().setUI(new BasicScrollBarUI());
    pageScroll.getVerticalScrollBar().setPreferredSize(
        new Dimension(PAGE_SCROLLBAR_WIDTH, 0));
    pageScroll.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT);
    pageScroll.getAccessibleContext().setAccessibleName("Questionnaire form");
    return pageScroll;
  }

  // ----- Interests ----------------------------------------------------------------------

  private int addInterestsSection(int y, List<String> interestTags) {
    JLabel caption = HomePageStyle.label("What are you interested in?",
        HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 16f));
    caption.setHorizontalAlignment(SwingConstants.LEFT);
    caption.setBounds(MARGIN, y, CONTENT_WIDTH - 100, 24);
    form.add(caption);

    interestCountLabel.setHorizontalAlignment(SwingConstants.RIGHT);
    interestCountLabel.setForeground(HomePageStyle.PROFILE_MUTED);
    interestCountLabel.setBounds(HomePageStyle.WIDTH - MARGIN - 100, y, 100, 24);
    form.add(interestCountLabel);

    JPanel card = new JPanel(null) {
      @Override
      protected void paintComponent(Graphics graphics) {
        HomePageStyle.paintRounded(graphics, HomePageStyle.CARD_GREEN,
            getWidth(), getHeight(), 36);
      }
    };
    card.setOpaque(false);
    card.setBounds(MARGIN, y + 28, CONTENT_WIDTH, INTERESTS_HEIGHT);

    WidthTrackingPanel boxesPanel = new WidthTrackingPanel(new GridLayout(0, 2, 6, 2));
    boxesPanel.setOpaque(false);
    if (interestTags.isEmpty()) {
      boxesPanel.add(HomePageStyle.label("No interests available yet.",
          HomePageStyle.UI_FONT.deriveFont(13f)));
    }
    for (String tag : interestTags) {
      JCheckBox box = new JCheckBox(capitalize(tag));
      box.putClientProperty("html.disable", true);
      box.setActionCommand(tag);
      box.setOpaque(false);
      box.setFont(HomePageStyle.UI_FONT.deriveFont(13f));
      box.setForeground(HomePageStyle.INK);
      box.setFocusPainted(false);
      box.addActionListener(event -> updateInterestLimit());
      interestBoxes.add(box);
      boxesPanel.add(box);
    }
    add(optionPanel);
    return y + 26 + rows * ROW_HEIGHT + SECTION_GAP;
  }

  // ----- Submit -------------------------------------------------------------------------

  private void submit() {
    List<String> interests = new ArrayList<>();
    for (JCheckBox box : interestBoxes) {
      if (box.isSelected()) {
        interests.add(box.getActionCommand());
      }
    }
    controller.execute(interests, selectedValue(activityGroup),
        selectedValue(timeGroup), selectedValue(budgetGroup));
  }

  private static String selectedValue(ButtonGroup group) {
    ButtonModel selection = group.getSelection();
    return selection == null ? null : selection.getActionCommand();
  }

  private static String capitalize(String text) {
    return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
  }

    JScrollPane scrollPane = new JScrollPane(boxesPanel) {
      @Override
      protected void processMouseWheelEvent(MouseWheelEvent event) {
        if (!passWheelToPageAtEdge(this, event)) {
          super.processMouseWheelEvent(event);
        }
      }
    };
    scrollPane.setUI(new BasicScrollPaneUI());
    scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI());
    scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(16, 0));
    scrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT);
    scrollPane.setBorder(null);
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scrollPane.getAccessibleContext().setAccessibleName("Interests list");
    scrollPane.setBounds(16, 14, CONTENT_WIDTH - 32, INTERESTS_HEIGHT - 28);
    card.add(scrollPane);
    form.add(card);
    return y + 28 + INTERESTS_HEIGHT + SECTION_GAP;
  }

  /**
   * A nested scroll pane swallows every wheel event, so the page would feel stuck while the
   * cursor is over the interests card. When the list is already at its top (scrolling up) or
   * bottom (scrolling down), the event is handed to the page's scroll pane instead.
   * The check runs before the list handles the event, so one notch never scrolls both.
   *
   * @return true if the event was handed to the page
   */
  private static boolean passWheelToPageAtEdge(JScrollPane inner, MouseWheelEvent event) {
    JScrollBar bar = inner.getVerticalScrollBar();
    boolean atTop = bar.getValue() <= bar.getMinimum();
    boolean atBottom = bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum();
    boolean scrollingUp = event.getWheelRotation() < 0;
    if (scrollingUp ? atTop : atBottom) {
      Container page = SwingUtilities.getAncestorOfClass(JScrollPane.class, inner.getParent());
      if (page != null) {
        page.dispatchEvent(SwingUtilities.convertMouseEvent(inner, event, page));
        return true;
      }
    }
    return false;
  }

  /**
   * Once the maximum is reached, the unchecked boxes are disabled (the interactor enforces it too).
   */
  private void updateInterestLimit() {
    int selected = 0;
    for (JCheckBox box : interestBoxes) {
      if (box.isSelected()) {
        selected++;
      }
    }
    boolean full = selected >= UserPreferences.MAX_INTERESTS;
    for (JCheckBox box : interestBoxes) {
      box.setEnabled(box.isSelected() || !full);
    }
    interestCountLabel.setText(selected + "/" + UserPreferences.MAX_INTERESTS + " selected");
  }

  // ----- Single-choice sections ---------------------------------------------------------

  private int addChoiceSection(int y, String captionText, List<String> options,
      ButtonGroup group, int columns, String defaultOption) {
    JLabel caption = HomePageStyle.label(captionText,
        HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 16f));
    caption.setHorizontalAlignment(SwingConstants.LEFT);
    caption.setBounds(MARGIN, y, CONTENT_WIDTH, 24);
    form.add(caption);

    int rows = (options.size() + columns - 1) / columns;
    JPanel optionPanel = new JPanel(new GridLayout(rows, columns, 6, 2));
    optionPanel.setOpaque(false);
    optionPanel.setBounds(MARGIN, y + 26, CONTENT_WIDTH, rows * ROW_HEIGHT);
    for (String option : options) {
      JRadioButton button = new JRadioButton(capitalize(OptionLabels.label(option)));
      button.putClientProperty("html.disable", true);
      button.setActionCommand(option);
      button.setOpaque(false);
      button.setFont(HomePageStyle.UI_FONT.deriveFont(13f));
      button.setForeground(HomePageStyle.INK);
      button.setFocusPainted(false);
      button.setSelected(option.equals(defaultOption));
      group.add(button);
      optionPanel.add(button);
    }
    form.add(optionPanel);
    return y + 26 + rows * ROW_HEIGHT + SECTION_GAP;
  }

  // ----- Submit -------------------------------------------------------------------------

  private void submit() {
    List<String> interests = new ArrayList<>();
    for (JCheckBox box : interestBoxes) {
      if (box.isSelected()) {
        interests.add(box.getActionCommand());
      }
    }
    controller.execute(interests, selectedValue(activityGroup),
        selectedValue(timeGroup), selectedValue(budgetGroup));
  }

  private static String selectedValue(ButtonGroup group) {
    ButtonModel selection = group.getSelection();
    return selection == null ? null : selection.getActionCommand();
  }

  private static String capitalize(String text) {
    return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
  }

  /** A panel that is as wide as its scroll pane, so the checkbox columns never get clipped. */
  private static final class WidthTrackingPanel extends JPanel implements Scrollable {
    WidthTrackingPanel(LayoutManager layout) {
      super(layout);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
      return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
      return SCROLL_UNIT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
      return visibleRect.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
      return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
      return false;
    }
  }
}
