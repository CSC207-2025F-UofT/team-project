package view.homepage;


import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicScrollPaneUI;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/**
 * The home page: the user's profile card, their current quests, and the recommended quests below
 * them.
 */
public final class HomePageView extends JPanel {

  /** What the home page needs to show one current quest. */
  public static final class QuestRow {
    private final String questName;
    private final Runnable onCompleteQuest;
    private final Runnable onCancelQuest;

    /** Creates a row; the actions run when the quest's buttons are pressed. */
    public QuestRow(String questName, Runnable onCompleteQuest, Runnable onCancelQuest) {
      this.questName = questName;
      this.onCompleteQuest = onCompleteQuest;
      this.onCancelQuest = onCancelQuest;
    }
  }

  /** What the home page needs to show one recommended quest. */
  public static final class RecommendedQuest {
    private final String questName;
    private final Runnable onStartQuest;

    /** Creates a card. */
    public RecommendedQuest(String questName, Runnable onStartQuest) {
      this.questName = questName;
      this.onStartQuest = onStartQuest;
    }
  }

  private static final int PROFILE_Y = 80;
  private static final int PROFILE_HEIGHT = 153;
  private static final int CURRENT_QUESTS_CAPTION_Y = PROFILE_Y + PROFILE_HEIGHT + 10;
  private static final int CURRENT_QUESTS_Y = CURRENT_QUESTS_CAPTION_Y + 32;
  private static final int RECOMMENDED_HEIGHT = 165;
  private static final int RECOMMENDED_CARD_WIDTH = 114;
  private static final int RECOMMENDED_CARD_HEIGHT = 105;
  private static final int RECOMMENDED_CARD_GAP = 8;
  private static final int RECOMMENDED_PROMPT_WIDTH = 346;
  private static final String RECOMMENDED_PROMPT = "Click the grey arrow to start a Questionnaire!";
  private static final int RECOMMENDED_WHEEL_PIXELS = 40;

  private final JLabel usernameLabel =
      HomePageStyle.label("Username", HomePageStyle.UI_FONT.deriveFont(20f));
  private final JLabel levelLabel = HomePageStyle.label("LEVEL 1", HomePageStyle.UI_FONT
      .deriveFont(11f).deriveFont(Collections.singletonMap(TextAttribute.TRACKING, 0.12f)));
  private final JLabel xpLabel =
      HomePageStyle.label("0/100 XP", HomePageStyle.UI_FONT.deriveFont(14f));
  private final JComponent xpBar = createXpBar();
  private final JComponent avatarView = createAvatarView();
  private final JPanel questCardsPanel = new JPanel();
  private final JScrollPane questScrollPane = new JScrollPane(questCardsPanel);
  private double pendingScrollPixels;
  private final JPanel recommendedSection;
  private final JPanel recommendedCardsPanel = new JPanel();
  private final JScrollPane recommendedScrollPane = new JScrollPane(recommendedCardsPanel);
  private Image avatarImage;
  private double xpProgress;
  private double pendingRecommendedScrollPixels;
  private int dragStartScreenX;
  private int dragStartViewX;
  private Runnable onEditUsername = () -> {};
  private Runnable onChangePhoto = () -> {};
  private Runnable onOpenRecommendations;

  // Lets the recommended row be dragged with the mouse, wherever on a card the drag starts.
  private final MouseAdapter recommendedDragScroller = new MouseAdapter() {
    @Override
    public void mousePressed(MouseEvent event) {
      dragStartScreenX = event.getXOnScreen();
      dragStartViewX = recommendedScrollPane.getViewport().getViewPosition().x;
    }

    @Override
    public void mouseDragged(MouseEvent event) {
      setRecommendedScrollX(dragStartViewX - (event.getXOnScreen() - dragStartScreenX));
    }
  };

  /** Builds the home page with an empty profile card and no quests. */
  public HomePageView() {
    setLayout(null);
    setBackground(HomePageStyle.PAPER);
    setPreferredSize(new Dimension(HomePageStyle.WIDTH,
        HomePageStyle.HEIGHT - NavigationBar.BAR_HEIGHT));
    HomePageStyle.addPageHeader(this, "Home");
    add(createUserProfilePanel());

    JLabel currentQuestsCaption = HomePageStyle.label("Current Quests",
        HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 18f));
    currentQuestsCaption.setBounds(18, CURRENT_QUESTS_CAPTION_Y, HomePageStyle.WIDTH - 36, 28);
    add(currentQuestsCaption);

