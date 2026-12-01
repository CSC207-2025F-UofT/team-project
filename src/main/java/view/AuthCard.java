package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The page for the log in and sign up screens: a big centred title with a badge on the soft
 * background, and under it one white rounded card in the middle of the window. The card holds the
 * labelled fields stacked in a single column, one big main button and smaller secondary buttons
 * under it. This follows the usual layout of the log in pages of websites.
 */
public class AuthCard extends JPanel {

  private static final int CARD_WIDTH = 480;
  private static final int CARD_ARC = 28;
  private static final int CARD_PADDING = 32;
  private static final int FIELD_HEIGHT = 40;
  private static final int GAP = 12;
  private static final String BADGE = "Plan together. Budget smarter.";
  private static final float LABEL_SIZE = 13f;

  private final JPanel card = new JPanel();

  /**
   * Creates the page with its heading.
   *
   * @param heading the big title of the card
   * @param subtitle a short line under the title
   */
  public AuthCard(String heading, String subtitle) {
    setOpaque(false);
    setLayout(new GridBagLayout());

    final JPanel shape =
        new RoundedPanel(new BorderLayout(), CARD_ARC, Theme.CARD, Theme.MIST, 1) {
          @Override
          public Dimension getPreferredSize() {
            return new Dimension(CARD_WIDTH, super.getPreferredSize().height);
          }
        };
    shape.setBorder(
        BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));

    card.setOpaque(false);
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    shape.add(card, BorderLayout.CENTER);

    final GridBagConstraints at = new GridBagConstraints();
    at.gridx = 0;
    at.gridy = 0;
    at.insets = new Insets(0, 0, GAP * 2, 0);
    add(new HeroHeader(BADGE, heading, subtitle), at);
    at.gridy = 1;
    at.insets = new Insets(0, 0, 0, 0);
    add(shape, at);
  }

  /**
   * Adds a field with its label above it.
   *
   * @param label the text above the field
   * @param field the field
   */
  public void addField(String label, JTextField field) {
    final JLabel text = new JLabel(label);
    text.setFont(text.getFont().deriveFont(Font.BOLD, LABEL_SIZE));
    text.setAlignmentX(Component.LEFT_ALIGNMENT);
    field.setAlignmentX(Component.LEFT_ALIGNMENT);
    field.setPreferredSize(new Dimension(CARD_WIDTH, FIELD_HEIGHT));
    field.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT));
    card.add(text);
    card.add(Box.createVerticalStrut(GAP / 3));
    card.add(field);
    card.add(Box.createVerticalStrut(GAP));
  }

  /**
   * Adds a message under the fields, such as an error.
   *
   * @param message the label that shows the message
   */
  public void addMessage(JLabel message) {
    message.setForeground(Theme.ERROR);
    message.setAlignmentX(Component.LEFT_ALIGNMENT);
    card.add(message);
    card.add(Box.createVerticalStrut(GAP / 2));
  }

  /**
   * Adds the main button, as wide as the card.
   *
   * @param button the main button
   */
  public void addPrimary(JButton button) {
    Theme.accent(button);
    button.setAlignmentX(Component.LEFT_ALIGNMENT);
    button.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT + 4));
    card.add(Box.createVerticalStrut(GAP / 2));
    card.add(button);
    card.add(Box.createVerticalStrut(GAP));
  }

  /**
   * Adds smaller buttons side by side under the main button.
   *
   * @param buttons the secondary buttons
   */
  public void addSecondary(JButton... buttons) {
    final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, GAP, 0));
    row.setOpaque(false);
    row.setAlignmentX(Component.LEFT_ALIGNMENT);
    for (JButton button : buttons) {
      Theme.secondary(button);
      row.add(button);
    }
    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT + 4));
    card.add(row);
  }
}
