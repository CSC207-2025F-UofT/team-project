package view;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;

public final class GambleRulesetView extends JPanel {
    public static final String VIEW_NAME = "gamble ruleset";

    public GambleRulesetView(Runnable backAction) {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(new JLabel("Ruleset", SwingConstants.CENTER), BorderLayout.NORTH);
        JTextArea rules = new JTextArea(
                "GAMBLE WITH COINS\n\n"
                + "Use reward coins earned in the app, the same coins used in the Pet Item Shop. "
                + "Gambling does not change your money balance, budget, or financial transaction history.\n\n"
                + "BETTING\n"
                + "Bet a whole number from 1 to 7 coins. You must have enough coins for the initial bet. "
                + "The stake is paid for each round. There is no daily limit on rounds.\n\n"
                + "WINNING PAYOUTS (total returned, including the stake)\n"
                + "Coin flip: guess Heads or Tails. Correct guess pays 2 times your bet.\n"
                + "Dice, one face: guess 1 to 6. Correct guess pays 6 times your bet.\n"
                + "Dice, two faces: choose two different faces. Either face pays 3 times your bet.\n"
                + "Cards, exact card: choose a rank and suit. Correct guess pays 52 times your bet.\n"
                + "Cards, rank: choose Ace through King. Correct guess pays 13 times your bet.\n"
                + "Cards, suit: choose Spades, Hearts, Diamonds, or Clubs. Correct guess pays 4 times your bet.\n\n"
                + "Example: bet 7 coins on two die faces. A win returns 21 coins, so your net gain is 14. "
                + "An ordinary loss returns nothing, so your net change is -7.\n\n"
                + "JOKERS AND CARD DRAWS\n"
                + "Each round draws from a freshly shuffled full deck of 52 ordinary cards plus 2 jokers. "
                + "You cannot guess a joker. Either joker loses the initial bet and deducts another bet, "
                + "but the coin balance never goes below zero.\n"
                + "Example: with 10 coins, a bet of 7 followed by a joker leaves 0 coins: "
                + "7 for the stake and the remaining 3 as the extra deduction.\n\n"
                + "Coin flips and dice have zero expected net gain with these payouts. "
                + "Cards intentionally have a negative expected net gain: the deck contains jokers, "
                + "but ordinary-card payouts remain 52, 13, and 4 times the bet, with an extra joker penalty.\n\n"
                + "RESULTS AND SAVING\n"
                + "The final coin balance is saved in one update after each completed round. "
                + "If a card draw or saving fails, that round does not change your coins. "
                + "If only the picture fails to load, the card name and result still count; no card is redrawn.");
        rules.setEditable(false);
        rules.setLineWrap(true);
        rules.setWrapStyleWord(true);
        rules.setFont(UIManager.getFont("Label.font"));
        rules.setCaretPosition(0);
        rules.getAccessibleContext().setAccessibleName("Gamble with Coins rules");
        add(new JScrollPane(rules), BorderLayout.CENTER);
        JButton back = new JButton("Back");
        back.addActionListener(event -> backAction.run());
        JPanel footer = new JPanel();
        footer.add(back);
        add(footer, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(700, 590));
    }
}
