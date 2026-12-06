package use_case.submit_guess;

import entity.City;
import entity.Round;

/**
 * DAO interface for the submit guess use case
 */
public interface SubmitGuessDataAccessInterface {
  /**
   * returns the city object using the city name
   * @param name name of city
   * @return City object for the named city
   */
  City findCityByName(String name);

  /**
   * returns the round object for the current round of the game
   * @return current Round of the game
   */
  Round getCurrentRound();

  /**
   * saves the round
   * @param round Round object to save
   */
  void saveRound(Round round);
}