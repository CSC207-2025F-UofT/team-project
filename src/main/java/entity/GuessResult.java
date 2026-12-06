package entity;

/**
 * Store the guess result to add the functionality of viewing previous guesses
 */
public class GuessResult {
  private final String name;
  private final int distance;
  private final GuessResultDirection direction;

  public GuessResult(String name, int distance, GuessResultDirection direction) {
    this.name = name;
    this.distance = distance;
    this.direction = direction;
  }

  public String getName() {
    return name;
  }

  public int getDistance() {
    return distance;
  }

  public GuessResultDirection getDirection() {
    return direction;
  }
}