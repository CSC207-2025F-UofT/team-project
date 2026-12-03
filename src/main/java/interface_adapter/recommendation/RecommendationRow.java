package interface_adapter.recommendation;

/** Plain display values for one ranked internship, including its matching reasons. */
public final class RecommendationRow {
  private final String stableId;
  private final String title;
  private final String company;
  private final String location;
  private final String arrangement;
  private final String skills;
  private final String url;
  private final String coverage;
  private final String gaps;

  /** Retains the original posting ID and application URL alongside display values. */
  public RecommendationRow(
      String stableId,
      String title,
      String company,
      String location,
      String arrangement,
      String skills,
      String url) {
    this(stableId, title, company, location, arrangement, skills, url, "", "");
  }

  /** Includes the skill comparison for the recommendations table. */
  public RecommendationRow(
      String stableId,
      String title,
      String company,
      String location,
      String arrangement,
      String skills,
      String url,
      String coverage,
      String gaps) {
    this.coverage = coverage;
    this.gaps = gaps;
    this.stableId = stableId;
    this.title = title;
    this.company = company;
    this.location = location;
    this.arrangement = arrangement;
    this.skills = skills;
    this.url = url;
  }

  /** Preserves the original constructor for existing callers. */
  public RecommendationRow(
      String title,
      String company,
      String location,
      String arrangement,
      String skills,
      String url) {
    this("", title, company, location, arrangement, skills, url);
  }

  public String getStableId() {
    return stableId;
  }

  public String getTitle() {
    return title;
  }

  public String getCompany() {
    return company;
  }

  public String getLocation() {
    return location;
  }

  public String getArrangement() {
    return arrangement;
  }

  public String getSkills() {
    return skills;
  }

  public String getCoverage() {
    return coverage;
  }

  public String getGaps() {
    return gaps;
  }

  public String getUrl() {
    return url;
  }
}