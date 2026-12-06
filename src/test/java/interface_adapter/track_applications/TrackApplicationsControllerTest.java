package interface_adapter.track_applications;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import data_access.InMemoryApplicationDataAccessObject;
import entity.Application;
import use_case.track_applications.TrackApplicationsInteractor;

class TrackApplicationsControllerTest {

    @Test
    void controllerShowsTheApplicationsOfTheGivenAdopter() {
        final InMemoryApplicationDataAccessObject applications = new InMemoryApplicationDataAccessObject();
        applications.save(new Application("a1", "alice", "mochi", "House", "Had two cats", "2 adults",
                "me@example.com", "", LocalDate.of(2026, 11, 16)));
        applications.save(new Application("a2", "bob", "tofu", "Flat", "None", "1 adult",
                "bob@example.com", "", LocalDate.of(2026, 11, 17)));
        final TrackApplicationsViewModel viewModel = new TrackApplicationsViewModel();
        final TrackApplicationsController controller = new TrackApplicationsController(
                new TrackApplicationsInteractor(applications, petId -> "Mochi",
                        new TrackApplicationsPresenter(viewModel)));

        controller.execute("alice");

        final List<ApplicationRow> rows = viewModel.getState().getRows();
        assertEquals(1, rows.size());
        assertEquals("a1", rows.get(0).getApplicationId());
        assertEquals("Mochi", rows.get(0).getPetName());
        assertEquals("PENDING", rows.get(0).getStatus());
    }
}
