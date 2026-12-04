package use_case.recommendation;

import entity.JobPosting;
import java.util.List;

/** A posting paired with the distinct profile skills that matched it. */
public final class InternshipMatch {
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
