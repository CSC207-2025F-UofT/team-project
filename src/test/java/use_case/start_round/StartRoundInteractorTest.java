package use_case.start_round;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.AnswerCity;
import entity.City;
import entity.Round;
import entity.RoundStatus;
import use_case.MapImageProvider;

class StartRoundInteractorTest {

    private static class FakeDataAccess implements StartRoundDataAccessInterface {
        private final List<AnswerCity> answers = new ArrayList<>();
        private int next;
        Round savedRound;
        int saveCount;

        void add(AnswerCity city) { answers.add(city); }

        // Hands out cities in order
        @Override
        public AnswerCity getRandomAnswerCity() { return answers.get(next++ % answers.size()); }

        @Override
        public void saveRound(Round round) {
            savedRound = round;
            saveCount++;
        }
    }

    // Records what it was asked for instead of calling Mapbox
    private static class RecordingImageProvider implements MapImageProvider {
        City lastCity;
        int lastZoom;
        int callCount;

        @Override
        public String getImageURL(City city, int zoom) {
            lastCity = city;
            lastZoom = zoom;
            callCount++;
            return "image:" + city.getName() + ":" + zoom;
        }
    }

    private static class RecordingPresenter implements StartRoundOutputBoundary {
        StartRoundOutputData data;
        int successCount;

        @Override
        public void prepareSuccessView(StartRoundOutputData outputData) {
            data = outputData;
            successCount++;
        }
    }

    private FakeDataAccess dataAccess;
    private RecordingImageProvider imageProvider;
    private RecordingPresenter presenter;
    private StartRoundInteractor interactor;
    private AnswerCity paris;
    private AnswerCity tokyo;

    @BeforeEach
    void setUp() {
        paris = new AnswerCity("Paris", "Eiffel Tower", 48.8584, 2.2945);
        tokyo = new AnswerCity("Tokyo", "Tokyo Tower", 35.6586, 139.7454);
        dataAccess = new FakeDataAccess();
        dataAccess.add(paris);
        dataAccess.add(tokyo);

        imageProvider = new RecordingImageProvider();
        presenter = new RecordingPresenter();
        interactor = new StartRoundInteractor(dataAccess, presenter, imageProvider);
    }

    @Test
    void startRoundShowsImageWithAllAttempts() {
        interactor.execute();

        assertEquals(1, presenter.successCount);
        assertEquals("image:Paris:1", presenter.data.getImageURL());
        assertEquals(Round.MAX_ATTEMPTS, presenter.data.getAttemptsLeft());
    }

    @Test
    void startRoundSavesFreshRoundForChosenCity() {
        interactor.execute();

        Round round = dataAccess.savedRound;
        assertNotNull(round);
        assertEquals(1, dataAccess.saveCount);
        assertSame(paris, round.getTarget());
        assertEquals(RoundStatus.IN_PROGRESS, round.getStatus());
        assertTrue(round.getGuesses().isEmpty());
    }

    @Test
    void firstImageIsMostZoomedIn() {
        interactor.execute();

        assertEquals(1, imageProvider.callCount);
        assertSame(paris, imageProvider.lastCity);
        assertEquals(1, imageProvider.lastZoom);
    }

    @Test
    void playAgainStartsNewRoundWithNewCity() {
        interactor.execute();
        Round firstRound = dataAccess.savedRound;

        interactor.execute();
        Round secondRound = dataAccess.savedRound;

        assertNotSame(firstRound, secondRound);
        assertSame(tokyo, secondRound.getTarget());
        assertEquals(2, presenter.successCount);
        assertEquals("image:Tokyo:1", presenter.data.getImageURL());
        assertEquals(Round.MAX_ATTEMPTS, presenter.data.getAttemptsLeft());
    }
}