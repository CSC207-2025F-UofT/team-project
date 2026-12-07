package use_case.start_game;
import data_access.InMemoryDataAccessObject;
import entity.Question;
import entity.QuestionBuilder;
import org.junit.jupiter.api.Test;
import use_case.load_question.LoadQuestionInputBoundary;
import use_case.load_question.LoadQuestionInteractor;
import use_case.start_game.StartGameOutputBoundary;
import use_case.start_game.StartGameOutputData;

import static org.junit.jupiter.api.Assertions.*;


public class StartGameInteractorTest {

    @Test
    void successTest() {

        InMemoryDataAccessObject dataAccessObject = new InMemoryDataAccessObject();

        // This creates a successPresenter that tests whether the test case is as we expect.
        StartGameOutputBoundary successPresenter = new StartGameOutputBoundary() {
            @Override
            public void prepareSuccessView(StartGameOutputData outputData) {
                assertEquals("Team A", outputData.getTeam1Name());
                assertEquals("Team B", outputData.getTeam2Name());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };
        StartGameInputBoundary interactor = new StartGameInteractor(dataAccessObject, successPresenter);
        // Sample Input Data
        StartGameInputData startGameInputData = new StartGameInputData("Team A", "Team B");

        interactor.execute(startGameInputData);
    }

    @Test
    void teamExistsSuccessTest() {

        InMemoryDataAccessObject dataAccessObject = new InMemoryDataAccessObject();

        // This creates a successPresenter that tests whether the test case is as we expect.
        StartGameOutputBoundary successPresenter = new StartGameOutputBoundary() {
            @Override
            public void prepareSuccessView(StartGameOutputData outputData) {
                assertEquals("TEAM EXISTS", outputData.getTeam1Name());
                assertEquals("Team B", outputData.getTeam2Name());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };
        StartGameInputBoundary interactor = new StartGameInteractor(dataAccessObject, successPresenter);
        // Sample Input Data
        StartGameInputData startGameInputData = new StartGameInputData("TEAM EXISTS", "Team B");

        interactor.execute(startGameInputData);
    }

    @Test
    void emptyNamesTest() {

        InMemoryDataAccessObject dataAccessObject = new InMemoryDataAccessObject();

        // This creates a failPresenter that tests whether the test case is as we expect.
        StartGameOutputBoundary failPresenter = new StartGameOutputBoundary() {
            @Override
            public void prepareSuccessView(StartGameOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Team names must not be empty.", error);
            }

        };
        StartGameInputBoundary interactor = new StartGameInteractor(dataAccessObject, failPresenter);
        // Sample Input Data
        StartGameInputData startGameInputData = new StartGameInputData("", "");

        interactor.execute(startGameInputData);
    }

    @Test
    void sameNamesTest() {

        InMemoryDataAccessObject dataAccessObject = new InMemoryDataAccessObject();

        // This creates a failPresenter that tests whether the test case is as we expect.
        StartGameOutputBoundary failPresenter = new StartGameOutputBoundary() {
            @Override
            public void prepareSuccessView(StartGameOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Team names must not be equal.", error);
            }

        };
        StartGameInputBoundary interactor = new StartGameInteractor(dataAccessObject, failPresenter);
        // Sample Input Data
        StartGameInputData startGameInputData = new StartGameInputData("Team A", "Team A");

        interactor.execute(startGameInputData);
    }


}
