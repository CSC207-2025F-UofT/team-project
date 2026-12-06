package use_case.recommend;

import entity.SideQuest;
import java.util.List;

/** The side quests and interest tags the Recommend use case can choose from. */
public interface QuestDataAccess {
  /** Returns every side quest in the catalog. */
  List<SideQuest> getAllQuests();

  /** Returns every interest tag used by at least one quest. */
  List<String> getAllTags();   // the view uses this to build the interest checkboxes
}