package data_access;

import entity.AnswerCity;
import entity.City;

/**
 * Data access Interface for accessing information about the answer City.
 */
public interface CityDataAccessInterface {
    AnswerCity getRandomAnswerCity();
    City findCityByName(String name);
}
