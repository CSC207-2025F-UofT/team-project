package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;

/**
 * The strip along the top of every in-game screen: the player's face
 * (whose expression follows the stats), the day, today's weather, what
 * the player is thinking, the time left today, the money, and a bar for
 * each of the three stats that can lose the game. It only listens to the
 * HudViewModel, so any use case that changes stats refreshes it without
 * this panel knowing which one ran.
 */
public class StatsPanel extends JPanel implements PropertyChangeListener {

    private static final Color ENERGY_COLOR = new Color(232, 160, 22);
    private static final Color SANITY_COLOR = new Color(126, 94, 214);
    private static final Color ACADEMIC_COLOR = new Color(34, 110, 200);
    /** The pale tint behind the weather, money and time chips. */
    private static final Color CHIP_COLOR = new Color(231, 237, 247);

    /** The player's face is this many pixels wide and high. */
    private static final int FACE_SIZE = 58;

    private final Portrait playerPortrait = new Portrait(Portraits.PLAYER_ID, FACE_SIZE);
    /** One line in the player's own voice, next to the weather. */
    private final JLabel thoughtLabel = Theme.note(" ");
    private final JLabel dayLabel = Theme.heading(" ");
    private final Chip weatherChip = new Chip(" ", CHIP_COLOR, Theme.NAVY);
    private final Chip timeChip = new Chip(" ", CHIP_COLOR, Theme.NAVY);
    private final Chip moneyChip = new Chip(" ", new Color(224, 242, 231), Theme.GOOD);
    private final StatBar energyBar = new StatBar(ENERGY_COLOR);
    private final StatBar sanityBar = new StatBar(SANITY_COLOR);
    private final StatBar academicBar = new StatBar(ACADEMIC_COLOR);

    public StatsPanel(HudViewModel hudViewModel) {
        setLayout(new BorderLayout(14, 0));
        setBackground(Theme.CARD);
        // A line along the bottom only, to set the strip off from the screen below.
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, Theme.PADDING, 10, Theme.PADDING)));

        JPanel today = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        today.setOpaque(false);
        today.add(dayLabel);
        today.add(weatherChip);

        JPanel purse = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        purse.setOpaque(false);
        purse.add(timeChip);
        purse.add(moneyChip);

        thoughtLabel.setFont(Theme.TEXT_FONT.deriveFont(Font.ITALIC));

        // If the window is narrow the thought is the part that gets cut short.
        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        topRow.add(today, BorderLayout.WEST);
        topRow.add(thoughtLabel, BorderLayout.CENTER);
        topRow.add(purse, BorderLayout.EAST);

        JPanel bars = new JPanel(new GridLayout(1, 3, 28, 0));
        bars.setOpaque(false);
        bars.add(makeStat("Energy", energyBar));
        bars.add(makeStat("Sanity", sanityBar));
        bars.add(makeStat("Academic Survival", academicBar));

        // The face on the left, and the two rows of numbers next to it.
        JPanel rows = new JPanel(new BorderLayout(0, 10));
        rows.setOpaque(false);
        rows.add(topRow, BorderLayout.NORTH);
        rows.add(bars, BorderLayout.CENTER);
        add(playerPortrait, BorderLayout.WEST);
        add(rows, BorderLayout.CENTER);

        hudViewModel.addPropertyChangeListener(this);
        show(hudViewModel.getState());
    }

    /** A stat's name with its bar to the right of it. */
    private JPanel makeStat(String name, StatBar bar) {
        JPanel stat = new JPanel(new BorderLayout(10, 0));
        stat.setOpaque(false);
        stat.add(Theme.note(name), BorderLayout.WEST);
        stat.add(bar, BorderLayout.CENTER);
        return stat;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getNewValue() instanceof HudState) {
            show((HudState) evt.getNewValue());
        }
    }

    private void show(HudState state) {
        dayLabel.setText("Day " + state.getDay() + " of " + state.getTotalDays());

        // When the real forecast couldn't be fetched, say so right next to it.
        String notice = state.getWeatherNotice();
        if (notice == null) {
            weatherChip.setText(state.getTodayWeather());
        } else {
            weatherChip.setText(state.getTodayWeather() + " (made up)");
        }
        weatherChip.setToolTipText(notice);

        int blocks = state.getRemainingTimeBlocks();
        if (blocks == 1) {
            timeChip.setText("1 time block left today");
        } else {
            timeChip.setText(blocks + " time blocks left today");
        }
        moneyChip.setText("$" + state.getMoney());

        // The face and the thought say how the numbers feel.
        playerPortrait.setMood(state.getMood());
        thoughtLabel.setText("\u201C" + state.getThought() + "\u201D");

        energyBar.setValue(state.getEnergy());
        sanityBar.setValue(state.getSanity());
        academicBar.setValue(state.getAcademicSurvival());
    }
}
