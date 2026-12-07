
package use_case.recommend;

import entity.SideQuest;
import entity.UserPreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Scores side quests against a user's preferences. */
public class RecommendationEngine {

  private static final double INTEREST_POINTS = 5.0;
  private static final double ACTIVITY_POINTS = 2.0;

  /**
   * Returns the quests that fit the user's time and budget, best match first.
   *
   * <p>Quests score points for matching interests and the activity type; quests with
   * equal scores come out in random order.
   */
  public List<SideQuest> recommend(List<SideQuest> allQuests, UserPreferences prefs) {
    List<ScoredQuest> scored = new ArrayList<>();
    for (SideQuest quest : allQuests) {
      if (isPossible(quest, prefs)) {
        scored.add(new ScoredQuest(quest, score(quest, prefs)));
      }
    }
    Collections.shuffle(scored);   // random order among ties (sort is stable)
    scored.sort((a, b) -> Double.compare(b.score, a.score));

    List<SideQuest> result = new ArrayList<>();
    for (ScoredQuest s : scored) {
      result.add(s.quest);
    }
    return result;
  }

  /** A quest is possible if its time and cost are no bigger than what the user chose. */
  private boolean isPossible(SideQuest quest, UserPreferences prefs) {
    return fits(UserPreferences.TIME_OPTIONS, quest.getExpectedTime(), prefs.getAvailableTime())
        && fits(UserPreferences.BUDGET_OPTIONS, quest.getBudget(), prefs.getBudget());
  }

  /**
   * The options list runs from smallest to largest, so a quest fits when its option
   * comes at or before the user's limit. An unknown option never fits.
   */
  private boolean fits(List<String> options, String questValue, String limit) {
    int questRank = options.indexOf(questValue);
    int limitRank = options.indexOf(limit);
    return questRank >= 0 && limitRank >= 0 && questRank <= limitRank;
  }

  private double score(SideQuest quest, UserPreferences prefs) {
    double points = 0;
    List<String> questInterests = quest.getInterests();
    List<String> userInterests = prefs.getInterests();

    if (!userInterests.isEmpty()) {
      int matches = 0;
      for (String interest : userInterests) {
        if (questInterests.contains(interest)) {
          matches++;
        }
      }
      points += INTEREST_POINTS * matches / userInterests.size();
    }
    if (activityMatches(prefs.getActivityType(), quest.getIsIndoor())) {
      points += ACTIVITY_POINTS;
    }
    return points;
  }

  private boolean activityMatches(String preferred, String actual) {
    return preferred.equals(UserPreferences.EITHER)
        || actual.equals(UserPreferences.EITHER)
        || preferred.equals(actual);
  }

  private static class ScoredQuest {
    final SideQuest quest;
    final double score;

    ScoredQuest(SideQuest quest, double score) {
      this.quest = quest;
      this.score = score;
    }
  }
}
