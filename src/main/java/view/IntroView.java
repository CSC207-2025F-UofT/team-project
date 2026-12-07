package view;

import interface_adapter.intro.IntroState;
import interface_adapter.intro.IntroViewModel;
import interface_adapter.intro.ViewIntroController;
import interface_adapter.new_game.NewGameController;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The intro: Sam, the residence don, explains what the week is about,
 * one short page at a time. The player can go forward and back, or skip
 * it. Opened from New Game, the last page starts the week; opened from
 * How to play, it goes back to the main menu.
 *
 * This view only turns the pages. What is on them comes from the
 * IntroViewModel, and starting the game is the NewGameController's job.
 */
public class IntroView extends JPanel implements PropertyChangeListener {

    /** The don's face is this many pixels wide and high. */
    private static final int FACE_SIZE = 130;

    private final IntroViewModel introViewModel;
    private ViewIntroController viewIntroController;
    private NewGameController newGameController;

    private final JLabel titleLabel = Theme.heading(" ");
    private final JLabel guideLabel = Theme.note(" ");
    private final JLabel pageLabel = Theme.note(" ");
    private final JLabel messageLabel = Theme.note(" ");
    private final SpeakerPanel speakerPanel = new SpeakerPanel(Portraits.DON_ID, FACE_SIZE);
    private final JButton skipButton = Theme.button("Skip intro");
    private final JButton backButton = Theme.button("Back");
    private final JButton nextButton = Theme.primaryButton("Next");

    /** Which page is on screen; 0 is the first. */
    private int page = 0;

    public IntroView(IntroViewModel introViewModel) {
        this.introViewModel = introViewModel;
        introViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, Theme.PADDING));
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.padding(Theme.PADDING * 2));

        speakerPanel.setTextFont(Theme.TEXT_FONT.deriveFont(17f));

        // The page's title with who is talking under it, and "2 of 6" on the right.
        JPanel titles = new JPanel(new BorderLayout(0, 2));
        titles.setOpaque(false);
        titles.add(titleLabel, BorderLayout.NORTH);
        titles.add(guideLabel, BorderLayout.SOUTH);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titles, BorderLayout.WEST);
        top.add(pageLabel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        add(speakerPanel, BorderLayout.CENTER);

        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
        leftButtons.setOpaque(false);
        leftButtons.add(skipButton);
        leftButtons.add(messageLabel);
        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
        rightButtons.setOpaque(false);
        rightButtons.add(backButton);
        rightButtons.add(nextButton);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(leftButtons, BorderLayout.WEST);
        bottom.add(rightButtons, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                page = page - 1;
                showPage();
            }
        });
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                if (onLastPage()) {
                    finish();
                } else {
                    page = page + 1;
                    showPage();
                }
            }
        });
        skipButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                finish();
            }
        });
    }

    /** Given by AppBuilder once the intro use case has been built. */
    public void setViewIntroController(ViewIntroController viewIntroController) {
        this.viewIntroController = viewIntroController;
    }

    /** Given by AppBuilder, so the last page can start the week. */
    public void setNewGameController(NewGameController newGameController) {
        this.newGameController = newGameController;
    }

    public String getViewName() {
        return introViewModel.getViewName();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // A new state means the intro was just opened, so start at the beginning.
        page = 0;
        messageLabel.setText(" ");
        setButtonsEnabled(true);
        showPage();
    }

    private boolean onLastPage() {
        return page >= introViewModel.getState().getPageTexts().size() - 1;
    }

    /** Puts the current page on screen and sets the buttons up for it. */
    private void showPage() {
        IntroState state = introViewModel.getState();
        int pageCount = state.getPageTexts().size();
        if (pageCount == 0) {
            return;
        }

        titleLabel.setText(state.getPageTitles().get(page));
        guideLabel.setText(state.getGuideName());
        pageLabel.setText((page + 1) + " of " + pageCount);
        speakerPanel.setText(state.getPageTexts().get(page));

        backButton.setVisible(page > 0);
        // There is nothing to skip when the player only came to read.
        skipButton.setVisible(state.isBeforeNewGame());
        if (!onLastPage()) {
            nextButton.setText("Next");
        } else if (state.isBeforeNewGame()) {
            nextButton.setText("Start my week");
        } else {
            nextButton.setText("Back to menu");
        }
    }

    /** The player is done reading: start their week, or go back to the menu. */
    private void finish() {
        if (!introViewModel.getState().isBeforeNewGame()) {
            if (viewIntroController != null) {
                viewIntroController.leave();
            }
            return;
        }
        if (newGameController == null) {
            return;
        }

        // Fetching the weather can take a few seconds, so the game starts
        // in the background and the buttons are off until it has.
        setButtonsEnabled(false);
        messageLabel.setText("Checking today's Toronto weather...");
        newGameController.executeInBackground(new Runnable() {
            @Override
            public void run() {
                setButtonsEnabled(true);
                messageLabel.setText(" ");
            }
        });
    }

    private void setButtonsEnabled(boolean enabled) {
        skipButton.setEnabled(enabled);
        backButton.setEnabled(enabled);
        nextButton.setEnabled(enabled);
    }
}
