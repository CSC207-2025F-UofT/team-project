package entity;

/** A posting's explicitly supplied work arrangement; absent information stays unknown. */
public enum WorkArrangement {
  REMOTE("Remote"),
  HYBRID("Hybrid"),
  ONSITE("On-site"),
  UNKNOWN("Not specified");

  private final String label;

  WorkArrangement(String label) {
    this.label = label;
  }

  public String getLabel() {
    return label;
  }
}
