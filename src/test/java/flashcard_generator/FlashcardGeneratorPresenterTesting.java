package flashcard_generator;

import entities.Card;
import entities.Deck;
import interface_adapters.ViewManagerModel;
import interface_adapters.flashcard_generator.FlashcardGeneratorPresenter;
import interface_adapters.flashcard_generator.FlashcardGeneratorViewModel;
import interface_adapters.flashcard_studying.FlashcardStudyingViewModel;
import interface_adapters.menu_bar.NavigationBarViewModel;
import org.junit.Test;
import use_case.flashcard_generator.FlashcardGeneratorOutputData;
import view.ViewNames;

import javax.swing.text.View;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FlashcardGeneratorPresenterTesting {

  /**
   * Tests to make sure presenter correctly updates Viewmodel when
   * flashcards are generated
   */
  @Test
  public void prepareSuccessViewTest() {
    FlashcardGeneratorViewModel viewModel = new FlashcardGeneratorViewModel();

    FlashcardStudyingViewModel studyingViewModel = new FlashcardStudyingViewModel();

    ViewManagerModel viewManagerModel = new ViewManagerModel();

    NavigationBarViewModel navigationBarViewModel = new NavigationBarViewModel();

    FlashcardGeneratorPresenter presenter = new FlashcardGeneratorPresenter(viewModel, viewManagerModel,
        navigationBarViewModel, studyingViewModel);

    ArrayList<Card> cards = new ArrayList<>();
    cards.add(new Card("Question", "Answer"));

    Deck deck = new Deck("Flashcard Deck1", cards);

    FlashcardGeneratorOutputData outputData = new FlashcardGeneratorOutputData(
        deck.getTitle(), deck
    );

    presenter.prepareSuccessView(outputData);

    assertTrue(viewModel.getState().isSuccess());

    assertEquals("Flashcard Deck1" , studyingViewModel.getState().getDeckTitle());

    assertEquals(ViewNames.STUDY_FLASHCARDS, navigationBarViewModel.getState().getCurrentViewName());



  }

  /**
   * Tests to make sure presenter correctly updates ViewModel
   * when flashcard generation fails
   */
  @Test
  public void prepareFailViewTest(){
    FlashcardGeneratorViewModel viewModel = new FlashcardGeneratorViewModel();

    FlashcardStudyingViewModel studyingViewModel = new FlashcardStudyingViewModel();

    ViewManagerModel viewManagerModel = new ViewManagerModel();

    NavigationBarViewModel navigationBarViewModel = new NavigationBarViewModel();

    FlashcardGeneratorPresenter presenter = new FlashcardGeneratorPresenter(viewModel, viewManagerModel,
        navigationBarViewModel, studyingViewModel);

    presenter.prepareFailView("Incorrect format, please see tutorial");

    assertEquals(viewModel.getState().getMessage(), "Incorrect format, please see tutorial");
  }
}
