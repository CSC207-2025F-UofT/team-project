package view;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import view.components.ThumbnailCache;

import interface_adapter.load_photos.LoadPhotoController;
import interface_adapter.load_photos.PhotoImageViewModel;
import interface_adapter.manipulate_trips.ManipulateTripsController;
import interface_adapter.manipulate_trips.TripListItem;
import interface_adapter.manipulate_trips.TripListViewModel;

class TripListViewTest {
    private TripListViewModel viewModel;
    private TripListView view;

    @BeforeEach
    void setUp() {
        viewModel = new TripListViewModel();
        view = new TripListView(viewModel,
            new ThumbnailCache(64, 10, new PhotoImageViewModel(), new LoadPhotoController(input -> {
            })));
    }

    private void publish(List<TripListItem> items, String error) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            viewModel.getState().setItems(items);
            viewModel.getState().setErrorMessage(error);
            viewModel.firePropertyChanged();
        });
    }

    @Test
    void rendersItems() throws Exception {
        publish(List.of(new TripListItem("t", "Trip", "1 May 2025", "X · 1 photo", null)), null);

        assertEquals(1, view.getListModel().size());
        assertFalse(view.getMessageLabel().isVisible());
    }

    @Test
    void showsEmptyMessage() throws Exception {
        publish(List.of(), null);

        assertTrue(view.getMessageLabel().isVisible());
        assertEquals(TripListView.EMPTY_MESSAGE, view.getMessageLabel().getText());
    }

    @Test
    void showsErrorMessage() throws Exception {
        publish(List.of(), "Couldn't load trips: boom");

        assertTrue(view.getMessageLabel().isVisible());
        assertEquals("Couldn't load trips: boom", view.getMessageLabel().getText());
    }

    @Test
    void activationListsTrips() {
        RecordingTripsInteractor interactor = new RecordingTripsInteractor();
        view.setManipulateTripsController(new ManipulateTripsController(interactor));

        view.onActivated();

        assertEquals(1, interactor.listCalls);
    }

    @Test
    void openTripViewsThatTrip() {
        RecordingTripsInteractor interactor = new RecordingTripsInteractor();
        view.setManipulateTripsController(new ManipulateTripsController(interactor));
        view.requestMerge(List.of("t1", "t2"));

        assertEquals(List.of("t1", "t2"), interactor.merged.getTripIds());
    }
}
