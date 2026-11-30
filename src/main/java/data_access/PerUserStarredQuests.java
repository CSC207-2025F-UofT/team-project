package data_access;

import entity.SideQuest;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

/**
 * Gives the quest list with each quest's "starred" flag set for the logged-in
 * user, instead of the shared flag stored in the quest CSV.
 *
 * Pages that already show hearts from SideQuest.isStarred() (like the
 * recommendations) get per-user stars just by reading from this source, with
 * no change to their own code.
 */
public class PerUserStarredQuests implements Supplier<List<SideQuest>> {

    private final Supplier<List<SideQuest>> quests;
    private final BiPredicate<String, String> isStarred;
    private final Supplier<String> currentUsername;

    /**
     * Creates the source.
     *
     * @param quests          where the quests come from, e.g. the side quest CSV
     * @param isStarred       answers "has this user (first) starred this quest id (second)?"
     * @param currentUsername gives the logged-in user's name
     */
    public PerUserStarredQuests(Supplier<List<SideQuest>> quests, BiPredicate<String, String> isStarred,
                                Supplier<String> currentUsername) {
        this.quests = quests;
        this.isStarred = isStarred;
        this.currentUsername = currentUsername;
    }

    @Override
    public List<SideQuest> get() {
        String username = currentUsername.get();
        List<SideQuest> result = new ArrayList<>();
        for (SideQuest quest : quests.get()) {
            boolean starred = isStarred.test(username, quest.getId());
            result.add(new SideQuest(quest.getName(), quest.getId(), quest.getIsIndoor(), quest.getBudget(),
                    quest.getExpectedTime(), quest.getProgressLevel(), quest.getLocation(), quest.getInterests(),
                    starred, quest.getQuestType()));
        }
        return result;
    }
}
