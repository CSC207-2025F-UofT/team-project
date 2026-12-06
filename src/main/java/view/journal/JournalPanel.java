package view.journal;

import entity.SideQuest;
import interface_adapter.journal.JournalEntryController;
import interface_adapter.journal.JournalEntryForm;
import java.awt.CardLayout;
import java.io.IOException;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Coordinates the journal list and entry screens inside the main window. */
public final class JournalPanel extends JPanel {
  private final CardLayout screens = new CardLayout();
  private final Supplier<List<SideQuest>> questSource;
  private final Function<SideQuest, String> questStatus;
  private final Supplier<String> journalOwner;
  private final Function<String, JournalEntryController> journalControllerFactory;
  private final JournalView journalView;
  private JournalView.Tab selectedTab = JournalView.Tab.COMPLETED;
  private JournalEntryView entryView;

  /** Builds the journal, which switches between the quest list and one entry. */
  public JournalPanel(Supplier<List<SideQuest>> questSource,
      Function<SideQuest, String> questStatus, Supplier<String> journalOwner,
      Function<String, JournalEntryController> journalControllerFactory,
      Runnable returnToPreviousPage) {
    this.questSource = questSource;
    this.questStatus = questStatus;
    this.journalOwner = journalOwner;
    this.journalControllerFactory = journalControllerFactory;
    journalView = new JournalView(returnToPreviousPage, this::showQuests);
    setLayout(screens);
    add(journalView, "list");
  }

  /** Shows the quest list for the selected tab, reloading the quests first. */
  public void showJournal() {
    if (entryView != null) {
      closeEntry();
    }
    showQuests(selectedTab);
    screens.show(this, "list");
  }

  private void showQuests(JournalView.Tab tab) {
    selectedTab = tab;
    journalView.showQuests(questSource.get().stream()
        .filter(quest -> tab.matchesStatus(questStatus.apply(quest)))
        .map(quest -> new JournalView.QuestRow(quest.getName(), () -> openEntry(quest)))
        .collect(Collectors.toList()));
  }

  private void openEntry(SideQuest quest) {
    try {
      String owner = journalOwner.get();
      if (owner == null) {
        throw new IOException("Sign in to open a journal entry.");
      }
      JournalEntryController controller = journalControllerFactory.apply(owner);
      String questId = quest.getId();
      entryView = new JournalEntryView(quest.getName(), controller.load(questId),
          contents -> saveEntry(owner, controller, questId, contents),
          this::closeEntry, controller);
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

  private boolean saveEntry(String owner, JournalEntryController controller, String questId,
      JournalEntryForm contents) {
    try {
      if (!owner.equals(journalOwner.get())) {
        throw new IOException("Sign back in to the account that opened this entry.");
      }
      controller.save(questId, contents);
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
