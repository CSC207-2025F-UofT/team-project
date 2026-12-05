package use_case.vote;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import use_case.idea_ranking.RankedIdea;

/**
 * What the group's votes add up to for one day: the cost of the ideas that have votes, how that
 * compares with the trip's daily budget, and which idea is the group's favourite.
 */
public class DayPlan {

  private final double plannedCost;
  private final double dailyBudget;
  private final List<String> favouriteIdeaIds;

  /**
   * Creates a day plan.
   *
   * @param plannedCost the estimated cost of every idea with at least one vote
   * @param dailyBudget the trip's daily budget
   * @param favouriteIdeaIds the ids of the ideas with the most votes, empty if no idea has a vote
   */
  public DayPlan(double plannedCost, double dailyBudget, List<String> favouriteIdeaIds) {
    this.plannedCost = plannedCost;
    this.dailyBudget = dailyBudget;
    this.favouriteIdeaIds = new ArrayList<>(favouriteIdeaIds);
  }

  /**
   * Works out the plan for a day from its ranked ideas.
   *
   * @param ranked the day's ideas, best ranked first
   * @param dailyBudget the trip's daily budget
   * @return the day's plan
   */
  public static DayPlan from(List<RankedIdea> ranked, double dailyBudget) {
    double planned = 0;
    for (RankedIdea idea : ranked) {
      if (idea.getVoteCount() > 0) {
        planned += idea.getEstimatedCost();
      }
    }
    final List<String> favourites = new ArrayList<>();
    if (!ranked.isEmpty() && ranked.get(0).getVoteCount() > 0) {
      final int topVotes = ranked.get(0).getVoteCount();
      for (RankedIdea idea : ranked) {
        if (idea.getVoteCount() == topVotes) {
          favourites.add(idea.getId());
        }
      }
    }
    return new DayPlan(planned, dailyBudget, favourites);
  }

  public double getPlannedCost() {
    return plannedCost;
  }

  public double getDailyBudget() {
    return dailyBudget;
  }

  /**
   * Returns the favourite ideas: the ones with the most votes. There is more than one when they
   * are tied.
   *
   * @return the ids of the ideas with the most votes, empty if no idea has a vote
   */
  public List<String> getFavouriteIdeaIds() {
    return Collections.unmodifiableList(favouriteIdeaIds);
  }

  /**
   * Tells whether the voted ideas cost more than the daily budget.
   *
   * @return true if the planned cost is above the daily budget
   */
  public boolean isOverBudget() {
    return plannedCost > dailyBudget;
  }
}
