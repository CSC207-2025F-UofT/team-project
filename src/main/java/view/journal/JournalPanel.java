package view.journal;

import data_access.JournalEntryStorage;
import entity.SideQuest;
import java.awt.CardLayout;
import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Coordinates the journal list and entry screens inside the main window. */
public final class JournalPanel extends JPanel {
    private final CardLayout screens = new CardLayout();
    private final Supplier<List<SideQuest>> questSource;
    private final JournalEntryStorage entryStorage;
    private final JournalView journalView;
    private JournalView.Tab selectedTab = JournalView.Tab.COMPLETED;
    private JournalEntryView entryView;

    public JournalPanel(Supplier<List<SideQuest>> questSource, JournalEntryStorage entryStorage,
                        Runnable returnToPreviousPage) {
        this.questSource = questSource;
        this.entryStorage = entryStorage;
        journalView = new JournalView(returnToPreviousPage, this::showQuests);
        setLayout(screens);
        add(journalView, "list");
    }

    public void showJournal() {
        showQuests(selectedTab);
        screens.show(this, "list");
    }

    private void showQuests(JournalView.Tab tab) {
        selectedTab = tab;
        journalView.showQuests(questSource.get().stream()
                .filter(quest -> tab.matchesStatus(quest.getProgressLevel()))
                .map(quest -> new JournalView.QuestRow(quest.getName(), () -> openEntry(quest)))
                .collect(Collectors.toList()));
    }

    private void openEntry(SideQuest quest) {
        try {
            entryView = new JournalEntryView(quest.getName(), entryStorage.load(quest.getId()),
                    contents -> saveEntry(quest.getId(), contents), this::closeEntry);
            add(entryView, "entry");
            screens.show(this, "entry");
        } catch (IOException exception) {
            showError("Couldn't open this journal entry.", exception);
        }
    }

    private void closeEntry() {
        screens.show(this, "list");
        remove(entryView);
        entryView = null;
    }

    private boolean saveEntry(String questId, JournalEntryView.Contents contents) {
        try {
            entryStorage.save(questId, contents);
            return true;
        } catch (IOException exception) {
            showError("Couldn't save this journal entry.", exception);
            return false;
        }
    }

    private void showError(String message, IOException exception) {
        JOptionPane.showMessageDialog(this, message + "\n" + exception.getMessage(),
                "Journal", JOptionPane.ERROR_MESSAGE);
    }
}
