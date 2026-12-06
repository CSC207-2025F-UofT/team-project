package use_case.questionnaire;

import entity.ClothingItem;

import java.util.List;

public interface QuestionnaireDataAccessInterface {
  List<ClothingItem> getAllItems(String username);

  String getCurrentUsername();
}
