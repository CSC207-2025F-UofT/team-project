package interface_adapter.submit_guess;

public class ResultsState {
  private boolean win;
  private int guessesUsed;

  public boolean isWin() { return win; }
  public int getGuessesUsed() { return guessesUsed; }

  public void setWin(boolean win) { this.win = win; }
  public void setGuessesUsed(int guessesUsed) { this.guessesUsed = guessesUsed; }
}