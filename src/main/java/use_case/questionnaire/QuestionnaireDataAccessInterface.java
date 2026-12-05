package use_case.questionnaire;

import entity.ClothingItem;

import java.util.List;

/**
 * TODO: ZAHRAA
 */
public interface QuestionnaireDataAccessInterface {
    List<ClothingItem> getAllItems(String username);
    String getCurrentUsername();
}
