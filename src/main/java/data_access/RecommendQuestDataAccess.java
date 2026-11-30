
package data_access;

import entity.SideQuest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import use_case.recommend.QuestDataAccess;

/**
 * Gives the Recommend use case its quests and the interest tags for the questionnaire.
 *
 * <p>It wraps any source of quests, so AppBuilder can pass the in-memory samples now and the
 * file-based storage later without this class or the use case changing.
 */
public class RecommendQuestDataAccess implements QuestDataAccess {

    private final Supplier<List<SideQuest>> questSource;

    /**
     * Creates the data access.
     *
     * @param questSource returns all quests, e.g. {@code sampleQuests::getAllQuests}
     */
    public RecommendQuestDataAccess(Supplier<List<SideQuest>> questSource) {
        this.questSource = questSource;
    }

    @Override
    public List<SideQuest> getAllQuests() {
        return questSource.get();
    }

    /**
     * Returns every interest used by any quest, without duplicates, sorted alphabetically.
     * Spellings are kept exactly as stored (the engine matches interests exactly), so
     * "Food" and "food" would be listed as two different tags.
     */
    @Override
    public List<String> getAllTags() {
        Set<String> tags = new TreeSet<>(
                String.CASE_INSENSITIVE_ORDER.thenComparing(Comparator.naturalOrder()));
        for (SideQuest quest : questSource.get()) {
            tags.addAll(quest.getInterests());
        }
        return new ArrayList<>(tags);
    }
}
