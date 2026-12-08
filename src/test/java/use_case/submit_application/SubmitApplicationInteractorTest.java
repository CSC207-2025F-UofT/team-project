package use_case.submit_application;

import data_access.InMemoryApplicationDataAccessObject;
import entity.Adopter;
import entity.AdoptionApplication;
import entity.ApplicationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SubmitApplicationInteractorTest {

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

    private InMemoryApplicationDataAccessObject dao;
    private FakePresenter presenter;
    private SubmitApplicationInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryApplicationDataAccessObject();
        presenter = new FakePresenter();

        dao.addAdopter(new Adopter("carlos", "passwordHash"));
        dao.addPet("PET001");

        interactor = new SubmitApplicationInteractor(dao, presenter);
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

        interactor.execute(validInput());

        assertNotNull(presenter.successData);
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successData.getApplicationID());

        assertEquals(
                "PET001",
                presenter.successData.getPetID());

        assertEquals(
                ApplicationStatus.PENDING,
                presenter.successData.getStatus());

        assertNotNull(presenter.successData.getDate());
    }

    @Test
    void successfulSubmissionSavesApplication() {

        interactor.execute(validInput());

        assertNotNull(presenter.successData);

        AdoptionApplication application = dao.getApplication(
                presenter.successData.getApplicationID());

        assertNotNull(application);

        assertEquals("carlos",
                application.getAdopter().getUsername());

        assertEquals("PET001", application.getPetID());

        assertEquals("Carlos",
                application.getApplicant().getFirstName());

        assertEquals("Luo",
                application.getApplicant().getLastName());

        assertEquals("Toronto",
                application.getApplicant().getAddress());

        assertEquals("example@email.com",
                application.getApplicant().getEmail());

        assertEquals("1234567890",
                application.getApplicant().getPhone());

        assertEquals("I love animals.",
                application.getReason());

        assertEquals(ApplicationStatus.PENDING,
                application.getStatus());

        assertEquals(presenter.successData.getDate(),
                application.getDate());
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

        interactor.execute(input);

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successData);

        AdoptionApplication application = dao.getApplication(
                presenter.successData.getApplicationID());

        assertNotNull(application);

        assertEquals("carlos",
                application.getAdopter().getUsername());

        assertEquals("PET001", application.getPetID());

        assertEquals("Carlos",
                application.getApplicant().getFirstName());

        assertEquals("Luo",
                application.getApplicant().getLastName());

        assertEquals("Toronto",
                application.getApplicant().getAddress());

        assertEquals("example@email.com",
                application.getApplicant().getEmail());

        assertEquals("1234567890",
                application.getApplicant().getPhone());

        assertEquals("I love animals.",
                application.getReason());
    }

    @Test
    void failsWhenUsernameIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "", "PET001", "Carlos", "Luo",
                        "Toronto", "example@email.com",
                        "1234567890", "I love animals."
                );

        interactor.execute(input);

        assertEquals(
                "You must log in before submitting an application.",
                presenter.errorMessage);

        assertNull(presenter.successData);
        assertTrue(dao.getApplicationsByAdopter("carlos").isEmpty());
    }

    @Test
    void failsWhenPetIDIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "", "Carlos", "Luo",
                        "Toronto", "example@email.com",
                        "1234567890", "I love animals."
                );

        interactor.execute(input);

        assertEquals(
                "Pet ID is required.",
                presenter.errorMessage);

        assertNull(presenter.successData);
        assertTrue(dao.getApplicationsByAdopter("carlos").isEmpty());
    }

    @Test
    void failsWhenFirstNameIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "PET001", "", "Luo",
                        "Toronto", "example@email.com",
                        "1234567890", "I love animals."
                );

        interactor.execute(input);

        assertEquals(
                "First name is required.",
                presenter.errorMessage);

        assertNull(presenter.successData);
        assertTrue(dao.getApplicationsByAdopter("carlos").isEmpty());
    }

    @Test
    void failsWhenLastNameIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "PET001", "Carlos", "",
                        "Toronto", "example@email.com",
                        "1234567890", "I love animals."
                );

        interactor.execute(input);

        assertEquals(
                "Last name is required.",
                presenter.errorMessage);

        assertNull(presenter.successData);
        assertTrue(dao.getApplicationsByAdopter("carlos").isEmpty());
    }

    @Test
    void failsWhenAddressIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "PET001", "Carlos", "Luo",
                        "", "example@email.com",
                        "1234567890", "I love animals."
                );

        interactor.execute(input);

        assertEquals(
                "Address is required.",
                presenter.errorMessage);

        assertNull(presenter.successData);
        assertTrue(dao.getApplicationsByAdopter("carlos").isEmpty());
    }

    @Test
    void failsWhenEmailIsInvalid() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "PET001", "Carlos", "Luo",
                        "Toronto", "invalid-email",
                        "1234567890", "I love animals."
                );

        interactor.execute(input);

        assertEquals(
                "Please enter a valid email address.",
                presenter.errorMessage);

        assertNull(presenter.successData);
        assertTrue(dao.getApplicationsByAdopter("carlos").isEmpty());
    }

    @Test
    void failsWhenPhoneIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "PET001", "Carlos", "Luo",
                        "Toronto", "example@email.com",
                        "", "I love animals."
                );

        interactor.execute(input);

        assertEquals(
                "Phone number is required.",
                presenter.errorMessage);

        assertNull(presenter.successData);
        assertTrue(dao.getApplicationsByAdopter("carlos").isEmpty());
    }

    @Test
    void failsWhenReasonIsMissing() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "PET001", "Carlos", "Luo",
                        "Toronto", "example@email.com",
                        "1234567890", ""
                );

        interactor.execute(input);

        assertEquals(
                "Please explain why you want to adopt this pet.",
                presenter.errorMessage);

        assertNull(presenter.successData);
        assertTrue(dao.getApplicationsByAdopter("carlos").isEmpty());
    }

    @Test
    void failsWhenAdopterDoesNotExist() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "unknownUser", "PET001", "Carlos", "Luo",
                        "Toronto", "example@email.com",
                        "1234567890", "I love animals."
                );

        interactor.execute(input);

        assertNull(presenter.successData);

        assertEquals(
                "Adopter not found.",
                presenter.errorMessage);

        assertTrue(
                dao.getApplicationsByAdopter("unknownUser").isEmpty());
    }

    @Test
    void failsWhenPetDoesNotExist() {

        SubmitApplicationInputData input =
                new SubmitApplicationInputData(
                        "carlos", "UNKNOWN_PET", "Carlos", "Luo",
                        "Toronto", "example@email.com",
                        "1234567890", "I love animals."
                );

        interactor.execute(input);

        assertNull(presenter.successData);

        assertEquals(
                "Pet not found.",
                presenter.errorMessage);

        assertTrue(dao.getApplicationsByAdopter("carlos").isEmpty());
    }

    @Test
    void handlesUnexpectedBackendFailure() {

        SubmitApplicationDataAccessInterface failingDao = input -> {
            throw new RuntimeException("Unexpected backend error.");
        };

        SubmitApplicationInteractor failingInteractor =
                new SubmitApplicationInteractor(failingDao, presenter);

        failingInteractor.execute(validInput());

        assertNull(presenter.successData);

        assertEquals(
                "Unable to submit application.",
                presenter.errorMessage);
    }
}
