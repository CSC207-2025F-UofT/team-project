package interface_adapter.submit_application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import data_access.InMemoryApplicationDataAccessObject;
import entity.Application;
import entity.ApplicationStatus;
import use_case.submit_application.SubmitApplicationInteractor;
import use_case.submit_application.SubmitApplicationPetDataAccessInterface;

class SubmitApplicationControllerTest {

    @Test
    void controllerPassesEveryAnswerToTheUseCase() {
        final InMemoryApplicationDataAccessObject applications = new InMemoryApplicationDataAccessObject();
        final SubmitApplicationPetDataAccessInterface pets = new SubmitApplicationPetDataAccessInterface() {
            @Override
            public boolean isAvailable(String petId) {
                return true;
            }

            @Override
            public String getPetName(String petId) {
                return "Mochi";
            }
        };
        final SubmitApplicationViewModel viewModel = new SubmitApplicationViewModel();
        final SubmitApplicationController controller = new SubmitApplicationController(
                new SubmitApplicationInteractor(applications, pets, new SubmitApplicationPresenter(viewModel)));

        controller.execute("alice", "mochi", "House", "Had two cats", "2 adults", "me@example.com",
                "I work from home");

        final List<Application> saved = applications.getApplicationsByAdopter("alice");
        assertEquals(1, saved.size());
        final Application application = saved.get(0);
        assertEquals("mochi", application.getPetId());
        assertEquals("House", application.getHousingType());
        assertEquals("Had two cats", application.getPetExperience());
        assertEquals("2 adults", application.getHouseholdMembers());
        assertEquals("me@example.com", application.getContactInfo());
        assertEquals("I work from home", application.getNote());
        assertEquals(ApplicationStatus.PENDING, application.getStatus());
        assertEquals("", viewModel.getState().getError());
    }
}
