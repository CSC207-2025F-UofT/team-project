package use_case.questionnaire;

import entity.ClothingItem;
import java.util.List;

/**
 * Defines the closet data required by the questionnaire use case.
 */
public interface QuestionnaireDataAccessInterface {

  /**
   * Retrieves all clothing items from the specified user's closet.
   *
   * @param username the username of the closet owner
   * @return the list of clothing items
   */
  List<ClothingItem> getAllItems(String username);

  /**
   * Retrieves the username of the current user.
   *
   * @return the current user's username
   */
  String getCurrentUsername();
}
