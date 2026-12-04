package use_case.recommend;

import entity.SideQuest;
import java.util.List;

/** The recommended quests, best match first. */
public class RecommendOutputData {
  private final List<SideQuest> rankedQuests;   // best match first

  /** Creates the result from quests that are already ranked. */
  public RecommendOutputData(List<SideQuest> rankedQuests) {
    this.rankedQuests = List.copyOf(rankedQuests);
  }

  public List<SideQuest> getRankedQuests() {
    return rankedQuests;
  }
}