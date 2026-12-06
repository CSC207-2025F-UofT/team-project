package use_case.submit_application;

import entity.ApplicationStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SubmitApplicationInteractorTest {

    private static class FakeDataAccess
            implements SubmitApplicationDataAccessInterface {

        SubmitApplicationInputData savedInput;
        boolean shouldFail = false;

        @Override
        public SubmitApplicationOutputData submit(
                SubmitApplicationInputData inputData) {

            savedInput = inputData;

            if (shouldFail) {
                throw new IllegalStateException(
                        "Adopter not found.");
            }

            return new SubmitApplicationOutputData(
                    "APP-123",
                    inputData.getPetID(),
                    LocalDate.of(2026, 12, 2),
                    ApplicationStatus.PENDING
            );
        }
    }

    private static class FakePresenter
            implements SubmitApplicationOutputBoundary {

        SubmitApplicationOutputData successData;
        String errorMessage;

        @Override
        public void prepareSuccessView(
                SubmitApplicationOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    private final FakeDataAccess dao = new FakeDataAccess();
    private final FakePresenter presenter = new FakePresenter();

    private SubmitApplicationInteractor createInteractor() {
        return new SubmitApplicationInteractor(dao, presenter);
    }

    private SubmitApplicationInputData validInput() {
        return new SubmitApplicationInputData(
                "carlos",
                "PET001",
                "Carlos",
                "Luo",
                "Toronto",
                "example@email.com",
                "1234567890",
                "I love animals."
        );
    }

    @Test
    void successfulSubmissionReturnsApplicationInformation() {

        createInteractor().execute(validInput());

        assertNotNull(presenter.successData);
        assertNull(presenter.errorMessage);

        assertEquals(
                "APP-123",
                presenter.successData.getApplicationID());

        assertEquals(
                "PET001",
                presenter.successData.getPetID());

        assertEquals(
                ApplicationStatus.PENDING,
                presenter.successData.getStatus());

        assertEquals(
                "carlos",
                dao.savedInput.getAdopterUsername());
    }

    @Test
    void trimsWhitespaceFromInput() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        " carlos ",
                        " PET001 ",
                        " Carlos ",
                        " Luo ",
                        " Toronto ",
                        " example@email.com ",
                        " 1234567890 ",
                        " I love animals. "
                );

        createInteractor().execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(dao.savedInput);

        assertEquals("carlos",
                dao.savedInput.getAdopterUsername());

        assertEquals("PET001",
                dao.savedInput.getPetID());

        assertEquals("Carlos",
                dao.savedInput.getFirstName());

        assertEquals("example@email.com",
                dao.savedInput.getEmail());
    }

    @Test
    void failsWhenUsernameIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "", "PET001", "Carlos", "Luo",
                        "Toronto", "example@email.com",
                        "1234567890", "I love animals."
                );

        createInteractor().execute(input);

        assertEquals(
                "You must log in before submitting an application.",
                presenter.errorMessage);

        assertNull(dao.savedInput);
    }

    @Test
    void failsWhenFirstNameIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "PET001", "", "Luo",
                        "Toronto", "example@email.com",
                        "1234567890", "I love animals."
                );

        createInteractor().execute(input);

        assertEquals(
                "First name is required.",
                presenter.errorMessage);

        assertNull(dao.savedInput);
    }

    @Test
    void failsWhenEmailIsInvalid() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "PET001", "Carlos", "Luo",
                        "Toronto", "invalid-email",
                        "1234567890", "I love animals."
                );

        createInteractor().execute(input);

        assertEquals(
                "Please enter a valid email address.",
                presenter.errorMessage);

        assertNull(dao.savedInput);
    }

    @Test
    void failsWhenReasonIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "PET001", "Carlos", "Luo",
                        "Toronto", "example@email.com",
                        "1234567890", ""
                );

        createInteractor().execute(input);

        assertEquals(
                "Please explain why you want to adopt this pet.",
                presenter.errorMessage);

        assertNull(dao.savedInput);
    }

    @Test
    void showsBackendErrorWhenSubmissionFails() {

        dao.shouldFail = true;

        createInteractor().execute(validInput());

        assertNull(presenter.successData);

        assertEquals(
                "Adopter not found.",
                presenter.errorMessage);
    }
}
