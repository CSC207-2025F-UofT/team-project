package flashcard_generator;


import data_access.FlashcardDataAccessInterface;
import entities.Card;
import entities.Deck;
import interface_adapters.flashcard_generator.FlashcardGeneratorPresenter;

import java.util.List;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import use_case.flashcard_generator.*;

import static org.junit.jupiter.api.Assertions.*;

public class FlashcardGeneratorInteractorTest {

    /**
     * Tests a simple scenario with one flashcard
     */
    @Test
    void successTest()  {
        List<FlashcardGeneratorInputData.TextPiece> textPieces = new ArrayList<>();

        textPieces.add(new FlashcardGeneratorInputData.TextPiece("What course is this project for?", true));

        textPieces.add(new FlashcardGeneratorInputData.TextPiece("CSC207", false));

        FlashcardGeneratorInputData inputData = new FlashcardGeneratorInputData(textPieces);
        FlashcardDataAccessInterface flashcardRepository = new InMemoryFlashcardDAO();

        FlashcardGeneratorOutputBoundary flashcardPresenter = new FlashcardGeneratorOutputBoundary() {
            @Override
            public void prepareSuccessView(FlashcardGeneratorOutputData data) {
                Deck deck = flashcardRepository.loadDeck(data.getTitle());
                assertEquals("Flashcard Deck1", deck.getTitle());
                assertEquals(1, deck.getFlashcardDeck().size());

                assertEquals("What course is this project for?", deck.getFlashcardDeck().get(0).getQuestion());
                assertEquals("CSC207", deck.getFlashcardDeck().get(0).getAnswer());
                assertNotNull(flashcardRepository.loadDeck(data.getTitle())); // assert that it saved

            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        FlashcardGeneratorInputBoundary interactor = new FlashcardGeneratorInteractor(flashcardRepository, flashcardPresenter);
        interactor.execute(inputData);
    }

    /**
     * Tests a scenario with one flashcard and multiple whitespaces
     */
    @Test
    void successWhiteSpaceTest() {
        List<FlashcardGeneratorInputData.TextPiece> textPieces = new ArrayList<>();

        textPieces.add(new FlashcardGeneratorInputData.TextPiece("What course is this project for?", true));
        textPieces.add(new FlashcardGeneratorInputData.TextPiece(" ", false));

        textPieces.add(new FlashcardGeneratorInputData.TextPiece("CSC207", false));
        textPieces.add(new FlashcardGeneratorInputData.TextPiece("  ", true));

        FlashcardGeneratorInputData inputData = new FlashcardGeneratorInputData(textPieces);
        FlashcardDataAccessInterface flashcardRepository = new InMemoryFlashcardDAO();


        FlashcardGeneratorOutputBoundary flashcardPresenter = new FlashcardGeneratorOutputBoundary() {
            @Override
            public void prepareSuccessView(FlashcardGeneratorOutputData data) {
                Deck deck = flashcardRepository.loadDeck(data.getTitle());
                assertEquals("Flashcard Deck1", data.getTitle());
                assertEquals(1, deck.getFlashcardDeck().size());

                assertEquals("What course is this project for? ", deck.getFlashcardDeck().get(0).getQuestion());
                assertEquals("CSC207  ", deck.getFlashcardDeck().get(0).getAnswer());
                assertNotNull(flashcardRepository.loadDeck(data.getTitle()));

            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        FlashcardGeneratorInputBoundary interactor = new FlashcardGeneratorInteractor(flashcardRepository, flashcardPresenter);
        interactor.execute(inputData);
    }

    /**
     * Tests a scenario with multiple lines for the flashcards
     */
    @Test
    void successMultiLineTest() {
        List<FlashcardGeneratorInputData.TextPiece> textPieces = new ArrayList<>();

        textPieces.add(new FlashcardGeneratorInputData.TextPiece("What course is this project for?", true));
        textPieces.add(new FlashcardGeneratorInputData.TextPiece("How do you know?", true));

        textPieces.add(new FlashcardGeneratorInputData.TextPiece("CSC207.", false));
        textPieces.add(new FlashcardGeneratorInputData.TextPiece("I am in the class", false));

        FlashcardGeneratorInputData inputData = new FlashcardGeneratorInputData(textPieces);
        FlashcardDataAccessInterface flashcardRepository = new InMemoryFlashcardDAO();

        FlashcardGeneratorOutputBoundary flashcardPresenter = new FlashcardGeneratorOutputBoundary() {
            @Override
            public void prepareSuccessView(FlashcardGeneratorOutputData data) {
                Deck deck = flashcardRepository.loadDeck(data.getTitle());

                assertEquals("Flashcard Deck1", data.getTitle());
                assertEquals(1, deck.getFlashcardDeck().size());

                assertEquals("What course is this project for? How do you know?", deck.getFlashcardDeck().get(0).getQuestion());
                assertEquals("CSC207. I am in the class", deck.getFlashcardDeck().get(0).getAnswer());
                assertNotNull(flashcardRepository.loadDeck(data.getTitle()));

            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        FlashcardGeneratorInputBoundary interactor = new FlashcardGeneratorInteractor(flashcardRepository, flashcardPresenter);
        interactor.execute(inputData);
    }

    /**
     * Test that flashcard properly generates a Deck with more than one card
     */
    @Test
    void successMultipleFlashcardsTest() {
        List<FlashcardGeneratorInputData.TextPiece> textPieces = new ArrayList<>();

        textPieces.add(new FlashcardGeneratorInputData.TextPiece("What course is this project for?", true));
        textPieces.add(new FlashcardGeneratorInputData.TextPiece("CSC207", false));
        textPieces.add(new FlashcardGeneratorInputData.TextPiece("How do you know?", true));
        textPieces.add(new FlashcardGeneratorInputData.TextPiece("I am in the class", false));

        FlashcardGeneratorInputData inputData = new FlashcardGeneratorInputData(textPieces);
        FlashcardDataAccessInterface flashcardRepository = new InMemoryFlashcardDAO();

        FlashcardGeneratorOutputBoundary flashcardPresenter = new FlashcardGeneratorOutputBoundary() {
            @Override
            public void prepareSuccessView(FlashcardGeneratorOutputData data) {
                Deck deck = flashcardRepository.loadDeck(data.getTitle());
                assertEquals("Flashcard Deck1", data.getTitle());
                assertEquals(2, deck.getFlashcardDeck().size());

                assertEquals("What course is this project for?", deck.getFlashcardDeck().get(0).getQuestion());
                assertEquals("CSC207", deck.getFlashcardDeck().get(0).getAnswer());
                assertEquals("How do you know?", deck.getFlashcardDeck().get(1).getQuestion());
                assertEquals("I am in the class", deck.getFlashcardDeck().get(1).getAnswer());
                assertNotNull(flashcardRepository.loadDeck(data.getTitle()));

            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        FlashcardGeneratorInputBoundary interactor = new FlashcardGeneratorInteractor(flashcardRepository, flashcardPresenter);
        interactor.execute(inputData);
    }



    /**
     * Tests if error is thrown when nothing is inputted
     */
    @Test
    void failureEmptyInputTest() {
        List<FlashcardGeneratorInputData.TextPiece> textPieces = new ArrayList<>();
        FlashcardGeneratorInputData inputData = new FlashcardGeneratorInputData(textPieces);
        FlashcardDataAccessInterface flashcardRepository = new InMemoryFlashcardDAO();





        FlashcardGeneratorOutputBoundary flashcardPresenter = new FlashcardGeneratorOutputBoundary() {
            @Override
            public void prepareSuccessView(FlashcardGeneratorOutputData data) {
                // this should never be reached since the test case should fail
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("You have to enter at least one question and answer"
                        , error);
            }
        };

        FlashcardGeneratorInputBoundary interactor = new FlashcardGeneratorInteractor(flashcardRepository, flashcardPresenter);
        interactor.execute(inputData);
    }

    /**
     * Tests if answer isn't added properly that a formatting error is thrown
     */
    @Test
    void failureMissingAnswerTest() {
        List<FlashcardGeneratorInputData.TextPiece> textPieces = new ArrayList<>();
        textPieces.add(new FlashcardGeneratorInputData.TextPiece("What course is this project for?", true));
        FlashcardGeneratorInputData inputData = new FlashcardGeneratorInputData(textPieces);
        FlashcardDataAccessInterface flashcardRepository = new InMemoryFlashcardDAO();



        FlashcardGeneratorOutputBoundary flashcardPresenter = new FlashcardGeneratorOutputBoundary() {
            @Override
            public void prepareSuccessView(FlashcardGeneratorOutputData data) {
                // this should never be reached since the test case should fail
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Incorrect format, please see tutorial", error);
            }
        };

        FlashcardGeneratorInputBoundary interactor = new FlashcardGeneratorInteractor(flashcardRepository, flashcardPresenter);
        interactor.execute(inputData);
    }

    /**
     * Tests if the flashcard order is not correct (first question is NOT bolded) it throws a formatting error
     */
    @Test
void failureIncorrectOrderTest() {
    List<FlashcardGeneratorInputData.TextPiece> textPieces = new ArrayList<>();
    textPieces.add(new FlashcardGeneratorInputData.TextPiece("What course is this project for?", false));
    textPieces.add(new FlashcardGeneratorInputData.TextPiece("CSC207", true));
    FlashcardGeneratorInputData inputData = new FlashcardGeneratorInputData(textPieces);
    FlashcardDataAccessInterface flashcardRepository = new InMemoryFlashcardDAO();



    FlashcardGeneratorOutputBoundary flashcardPresenter = new FlashcardGeneratorOutputBoundary() {
        @Override
        public void prepareSuccessView(FlashcardGeneratorOutputData data) {
            // this should never be reached since the test case should fail
            fail("Use case success is unexpected.");
        }

        @Override
        public void prepareFailView(String error) {
            assertEquals("Incorrect format, please see tutorial", error);
        }
    };

    FlashcardGeneratorInputBoundary interactor = new FlashcardGeneratorInteractor(flashcardRepository, flashcardPresenter);
    interactor.execute(inputData);
}
}



