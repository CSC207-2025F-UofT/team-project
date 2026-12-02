package use_case.withdraw_application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.Application;
import entity.ApplicationStatus;

class WithdrawApplicationInteractorTest {

    private FakeApplicationDataAccess applications;
    private RecordingPresenter presenter;
    private WithdrawApplicationInteractor interactor;

    @BeforeEach
    void setUp() {
        applications = new FakeApplicationDataAccess();
        applications.stored.put("a1", new Application("a1", "alice", "mochi", "House", "Had two cats", "2 adults",
                "me@example.com", "", LocalDate.of(2026, 11, 16)));
        presenter = new RecordingPresenter();
        interactor = new WithdrawApplicationInteractor(applications, presenter);
    }

    private void withdraw(String applicationId, String adopterId) {
        interactor.execute(new WithdrawApplicationInputData(applicationId, adopterId));
    }

    @Test
    void pendingApplicationIsWithdrawnAndSaved() {
        withdraw("a1", "alice");

        assertEquals(ApplicationStatus.WITHDRAWN, applications.stored.get("a1").getStatus());
        assertEquals("a1", presenter.output.getApplicationId());
        assertEquals("WITHDRAWN", presenter.output.getStatus());
        assertNull(presenter.error);
    }

    @Test
    void notLoggedInIsRefused() {
        withdraw("a1", "");
        assertEquals(WithdrawApplicationInteractor.NOT_LOGGED_IN, presenter.error);

        withdraw("a1", null);
        assertEquals(WithdrawApplicationInteractor.NOT_LOGGED_IN, presenter.error);
        assertEquals(ApplicationStatus.PENDING, applications.stored.get("a1").getStatus());
    }

    @Test
    void unknownApplicationIsRefused() {
        withdraw("missing", "alice");

        assertEquals(WithdrawApplicationInteractor.NOT_FOUND, presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void someoneElsesApplicationIsRefused() {
        withdraw("a1", "bob");

        assertEquals(WithdrawApplicationInteractor.NOT_YOURS, presenter.error);
        assertEquals(ApplicationStatus.PENDING, applications.stored.get("a1").getStatus());
        assertEquals(0, applications.saves);
    }

    @Test
    void applicationThatIsNoLongerPendingIsRefused() {
        applications.stored.get("a1").updateStatus(ApplicationStatus.INTERVIEW, "Call us on Friday");

        withdraw("a1", "alice");

        assertTrue(presenter.error.contains("Only a pending application can be withdrawn"));
        assertEquals(ApplicationStatus.INTERVIEW, applications.stored.get("a1").getStatus());
        assertEquals(0, applications.saves);
    }

    @Test
    void failedSaveIsReported() {
        applications.failSave = true;

        withdraw("a1", "alice");

        assertEquals(WithdrawApplicationInteractor.NOT_SAVED, presenter.error);
        assertEquals(ApplicationStatus.PENDING, applications.stored.get("a1").getStatus());
        assertNull(presenter.output);
    }

    private static final class FakeApplicationDataAccess implements WithdrawApplicationDataAccessInterface {
        private final Map<String, Application> stored = new HashMap<>();
        private boolean failSave;
        private int saves;

        @Override
        public Application getApplicationById(String applicationId) {
            final Application application = stored.get(applicationId);
            if (application == null) {
                return null;
            }
            return application.copy();
        }

        @Override
        public void save(Application application) {
            if (failSave) {
                throw new IllegalStateException("disk full");
            }
            saves++;
            stored.put(application.getId(), application.copy());
        }
    }

    private static final class RecordingPresenter implements WithdrawApplicationOutputBoundary {
        private WithdrawApplicationOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(WithdrawApplicationOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
