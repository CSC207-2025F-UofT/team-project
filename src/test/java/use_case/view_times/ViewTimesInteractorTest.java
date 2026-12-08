package use_case.view_times;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ViewTimesInteractorTest {

    private static final LocalDate DATE = LocalDate.of(2027, 1, 15);

    private FakeTimeDAO fakeTimeDAO;
    private RecordingPresenter presenter;
    private ViewTimesInteractor interactor;


    private static class FakeTimeDAO implements ViewTimesDataAccessInterface {
        LocalDateTime[] times = new LocalDateTime[0];
        LocalDate requestedDate;
        String failWith;

        @Override
        public LocalDateTime[] getTimes(LocalDate date) {
            requestedDate = date;
            if (failWith != null) {
                throw new RuntimeException(failWith);
            }
            return times;
        }
    }

    private static class RecordingPresenter implements ViewTimesOutputBoundary {
        ViewTimesOutputData successData;
        String errorMessage;

        @Override
        public void prepareSuccessView(ViewTimesOutputData data) {
            successData = data;
        }

        @Override
        public void prepareFailView(String message) {
            errorMessage = message;
        }
    }

    @BeforeEach
    void setUp() {
        fakeTimeDAO = new FakeTimeDAO();
        presenter = new RecordingPresenter();
        interactor = new ViewTimesInteractor(presenter, fakeTimeDAO);
    }

    @Test
    void successTest() {
        LocalDateTime[] times = {
                DATE.atTime(9, 0),
                DATE.atTime(9, 30),
                DATE.atTime(14, 0)
        };
        fakeTimeDAO.times = times;

        interactor.execute(new ViewTimesInputData(DATE));

        assertNull(presenter.errorMessage, "Use case failure is unexpected.");
        assertNotNull(presenter.successData);
        assertEquals(DATE, presenter.successData.getDate());
        assertArrayEquals(times, presenter.successData.getTime());
    }

    @Test
    void asksDataAccessForSelectedDateTest() {
        interactor.execute(new ViewTimesInputData(DATE));

        assertEquals(DATE, fakeTimeDAO.requestedDate);
    }

    @Test
    void noAvailableTimesTest() {
        fakeTimeDAO.times = new LocalDateTime[0];

        interactor.execute(new ViewTimesInputData(DATE));

        assertNull(presenter.errorMessage, "An empty day is not a failure.");
        assertNotNull(presenter.successData);
        assertEquals(DATE, presenter.successData.getDate());
        assertEquals(0, presenter.successData.getTime().length);
    }

    @Test
    void dataAccessFailsTest() {
        fakeTimeDAO.failWith = "calendar API down";

        interactor.execute(new ViewTimesInputData(DATE));

        assertNull(presenter.successData, "Use case success is unexpected.");
        assertEquals("Could not load times: calendar API down", presenter.errorMessage);
    }
}
