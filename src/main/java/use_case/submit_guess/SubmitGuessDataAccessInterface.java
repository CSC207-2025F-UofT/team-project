package use_case.submit_guess;

import entity.City;

public interface SubmitGuessDataAccessInterface {
  City findCityByName(String name);
}