package use_case.recommendation;

import entity.JobPosting;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** A posting paired with the distinct profile skills that matched it. */
public final class InternshipMatch {
  private static final Comparator<InternshipMatch> ORDER =
      Comparator.comparingDouble(InternshipMatch::rankingScore)
          .thenComparingInt(match -> match.matchedSkills.size())
          .reversed()
          .thenComparing(match -> match.posting.getTitle(), String.CASE_INSENSITIVE_ORDER)
          .thenComparing(match -> match.posting.getCompany(), String.CASE_INSENSITIVE_ORDER)
          .thenComparing(match -> match.posting.getStableId());

  private final JobPosting posting;
  private final List<String> matchedSkills;
  private final List<String> missingSkills;

  /** Preserves the posting and matched skills in profile order. */
  public InternshipMatch(JobPosting posting, List<String> matchedSkills) {
    this(posting, matchedSkills, List.of());
  }

  /** Records detected posting skills alongside the skills listed in the profile. */
  public InternshipMatch(
      JobPosting posting, List<String> matchedSkills, List<String> missingSkills) {
    this.missingSkills = List.copyOf(missingSkills);
    this.posting = posting;
    this.matchedSkills = List.copyOf(matchedSkills);
  }

  public List<String> getMissingSkills() {
    return missingSkills;
  }

  /** Uses the same ordering across individual boards, previews and completed searches. */
  static List<InternshipMatch> ranked(Collection<InternshipMatch> matches) {
    return matches.stream().sorted(ORDER).collect(Collectors.toUnmodifiableList());
  }

  // Adding one to the denominator gives less weight to percentages based on very few skills.
  // For example, matching five of six skills ranks above matching the only skill detected.
  private double rankingScore() {
    return matchedSkills.size() / (1.0 + matchedSkills.size() + missingSkills.size());
  }

  /** Percentage of distinct detected posting skills listed in the profile. */
  public int getCoveragePercent() {
    int total = matchedSkills.size() + missingSkills.size();
    return total == 0 ? 0 : (int) Math.round(100.0 * matchedSkills.size() / total);
  }

  public JobPosting getPosting() {
    return posting;
  }

  public List<String> getMatchedSkills() {
    return matchedSkills;
  }
}
