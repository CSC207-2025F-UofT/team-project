package data_access;

import entity.Location;
import entity.QuestStatus;
import entity.SideQuest;
import entity.UserQuest;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AvailableQuestsTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 4, 12, 0);

    private SideQuest quest(String id) {
        return new SideQuest("Quest " + id, id, "indoor", "free", "under_10_minutes",
                "Not Started", new Location(43.65, -79.38), List.of("reading"),
                false, SideQuest.DEFAULT_QUEST);
    }

    private UserQuest progress(String username, String questId, QuestStatus status) {
        LocalDateTime completedAt = status == QuestStatus.COMPLETED ? NOW : null;
        LocalDateTime cancelledAt = status == QuestStatus.CANCELLED ? NOW : null;
        return new UserQuest(username, questId, status, NOW.minusHours(1), completedAt, cancelledAt);
    }

    private List<String> ids(List<SideQuest> quests) {
        List<String> ids = new ArrayList<>();
        for (SideQuest quest : quests) {
            ids.add(quest.getId());
        }
        return ids;
    }

    @Test
    void everyQuestIsAvailableWhenTheUserHasNoProgress() {
        AvailableQuests available = new AvailableQuests(
                () -> List.of(quest("1"), quest("2"), quest("3")),
                username -> List.of(),
                () -> "alice");

        assertEquals(List.of("1", "2", "3"), ids(available.get()));
    }

    @Test
    void inProgressQuestsAreHidden() {
        AvailableQuests available = new AvailableQuests(
                () -> List.of(quest("1"), quest("2")),
                username -> List.of(progress("alice", "1", QuestStatus.IN_PROGRESS)),
                () -> "alice");

        assertEquals(List.of("2"), ids(available.get()));
    }

    @Test
    void completedQuestsAreHidden() {
        AvailableQuests available = new AvailableQuests(
                () -> List.of(quest("1"), quest("2")),
                username -> List.of(progress("alice", "2", QuestStatus.COMPLETED)),
                () -> "alice");

        assertEquals(List.of("1"), ids(available.get()));
    }

    @Test
    void cancelledQuestsAreAvailableAgain() {
        AvailableQuests available = new AvailableQuests(
                () -> List.of(quest("1"), quest("2")),
                username -> List.of(progress("alice", "1", QuestStatus.CANCELLED)),
                () -> "alice");

        assertEquals(List.of("1", "2"), ids(available.get()));
    }

    @Test
    void onlyTheCurrentUsersProgressCounts() {
        Map<String, List<UserQuest>> progressByUser = Map.of(
                "alice", List.of(progress("alice", "1", QuestStatus.COMPLETED)),
                "bob", List.of(progress("bob", "2", QuestStatus.IN_PROGRESS)));
        AvailableQuests forBob = new AvailableQuests(
                () -> List.of(quest("1"), quest("2")),
                username -> progressByUser.getOrDefault(username, List.of()),
                () -> "bob");

        assertEquals(List.of("1"), ids(forBob.get()));
    }

    @Test
    void theOrderOfTheQuestsIsKept() {
        AvailableQuests available = new AvailableQuests(
                () -> List.of(quest("3"), quest("1"), quest("2"), quest("4")),
                username -> List.of(progress("alice", "1", QuestStatus.COMPLETED)),
                () -> "alice");

        assertEquals(List.of("3", "2", "4"), ids(available.get()));
    }

    @Test
    void everyQuestHiddenGivesAnEmptyList() {
        AvailableQuests available = new AvailableQuests(
                () -> List.of(quest("1"), quest("2")),
                username -> List.of(
                        progress("alice", "1", QuestStatus.IN_PROGRESS),
                        progress("alice", "2", QuestStatus.COMPLETED)),
                () -> "alice");

        assertTrue(available.get().isEmpty());
    }

    @Test
    void progressIsReadAgainOnEveryCall() {
        List<UserQuest> saved = new ArrayList<>();
        AvailableQuests available = new AvailableQuests(
                () -> List.of(quest("1"), quest("2")),
                username -> saved,
                () -> "alice");

        assertEquals(List.of("1", "2"), ids(available.get()));

        saved.add(progress("alice", "1", QuestStatus.IN_PROGRESS));
        assertEquals(List.of("2"), ids(available.get()));
    }

    @Test
    void theCurrentUsernameIsLookedUpOnEveryCall() {
        String[] loggedIn = {"alice"};
        Map<String, List<UserQuest>> progressByUser = Map.of(
                "alice", List.of(progress("alice", "1", QuestStatus.COMPLETED)),
                "bob", List.of());
        AvailableQuests available = new AvailableQuests(
                () -> List.of(quest("1"), quest("2")),
                username -> progressByUser.getOrDefault(username, List.of()),
                () -> loggedIn[0]);

        assertEquals(List.of("2"), ids(available.get()));

        loggedIn[0] = "bob";
        assertEquals(List.of("1", "2"), ids(available.get()));
    }
}