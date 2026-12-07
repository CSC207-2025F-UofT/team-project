package interface_adapter.recommendation;

/** Plain display values for one ranked internship, including its matching reasons. */
public final class RecommendationRow {
  private final String stableId;
  private final String title;
  private final String company;
  private final String location;
  private final String url;
  private final Details details;

  /** Combines a posting's identifying information with its profile comparison. */
  public RecommendationRow(
      String stableId, String title, String company, String location, String url, Details details) {
    this.stableId = stableId;
    this.title = title;
    this.company = company;
    this.location = location;
    this.url = url;
    this.details = details;
  }

  /** Values shown when a student selects a recommendation. */
  public static final class Details {
    private final String arrangement;
    private final String coverage;
    private final String skills;
    private final String gaps;
    private final String excerpt;

    /** Keeps the comparison fields in the same order as the details panel. */
    public Details(
        String arrangement, String coverage, String skills, String gaps, String excerpt) {
      this.arrangement = arrangement;
      this.coverage = coverage;
      this.skills = skills;
      this.gaps = gaps;
      this.excerpt = excerpt;
    }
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
    return details.arrangement;
  }

  public String getSkills() {
    return details.skills;
  }

  public String getCoverage() {
    return details.coverage;
  }

  public String getGaps() {
    return details.gaps;
  }

  public String getExcerpt() {
    return details.excerpt;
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
