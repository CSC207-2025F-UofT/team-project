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
  private final String excerpt;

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
      String gaps,
      String excerpt) {
    this.excerpt = excerpt;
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

  public String getExcerpt() {
    return excerpt;
  }

  public String getUrl() {
    return url;
  }
}