    configureQuestScrollPane();
    add(questScrollPane);

    recommendedSection = createRecommendedQuestsSection();
    add(recommendedSection);
  }

  @Override
  public void doLayout() {
    super.doLayout();
    int recommendedY = getHeight() - RECOMMENDED_HEIGHT - 8;
    recommendedSection.setBounds(0, recommendedY, getWidth(), RECOMMENDED_HEIGHT);
    questScrollPane.setBounds(0, CURRENT_QUESTS_Y, getWidth(),
        Math.max(0, recommendedY - 8 - CURRENT_QUESTS_Y));
  }

  private void configureQuestScrollPane() {
    questCardsPanel.setLayout(new BoxLayout(questCardsPanel, BoxLayout.Y_AXIS));
    questCardsPanel.setBackground(HomePageStyle.PAPER);
    questCardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
    // Keep the scrollbar in its own gutter even on platforms with overlay scrollbars.
    questScrollPane.setUI(new BasicScrollPaneUI());
    questScrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI());
    questScrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(16, 0));
    questScrollPane.setBorder(null);
    questScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    questScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    questScrollPane.getVerticalScrollBar().setUnitIncrement(20);
    questScrollPane.setFocusable(true);
    questScrollPane.getAccessibleContext().setAccessibleName("Current quests list");
    InputMap scrollKeyBindings = questScrollPane.getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    scrollKeyBindings.put(KeyStroke.getKeyStroke("UP"), "unitScrollUp");
    scrollKeyBindings.put(KeyStroke.getKeyStroke("DOWN"), "unitScrollDown");
    scrollKeyBindings.put(KeyStroke.getKeyStroke("PAGE_UP"), "scrollUp");
    scrollKeyBindings.put(KeyStroke.getKeyStroke("PAGE_DOWN"), "scrollDown");
    scrollKeyBindings.put(KeyStroke.getKeyStroke("HOME"), "scrollHome");
    scrollKeyBindings.put(KeyStroke.getKeyStroke("END"), "scrollEnd");
    // Swing's default wheel handler uses whole notches, losing small trackpad movements.
    questScrollPane.setWheelScrollingEnabled(false);
    questScrollPane.addMouseWheelListener(this::scrollWithWheel);
  }

  private void scrollWithWheel(MouseWheelEvent event) {
    double wheelRotation = event.getPreciseWheelRotation();
    if (wheelRotation == 0 || event.isShiftDown() || event.isControlDown() || event.isMetaDown()) {
      return;
    }
    JScrollBar verticalScrollBar = questScrollPane.getVerticalScrollBar();
    int direction = wheelRotation < 0 ? -1 : 1;
    int pixelsPerWheelNotch = event.getScrollType() == MouseWheelEvent.WHEEL_BLOCK_SCROLL
        ? verticalScrollBar.getBlockIncrement(direction)
        : event.getScrollAmount() * verticalScrollBar.getUnitIncrement(direction);
    pendingScrollPixels += wheelRotation * pixelsPerWheelNotch;
    int wholePixelsToScroll = (int) pendingScrollPixels;
    pendingScrollPixels -= wholePixelsToScroll;
    verticalScrollBar.setValue(verticalScrollBar.getValue() + wholePixelsToScroll);
    event.consume();
  }

  // ----- Public API for later linking ---------------------------------------------------

  /** Sets what happens when the user edits their username or changes their photo. */
  public void setProfileActions(Runnable onEditUsername, Runnable onChangePhoto) {
    this.onEditUsername = onEditUsername;
    this.onChangePhoto = onChangePhoto;
  }

  /**
   * Sets what the grey arrow next to "Recommended for you" does. Until this is set,
   * the arrow just scrolls the row of recommended cards.
   */
  public void setOpenRecommendationsAction(Runnable onOpenRecommendations) {
    this.onOpenRecommendations = onOpenRecommendations;
  }

  /** Shows the user's name, level and progress towards the next level. */
  public void showUserProfile(String username, int level, int currentXp, int xpForNextLevel) {
    usernameLabel.setText(username);
    usernameLabel.setToolTipText(username);
    levelLabel.setText("LEVEL " + level);
    xpProgress =
        xpForNextLevel <= 0 ? 0 : Math.max(0, Math.min(1, (double) currentXp / xpForNextLevel));
    xpLabel.setText(currentXp + "/" + xpForNextLevel + " XP");
    xpBar.repaint();
  }

  /** Pass null to go back to the placeholder picture. */
  public void setAvatar(Image avatar) {
    avatarImage = avatar;
    avatarView.repaint();
  }

  /** Replaces the current quest cards; an empty list shows a placeholder message. */
  public void showCurrentQuests(List<QuestRow> quests) {
    pendingScrollPixels = 0;
    questCardsPanel.removeAll();
    if (quests.isEmpty()) {
      JLabel emptyStateLabel = HomePageStyle.label("There are no current quests yet.",
          HomePageStyle.UI_FONT.deriveFont(14f));
      emptyStateLabel.setAlignmentX(CENTER_ALIGNMENT);
      questCardsPanel.add(Box.createVerticalStrut(24));
      questCardsPanel.add(emptyStateLabel);
    }
    for (int questIndex = 0; questIndex < quests.size(); questIndex++) {
      if (questIndex > 0) {
        questCardsPanel.add(Box.createVerticalStrut(12));
      }
      questCardsPanel.add(createQuestCard(quests.get(questIndex)));
    }
    questScrollPane.getViewport().setViewPosition(new Point());
    questCardsPanel.revalidate();
    questCardsPanel.repaint();
  }

  /** Replaces the recommended quest cards; an empty list shows the questionnaire prompt. */
  public void showRecommendedQuests(List<RecommendedQuest> quests) {
    pendingRecommendedScrollPixels = 0;
    recommendedCardsPanel.removeAll();
    recommendedCardsPanel.add(Box.createHorizontalStrut(6));
    if (quests.isEmpty()) {
      recommendedCardsPanel.add(createQuestionnairePromptCard());
    }
    for (int questIndex = 0; questIndex < quests.size(); questIndex++) {
      if (questIndex > 0) {
        recommendedCardsPanel.add(Box.createHorizontalStrut(RECOMMENDED_CARD_GAP));
      }
      recommendedCardsPanel.add(createRecommendedCard(quests.get(questIndex)));
    }
    recommendedCardsPanel.add(Box.createHorizontalStrut(6));
    recommendedScrollPane.getViewport().setViewPosition(new Point());
    recommendedCardsPanel.revalidate();
    recommendedCardsPanel.repaint();
  }

  // ----- Profile card -------------------------------------------------------------------

  private JPanel createUserProfilePanel() {
    JPanel profileCard = new JPanel(null) {
      @Override
      protected void paintComponent(Graphics graphics) {
        HomePageStyle.paintRounded(graphics, HomePageStyle.CARD_GREEN, getWidth(), getHeight(), 60);
      }
    };
    profileCard.setOpaque(false);
    profileCard.setBounds(7, PROFILE_Y, 400, PROFILE_HEIGHT);

    // Added before the avatar so the camera badge paints on top of it.
    JButton changePhotoButton = HomePageStyle.paintedButton("Change photo",
        HomePageStyle::paintCameraBadge, () -> onChangePhoto.run());
    changePhotoButton.setBounds(95, 98, 44, 44);
    profileCard.add(changePhotoButton);

    avatarView.setBounds(22, 18, 117, 117);
    profileCard.add(avatarView);

    usernameLabel.setHorizontalAlignment(SwingConstants.LEFT);
    usernameLabel.setBounds(152, 30, 136, 32);
    profileCard.add(usernameLabel);

    JButton editUsernameButton = HomePageStyle.paintedButton("Edit username",
        HomePageStyle::paintPencil, () -> onEditUsername.run());
    editUsernameButton.setBounds(292, 32, 28, 28);
    profileCard.add(editUsernameButton);

    levelLabel.setHorizontalAlignment(SwingConstants.LEFT);
    levelLabel.setForeground(HomePageStyle.PROFILE_MUTED);
    levelLabel.setBounds(152, 62, 200, 16);
    profileCard.add(levelLabel);

    xpBar.setBounds(152, 86, 128, 28);
    profileCard.add(xpBar);

    xpLabel.setHorizontalAlignment(SwingConstants.LEFT);
    xpLabel.setBounds(288, 86, 104, 28);
    profileCard.add(xpLabel);
    return profileCard;
  }

  private JComponent createAvatarView() {
    return new JComponent() {
      @Override
      protected void paintComponent(Graphics graphics) {
        Graphics2D avatarGraphics = (Graphics2D) graphics.create();
        avatarGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
        avatarGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int avatarW = getWidth();
        int avatarH = getHeight();
        avatarGraphics.setClip(new Ellipse2D.Float(0, 0, avatarW, avatarH));
        if (avatarImage == null) {
          avatarGraphics.setPaint(new GradientPaint(0, 0, new Color(0xbfe0f5), 0, avatarH,
              new Color(0xeaf5fb)));
          avatarGraphics.fillRect(0, 0, avatarW, avatarH);
          avatarGraphics.setColor(new Color(0xa8c957));
          avatarGraphics.fill(new Ellipse2D.Float(-avatarW * .2f, avatarH * .6f, avatarW * 1.4f,
              avatarH));
        } else {
          int imageW = Math.max(1, avatarImage.getWidth(null));
          int imageH = Math.max(1, avatarImage.getHeight(null));
          double scale = Math.max((double) avatarW / imageW, (double) avatarH / imageH);
          int drawW = (int) Math.round(imageW * scale);
          int drawH = (int) Math.round(imageH * scale);
          avatarGraphics.drawImage(avatarImage, (avatarW - drawW) / 2, (avatarH - drawH) / 2, drawW,
              drawH, null);
        }
        avatarGraphics.dispose();
      }
    };
  }

  private JComponent createXpBar() {
    return new JComponent() {
      @Override
      protected void paintComponent(Graphics graphics) {
        HomePageStyle.paintRounded(graphics, HomePageStyle.XP_TRACK, getWidth(), getHeight(),
            getHeight());
        int fillWidth = (int) Math.round(getWidth() * xpProgress);
        if (fillWidth > 0) {
          HomePageStyle.paintRounded(graphics, HomePageStyle.XP_FILL,
              Math.max(fillWidth, getHeight()), getHeight(), getHeight());
        }
      }
    };
  }

  /** Cuts the text to the longest prefix that fits in maxWidth and adds "..." when it was shortened. */
  private static String ellipsize(String text, Font font, int maxWidth) {
    FontMetrics metrics = new JLabel().getFontMetrics(font);
    if (metrics.stringWidth(text) <= maxWidth) {
      return text;
    }
    String dots = "...";
    int end = text.length();
    while (end > 0
            && metrics.stringWidth(text.substring(0, end).stripTrailing() + dots) > maxWidth) {
      end--;
    }
    return text.substring(0, end).stripTrailing() + dots;
  }

  /** Centered text of at most maxLines lines. The last line ends in "..." if the text did not fit. */
  private static JComponent ellipsizedText(String text, String tooltip, Font font, Color color,
                                           int x, int y, int width, int height, int maxLines) {
    FontMetrics metrics = new JLabel().getFontMetrics(font);
    List<String> lines = new ArrayList<>();
    String remaining = text.trim();
    while (!remaining.isEmpty() && lines.size() < maxLines) {
      boolean lastLine = lines.size() == maxLines - 1;
      if (lastLine || metrics.stringWidth(remaining) <= width) {
        lines.add(ellipsize(remaining, font, width));
        break;
      }
      int end = remaining.length();
      while (end > 1 && metrics.stringWidth(remaining.substring(0, end)) > width) {
        end--;
      }
      int space = remaining.lastIndexOf(' ', end);
      int cut = space > 0 ? space : end;
      lines.add(remaining.substring(0, cut).trim());
      remaining = remaining.substring(cut).trim();
    }

    JComponent textComponent = new JComponent() {
      @Override
      protected void paintComponent(Graphics graphics) {
        Graphics2D textGraphics = (Graphics2D) graphics.create();
        textGraphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        textGraphics.setFont(font);
        textGraphics.setColor(color);
        FontMetrics lineMetrics = textGraphics.getFontMetrics();
        int lineHeight = lineMetrics.getHeight();
        int baseline = (getHeight() - lines.size() * lineHeight) / 2 + lineMetrics.getAscent();
        for (String line : lines) {
          textGraphics.drawString(line, (getWidth() - lineMetrics.stringWidth(line)) / 2, baseline);
          baseline += lineHeight;
        }
        textGraphics.dispose();
      }
    };
    textComponent.setToolTipText(tooltip);
    textComponent.setBounds(x, y, width, height);
    return textComponent;
  }

  private JPanel createQuestCard(QuestRow quest) {
    JPanel questCard = new JPanel(null) {
      @Override
      protected void paintComponent(Graphics graphics) {
        HomePageStyle.paintRounded(graphics, HomePageStyle.CARD_GREEN, getWidth(), getHeight(), 36);
      }
    };
    questCard.setOpaque(false);
    questCard.setAlignmentX(CENTER_ALIGNMENT);
    Dimension cardSize = new Dimension(378, 98);
    questCard.setMinimumSize(cardSize);
    questCard.setPreferredSize(cardSize);
    questCard.setMaximumSize(cardSize);

    JLabel questNameLabel = HomePageStyle.label("", HomePageStyle.UI_FONT.deriveFont(14f));
    questNameLabel.setText(ellipsize(quest.questName, questNameLabel.getFont(), 354 - 4));
    questNameLabel.setToolTipText(quest.questName);
    questNameLabel.setBounds(12, 12, 354, 39);
    questCard.add(questNameLabel);

    JButton completeQuestButton = HomePageStyle.roundedButton(
        "Complete Quest", HomePageStyle.PAPER, quest.onCompleteQuest);
    JButton cancelQuestButton = HomePageStyle.roundedButton(
        "Cancel Quest", HomePageStyle.PAPER, quest.onCancelQuest);
    int buttonWidth = Math.max(completeQuestButton.getPreferredSize().width,
        cancelQuestButton.getPreferredSize().width);
    int buttonGap = 12;
    int buttonRowX = (cardSize.width - 2 * buttonWidth - buttonGap) / 2;
    completeQuestButton.setBounds(buttonRowX, 64, buttonWidth, 24);
    cancelQuestButton.setBounds(buttonRowX + buttonWidth + buttonGap, 64, buttonWidth, 24);
    questCard.add(completeQuestButton);
    questCard.add(cancelQuestButton);
    return questCard;
  }

  // ----- Recommended quests -------------------------------------------------------------

  private JPanel createRecommendedQuestsSection() {
    JPanel recommendedSection = new JPanel(null);
    recommendedSection.setOpaque(false);

    JLabel recommendedHeading =
        HomePageStyle.label("Recommended for you", HomePageStyle.UI_FONT.deriveFont(24f));
    recommendedHeading.setHorizontalAlignment(SwingConstants.LEFT);
    recommendedHeading.setBounds(14, 0, HomePageStyle.WIDTH - 28, 36);
    recommendedSection.add(recommendedHeading);

    recommendedCardsPanel.setLayout(new BoxLayout(recommendedCardsPanel, BoxLayout.X_AXIS));
    recommendedCardsPanel.setOpaque(false);
    recommendedCardsPanel.addMouseListener(recommendedDragScroller);
    recommendedCardsPanel.addMouseMotionListener(recommendedDragScroller);
    recommendedScrollPane.setBorder(null);
    recommendedScrollPane.setOpaque(false);
    recommendedScrollPane.getViewport().setOpaque(false);
    recommendedScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    recommendedScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
    // The mouse wheel moves the row sideways; Swing's default would scroll vertically.
    recommendedScrollPane.setWheelScrollingEnabled(false);
    recommendedScrollPane.addMouseWheelListener(this::scrollRecommendedWithWheel);
    recommendedScrollPane.setBounds(8, 46, 362, RECOMMENDED_CARD_HEIGHT + 4);
    recommendedSection.add(recommendedScrollPane);

    JButton nextButton = HomePageStyle.paintedButton("See all recommendations",
        HomePageStyle::paintNextArrow, this::openRecommendationsOrScroll);
    nextButton.setBounds(376, 46 + (RECOMMENDED_CARD_HEIGHT - 30) / 2, 30, 30);
    recommendedSection.add(nextButton);
    return recommendedSection;
  }

  private int maxRecommendedScrollX() {
    return Math.max(0, recommendedCardsPanel.getPreferredSize().width
        - recommendedScrollPane.getViewport().getWidth());
  }

  private void setRecommendedScrollX(int scrollX) {
    int clampedScrollX = Math.max(0, Math.min(scrollX, maxRecommendedScrollX()));
    recommendedScrollPane.getViewport().setViewPosition(new Point(clampedScrollX, 0));
  }

  private void scrollRecommendedWithWheel(MouseWheelEvent event) {
    double wheelRotation = event.getPreciseWheelRotation();
    if (wheelRotation == 0) {
      return;
    }
    // Accumulate fractions so small trackpad movements are not lost.
    pendingRecommendedScrollPixels += wheelRotation * RECOMMENDED_WHEEL_PIXELS;
    int wholePixelsToScroll = (int) pendingRecommendedScrollPixels;
    pendingRecommendedScrollPixels -= wholePixelsToScroll;
    setRecommendedScrollX(recommendedScrollPane.getViewport().getViewPosition().x
        + wholePixelsToScroll);
    event.consume();
  }

  /** Arrow button: moves one card to the right, and jumps back to the start from the end. */
  private void scrollRecommendedQuests() {
    int currentX = recommendedScrollPane.getViewport().getViewPosition().x;
    if (currentX >= maxRecommendedScrollX()) {
      setRecommendedScrollX(0);
    } else {
      setRecommendedScrollX(currentX + RECOMMENDED_CARD_WIDTH + RECOMMENDED_CARD_GAP);
    }
  }

  /** Arrow button: opens the recommendations page if one is linked, otherwise scrolls the row. */
  private void openRecommendationsOrScroll() {
    if (onOpenRecommendations != null) {
      onOpenRecommendations.run();
    } else {
      scrollRecommendedQuests();
    }
  }

  /**
   * A text box shown instead of quest cards until the questionnaire has produced recommendations.
   */
  private JPanel createQuestionnairePromptCard() {
    JPanel promptCard = new JPanel(null) {
      @Override
      protected void paintComponent(Graphics graphics) {
        HomePageStyle.paintRounded(graphics, HomePageStyle.RECOMMENDED_CARD, getWidth(),
            getHeight(), 36);
      }
    };
    promptCard.setOpaque(false);
    promptCard.setAlignmentY(TOP_ALIGNMENT);
    Dimension cardSize = new Dimension(RECOMMENDED_PROMPT_WIDTH, RECOMMENDED_CARD_HEIGHT);
    promptCard.setMinimumSize(cardSize);
    promptCard.setPreferredSize(cardSize);
    promptCard.setMaximumSize(cardSize);

    JTextPane promptPane = new JTextPane();
    promptPane.setText(RECOMMENDED_PROMPT);
    StyledDocument promptDocument = promptPane.getStyledDocument();
    SimpleAttributeSet centeredText = new SimpleAttributeSet();
    StyleConstants.setAlignment(centeredText, StyleConstants.ALIGN_CENTER);
    promptDocument.setParagraphAttributes(0, promptDocument.getLength(), centeredText, false);
    promptPane.setFont(HomePageStyle.UI_FONT.deriveFont(15f));
    promptPane.setForeground(HomePageStyle.INK);
    promptPane.setEditable(false);
    promptPane.setFocusable(false);
    promptPane.setOpaque(false);
    promptPane.setBorder(null);
    promptPane.setBounds(24, 30, RECOMMENDED_PROMPT_WIDTH - 48, 48);
    promptCard.add(promptPane);
    return promptCard;
  }

  private JPanel createRecommendedCard(RecommendedQuest quest) {
    JPanel recommendedCard = new JPanel(null) {
      @Override
      protected void paintComponent(Graphics graphics) {
        HomePageStyle.paintRounded(graphics, HomePageStyle.RECOMMENDED_CARD, getWidth(),
            getHeight(), 36);
      }
    };
    recommendedCard.setOpaque(false);
    recommendedCard.setAlignmentY(TOP_ALIGNMENT);
    Dimension cardSize = new Dimension(RECOMMENDED_CARD_WIDTH, RECOMMENDED_CARD_HEIGHT);
    recommendedCard.setMinimumSize(cardSize);
    recommendedCard.setPreferredSize(cardSize);
    recommendedCard.setMaximumSize(cardSize);
    recommendedCard.addMouseListener(recommendedDragScroller);
    recommendedCard.addMouseMotionListener(recommendedDragScroller);

    JComponent questNameText = ellipsizedText(quest.questName.toUpperCase(), quest.questName,
        HomePageStyle.UI_FONT.deriveFont(12f), HomePageStyle.RECOMMENDED_TEXT,
        10, 24, RECOMMENDED_CARD_WIDTH - 20, 42, 2);
    questNameText.addMouseListener(recommendedDragScroller);
    questNameText.addMouseMotionListener(recommendedDragScroller);
    recommendedCard.add(questNameText);

    JButton startQuestButton = HomePageStyle.roundedButton("Start Quest", Color.WHITE,
        quest.onStartQuest == null ? () -> {} : quest.onStartQuest);
    startQuestButton.setBounds((RECOMMENDED_CARD_WIDTH - 88) / 2, RECOMMENDED_CARD_HEIGHT - 26 - 9,
        88, 26);
    recommendedCard.add(startQuestButton);
    return recommendedCard;
  }
}