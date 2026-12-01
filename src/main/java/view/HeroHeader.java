package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * The big centred introduction at the top of a landing-style screen: a small pill badge, a very
 * large title and a short line under it, like the hero section of a travel website.
 */
public class HeroHeader extends JPanel {

  private static final int BADGE_ARC = 36;
  private static final int BADGE_ICON = 16;
  private static final int BADGE_GAP = 8;
  private static final float TITLE_SIZE = 40f;
  private static final float SUBTITLE_SIZE = 16f;
  private static final float BADGE_SIZE = 13f;
  private static final int GAP = 14;
  private static final int WHITE_ALPHA = 170;

  private final JLabel title = new JLabel("", SwingConstants.CENTER);
  private final JLabel subtitle = new JLabel("", SwingConstants.CENTER);

  /**
   * Creates the header.
   *
   * @param badge the text of the small pill above the title
   * @param titleText the big title
   * @param subtitleText the line under the title
   */
  public HeroHeader(String badge, String titleText, String subtitleText) {
    setOpaque(false);
    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

    final JPanel pill =
        new RoundedPanel(
            new FlowLayout(FlowLayout.CENTER, BADGE_GAP, 4),
            BADGE_ARC,
            new Color(255, 255, 255, WHITE_ALPHA),
            Theme.CARD,
            1);
    final JLabel badgeLabel = new JLabel(badge, new PlaneIcon(BADGE_ICON, Theme.MINT_DARK),
        SwingConstants.LEFT);
    badgeLabel.setIconTextGap(BADGE_GAP);
    badgeLabel.setForeground(Theme.INK);
    badgeLabel.setFont(badgeLabel.getFont().deriveFont(BADGE_SIZE));
    pill.add(badgeLabel);
    final JPanel pillHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    pillHolder.setOpaque(false);
    pillHolder.add(pill);
    pillHolder.setAlignmentX(Component.CENTER_ALIGNMENT);
    pillHolder.setMaximumSize(new Dimension(Integer.MAX_VALUE, pill.getPreferredSize().height));

    title.setFont(title.getFont().deriveFont(Font.BOLD, TITLE_SIZE));
    title.setForeground(Theme.INK);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    subtitle.setFont(subtitle.getFont().deriveFont(SUBTITLE_SIZE));
    subtitle.setForeground(Theme.SKY_DARK);
    subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
    setTitle(titleText);
    setSubtitle(subtitleText);

    add(pillHolder);
    add(Box.createVerticalStrut(GAP));
    add(title);
    add(Box.createVerticalStrut(GAP / 2));
    add(subtitle);
    setBorder(BorderFactory.createEmptyBorder(0, 0, GAP, 0));
  }

  /**
   * Changes the big title.
   *
   * @param text the new title
   */
  public void setTitle(String text) {
    title.setText(text);
  }

  /**
   * Changes the line under the title.
   *
   * @param text the new line
   */
  public void setSubtitle(String text) {
    subtitle.setText(text);
  }
}
