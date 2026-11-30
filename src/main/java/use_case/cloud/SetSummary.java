package use_case.cloud;

/** A working-list entry, including the count from its fully loaded cards. */
public final class SetSummary {
  public final String id;
  public final String name;
  public final int cardCount;
  public SetSummary(String id, String name) { this(id, name, -1); }
  public SetSummary(String id, String name, int cardCount) {
    this.id = id; this.name = name; this.cardCount = cardCount;
  }
}
