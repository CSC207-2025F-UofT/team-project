package data_access;

import entity.QuestStatus;
import entity.SideQuest;
import entity.UserQuest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

/** All quests except the ones this user has in progress or has completed. */
public class AvailableQuests implements Supplier<List<SideQuest>> {

    private final Supplier<List<SideQuest>> allQuests;
    private final Function<String, List<UserQuest>> progressOf;
    private final Supplier<String> currentUsername;

    public AvailableQuests(Supplier<List<SideQuest>> allQuests,
                           Function<String, List<UserQuest>> progressOf,
                           Supplier<String> currentUsername) {
        this.allQuests = allQuests;
        this.progressOf = progressOf;
        this.currentUsername = currentUsername;
    }

    @Override
    public List<SideQuest> get() {
        Set<String> unavailable = new HashSet<>();
        for (UserQuest progress : progressOf.apply(currentUsername.get())) {
            if (progress.getStatus() != QuestStatus.CANCELLED) {
                unavailable.add(progress.getQuestId());
            }
        }
        List<SideQuest> available = new ArrayList<>();
        for (SideQuest quest : allQuests.get()) {
            if (!unavailable.contains(quest.getId())) {
                available.add(quest);
            }
        }
        return available;
    }
}