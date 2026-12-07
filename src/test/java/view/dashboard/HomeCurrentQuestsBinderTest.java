package view.dashboard;

import interface_adapter.cancel_quest.CancelQuestController;
import interface_adapter.cancel_quest.CancelQuestPresenter;
import interface_adapter.complete_quest.CompleteQuestController;
import interface_adapter.complete_quest.CompleteQuestPresenter;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.view_dashboard.ViewDashboardController;
import interface_adapter.view_dashboard.ViewDashboardPresenter;
import interface_adapter.view_profile.ViewProfilePresenter;
import interface_adapter.view_profile.ViewProfileViewModel;
import data_access.FileUserDataAccessObject;
import data_access.InMemoryUserQuestDataAccessObject;
import entity.User;
import entity.UserQuest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.cancel_quest.CancelQuestInteractor;
import use_case.complete_quest.CompleteQuestInteractor;
import use_case.support.FakeSideQuestDataAccess;
import use_case.support.TestClock;
import use_case.view_dashboard.ViewDashboardInteractor;
import use_case.view_profile.ViewProfileInteractor;
import view.homepage.HomePageView;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the homepage's current quests against the real use cases, with fake dialogs. */
class HomeCurrentQuestsBinderTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 29, 12, 0);

    private final List<String> shown = new ArrayList<>();
    private final List<String> journalOpened = new ArrayList<>();
    private boolean answerYes = true;
    private InMemoryUserQuestDataAccessObject progress;
    private HomePageView home;
    private HomeCurrentQuestsBinder binder;
    @TempDir
    private Path directory;
    private Path usersFile;

    @BeforeEach
    void setUp() throws Exception {
        progress = new InMemoryUserQuestDataAccessObject();
        progress.saveUserQuest(new UserQuest("daniel", "1", NOW.minusHours(1)));
        progress.saveUserQuest(new UserQuest("daniel", "2", NOW.minusMinutes(2)));
        FakeSideQuestDataAccess quests = new FakeSideQuestDataAccess();
        quests.add("1", FakeSideQuestDataAccess.quest("Read in Queen's Park", 40));
        quests.add("2", FakeSideQuestDataAccess.quest("Sketch at the ROM", 40));
        usersFile = directory.resolve("users.csv");
        FileUserDataAccessObject users = new FileUserDataAccessObject(usersFile.toString());
        users.saveUser(new User("daniel", "pw"));
        users.setCurrentUsername("daniel");

        DashboardViewModel viewModel = new DashboardViewModel();
        SwingUtilities.invokeAndWait(() -> home = new HomePageView());
        binder = new HomeCurrentQuestsBinder(home, viewModel,
                new ViewDashboardController(new ViewDashboardInteractor(progress, quests,
                        new ViewDashboardPresenter(viewModel)), () -> "daniel"),
                new CompleteQuestController(new CompleteQuestInteractor(progress, quests, users,
                        new CompleteQuestPresenter(viewModel), TestClock.at(NOW)), () -> "daniel"),
                new CancelQuestController(new CancelQuestInteractor(progress,
                        new CancelQuestPresenter(viewModel), TestClock.at(NOW)), () -> "daniel"));
        binder.setDialogs(new HomeCurrentQuestsBinder.Dialogs() {
            @Override
            public void show(String message, boolean error) {
                shown.add((error ? "error: " : "") + message);
            }

            @Override
            public boolean confirm(String question) {
                shown.add("asked: " + question);
                return answerYes;
            }
        });
        binder.setOpenJournalAction(journalOpened::add);
        ViewProfileViewModel profile = new ViewProfileViewModel();
        profile.addPropertyChangeListener(event -> home.showUserProfile(profile.getState().getUsername(),
                profile.getState().getLevel(), profile.getState().getExpIntoLevel(),
                profile.getState().getExpPerLevel()));
        ViewProfileInteractor viewProfile =
                new ViewProfileInteractor(users, new ViewProfilePresenter(profile));
        binder.setOnQuestCompleted(viewProfile::execute);
        SwingUtilities.invokeAndWait(viewProfile::execute);
        binder.refresh();
        flush();
    }

    @Test
    void showsTheUsersRealQuests() {
        assertNotNull(findLabel(home, "Read in Queen's Park"));
        assertNotNull(findLabel(home, "Sketch at the ROM"));
    }

    @Test
    void completeButtonCompletesThenOffersJournal() throws Exception {
        click("Read in Queen's Park", "Complete Quest");

        assertEquals(entity.QuestStatus.COMPLETED, progress.getUserQuest("daniel", "1").getStatus());
        assertEquals("Quest complete! +40 EXP", shown.get(0));
        assertTrue(shown.get(1).startsWith("asked: Nice work!"));
        assertEquals(List.of("1"), journalOpened);
        assertNull(findLabel(home, "Read in Queen's Park"));   // left the current quests
        assertNotNull(findLabel(home, "40/300 XP"));
        assertEquals(40, new FileUserDataAccessObject(usersFile.toString()).get("daniel").getExp());
    }

    @Test
    void completingTooSoonShowsError() throws Exception {
        click("Sketch at the ROM", "Complete Quest");

        assertEquals(List.of("error: Too soon! Wait 8 more minutes before completing."), shown);
        assertTrue(progress.getUserQuest("daniel", "2").isInProgress());
        assertNotNull(findLabel(home, "0/300 XP"));
    }

    @Test
    void cancelAsksFirst() throws Exception {
        answerYes = false;
        click("Sketch at the ROM", "Cancel Quest");
        assertTrue(progress.getUserQuest("daniel", "2").isInProgress());

        answerYes = true;
        shown.clear();
        click("Sketch at the ROM", "Cancel Quest");
        assertEquals(entity.QuestStatus.CANCELLED, progress.getUserQuest("daniel", "2").getStatus());
        assertEquals("Quest cancelled. No EXP this time.", shown.get(1));
    }

    private void click(String questName, String buttonText) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JLabel label = findLabel(home, questName);
            assertNotNull(label, "no card for " + questName);
            for (Component sibling : label.getParent().getComponents()) {
                if (sibling instanceof JButton && buttonText.equals(((JButton) sibling).getText())) {
                    ((JButton) sibling).doClick();
                    return;
                }
            }
            fail("no " + buttonText + " button for " + questName);
        });
        flush();
    }

    /** Lets the dialogs queued with invokeLater run. */
    private static void flush() throws Exception {
        SwingUtilities.invokeAndWait(() -> { });
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static JLabel findLabel(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel && text.equals(((JLabel) child).getText())) {
                return (JLabel) child;
            }
            if (child instanceof Container) {
                JLabel found = findLabel((Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
