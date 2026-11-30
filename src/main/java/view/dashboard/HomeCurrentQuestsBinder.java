package view.dashboard;

import interface_adapter.cancel_quest.CancelQuestController;
import interface_adapter.complete_quest.CompleteQuestController;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.view_dashboard.ViewDashboardController;
import view.homepage.HomePageView;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fills the homepage's "Current Quests" list with the logged-in user's real
 * in-progress quests, and makes each card's buttons run the use cases:
 * "Complete Quest" (Use Case 2.2) and "Cancel Quest" (Use Case 2.3).
 *
 * It only calls the homepage's public showCurrentQuests method, so the
 * homepage view itself doesn't change. Results ("+40 EXP", "Too soon!") are
 * shown in a dialog, then the list reloads.
 */
public final class HomeCurrentQuestsBinder implements PropertyChangeListener {

    /** How messages and questions reach the user. Swappable so tests don't open real dialogs. */
    public interface Dialogs {

        /** Shows a message; error messages get a warning icon. */
        void show(String message, boolean error);

        /** Asks a yes/no question; true means yes. */
        boolean confirm(String question);
    }

    private final HomePageView homePage;
    private final ViewDashboardController viewDashboardController;
    private final CompleteQuestController completeQuestController;
    private final CancelQuestController cancelQuestController;
    private Consumer<String> openJournal = questId -> { };
    private Dialogs dialogs;

    /**
     * Connects the homepage to the dashboard use cases.
     *
     * @param homePage                the homepage whose current quests to fill
     * @param viewModel               the dashboard state, updated by the presenters
     * @param viewDashboardController loads the user's quests
     * @param completeQuestController completes a quest
     * @param cancelQuestController   cancels a quest
     */
    public HomeCurrentQuestsBinder(HomePageView homePage, DashboardViewModel viewModel,
                                   ViewDashboardController viewDashboardController,
                                   CompleteQuestController completeQuestController,
                                   CancelQuestController cancelQuestController) {
        this.homePage = homePage;
        this.viewDashboardController = viewDashboardController;
        this.completeQuestController = completeQuestController;
        this.cancelQuestController = cancelQuestController;
        this.dialogs = new SwingDialogs(homePage);
        viewModel.addPropertyChangeListener(this);
    }

    /** Reloads the user's quests. Call whenever the homepage is shown or a quest was started. */
    public void refresh() {
        viewDashboardController.execute();
    }

    /**
     * Sets what happens when the user agrees to journal a quest they just completed.
     *
     * @param openJournal called with the completed quest's id
     */
    public void setOpenJournalAction(Consumer<String> openJournal) {
        this.openJournal = openJournal;
    }

    /**
     * Replaces how messages are shown, e.g. with a fake in tests.
     *
     * @param dialogs the replacement
     */
    public void setDialogs(Dialogs dialogs) {
        this.dialogs = dialogs;
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        DashboardState state = (DashboardState) event.getNewValue();
        homePage.showCurrentQuests(rows(state.getInProgress()));

        // Each message is shown once, then cleared so a later reload doesn't repeat it.
        String error = state.getErrorMessage();
        String message = state.getMessage();
        String journalQuestId = state.getJournalPromptQuestId();
        state.setErrorMessage(null);
        state.setMessage(null);
        state.setJournalPromptQuestId(null);
        if (error != null) {
            SwingUtilities.invokeLater(() -> dialogs.show(error, true));
        } else if (message != null) {
            SwingUtilities.invokeLater(() -> dialogs.show(message, false));
        }
        if (journalQuestId != null) {
            SwingUtilities.invokeLater(() -> {
                if (dialogs.confirm("Nice work! Would you like to write a journal entry for this quest?")) {
                    openJournal.accept(journalQuestId);
                }
            });
        }
    }

    private List<HomePageView.QuestRow> rows(List<DashboardState.QuestCard> cards) {
        List<HomePageView.QuestRow> rows = new ArrayList<>();
        for (DashboardState.QuestCard card : cards) {
            rows.add(new HomePageView.QuestRow(card.getName(),
                    () -> {
                        completeQuestController.execute(card.getQuestId());
                        refresh();
                    },
                    () -> {
                        if (dialogs.confirm("Cancel \"" + card.getName() + "\"? You won't get EXP for it.")) {
                            cancelQuestController.execute(card.getQuestId());
                            refresh();
                        }
                    }));
        }
        return rows;
    }

    /** Real dialogs, centred on the homepage. */
    private static final class SwingDialogs implements Dialogs {
        private final HomePageView parent;

        SwingDialogs(HomePageView parent) {
            this.parent = parent;
        }

        @Override
        public void show(String message, boolean error) {
            JOptionPane.showMessageDialog(parent, message, error ? "Can't do that yet" : "Linked Out",
                    error ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
        }

        @Override
        public boolean confirm(String question) {
            return JOptionPane.showConfirmDialog(parent, question, "Linked Out", JOptionPane.YES_NO_OPTION)
                    == JOptionPane.YES_OPTION;
        }
    }
}
