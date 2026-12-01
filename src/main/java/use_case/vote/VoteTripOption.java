package use_case.vote;

/** One trip the user can choose on the activities screen: its id and its name. */
public class VoteTripOption {

  private final String id;
  private final String name;

  /**
   * Creates the option.
   *
   * @param id the trip's id
   * @param name the trip's name
   */
  public VoteTripOption(String id, String name) {
    this.id = id;
    this.name = name;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }
}
