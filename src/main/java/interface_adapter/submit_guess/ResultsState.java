package interface_adapter.submit_guess;

import java.util.ArrayList;
import java.util.List;

//public class ResultsState {
//  private boolean win;
//  private int guessesUsed;
//  private String username;
//  private String correctCity = "";
//  private final List<String> guesses = new ArrayList<>();
//
//  public boolean isWin() { return win; }
//  public int getGuessesUsed() { return guessesUsed; }
//  public String getUsername() { return username; }
//  public String getCorrectCity() { return correctCity; }
//  public List<String> getGuesses() { return new ArrayList<>(guesses); }
//
//  public void setWin(boolean win) { this.win = win; }
//  public void setGuessesUsed(int guessesUsed) { this.guessesUsed = guessesUsed; }
//  public void setUsername(String username) { this.username = username; }
//  public void setCorrectCity(String correctCity) { this.correctCity = correctCity == null ? "" : correctCity; }
//
//  public void setGuesses(List<String> newGuesses) {
//    List<String> copy = new ArrayList<>(newGuesses); // copy first, so a null throws before any mutation
//    guesses.clear();
//    guesses.addAll(copy);
//  }
//}