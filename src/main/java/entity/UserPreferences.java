package entity;

import java.util.ArrayList;
import java.util.List;

/** The answers a user gave in the questionnaire, used to rank recommended quests. */
public class UserPreferences {

  public static final int MAX_INTERESTS = 10;

  // Activity type
  public static final String INDOOR = "indoor";
  public static final String OUTDOOR = "outdoor";
  public static final String EITHER = "either";

  // Available time (same codes as SideQuest.getExpectedTime())
  public static final String TIME_UNDER_10 = "under_10_minutes";
  public static final String TIME_UNDER_30 = "under_30_minutes";
  public static final String TIME_UNDER_HOUR = "under_60_minutes";
  public static final String TIME_OVER_HOUR = "over_60_minutes";

  // Budget (same codes as SideQuest.getBudget())
  public static final String BUDGET_FREE = "free";
  public static final String BUDGET_UNDER_20 = "less_than_twenty";
  public static final String BUDGET_UNDER_50 = "less_than_fifty";
  public static final String BUDGET_OVER_50 = "over_fifty";

  // Lists of valid options, in display order (handy for combo boxes and validation).
  // IMPORTANT: TIME_OPTIONS and BUDGET_OPTIONS must stay ordered from smallest to largest,
  // because RecommendationEngine uses the position in the list to compare them.
  public static final List<String> ACTIVITY_OPTIONS = List.of(INDOOR, OUTDOOR, EITHER);
  public static final List<String> TIME_OPTIONS =
      List.of(TIME_UNDER_10, TIME_UNDER_30, TIME_UNDER_HOUR, TIME_OVER_HOUR);
  public static final List<String> BUDGET_OPTIONS =
      List.of(BUDGET_FREE, BUDGET_UNDER_20, BUDGET_UNDER_50, BUDGET_OVER_50);

  private List<String> interests = new ArrayList<>();
  private String activityType;
  private String availableTime;
  private String budget;

  public String getActivityType() {
    return activityType;
  }

  public String getAvailableTime() {
    return availableTime;
  }

  public String getBudget() {
    return budget;
  }

  public List<String> getInterests() {
    return List.copyOf(interests);
  }

  public void setActivityType(String activityType) {
    this.activityType = activityType;
  }

  public void setAvailableTime(String availableTime) {
    this.availableTime = availableTime;
  }

  public void setBudget(String budget) {
    this.budget = budget;
  }

  /**
   * Replaces the user's interests with a copy of the given list.
   *
   * @throws IllegalArgumentException if more than MAX_INTERESTS interests are given
   */
  public void setInterests(List<String> interests) {
    if (interests.size() > MAX_INTERESTS) {
      throw new IllegalArgumentException(
          "At most " + MAX_INTERESTS + " interests allowed, got " + interests.size());
    }
    this.interests = new ArrayList<>(interests);
  }
}