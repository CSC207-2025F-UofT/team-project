package use_case.add_deck;

public class AddDeckInputData {
  private final String deckName;

  public AddDeckInputData(String deckName) {
    this.deckName = deckName;
  }

  public String getDeckName() {
    return deckName;
  }
}
