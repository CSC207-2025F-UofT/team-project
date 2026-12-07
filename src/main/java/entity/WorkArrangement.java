package entity;

import java.util.Set;
import java.util.stream.Collectors;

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

  /** Formats a posting's advertised options in a consistent order across result views. */
  public static String labelFor(Set<WorkArrangement> arrangements) {
    return arrangements.isEmpty()
        ? UNKNOWN.getLabel()
        : arrangements.stream().sorted().map(WorkArrangement::getLabel)
            .collect(Collectors.joining(" / "));
  }
}
