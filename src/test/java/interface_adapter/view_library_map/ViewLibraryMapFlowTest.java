package interface_adapter.view_library_map;

import data_access.LibraryLocationDataAccessObject;
import entity.Library;
import entity.LibraryLocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.view_library_map.ViewLibraryMapInteractor;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewLibraryMapFlowTest {

    private ViewLibraryMapViewModel viewModel;
    private ViewLibraryMapController controller;
    private AtomicInteger stateChanges;

    @BeforeEach
    void setUp() {
        viewModel = new ViewLibraryMapViewModel();
        ViewLibraryMapPresenter presenter = new ViewLibraryMapPresenter(viewModel);
        ViewLibraryMapInteractor interactor =
                new ViewLibraryMapInteractor(presenter, new LibraryLocationDataAccessObject());
        controller = new ViewLibraryMapController(interactor);

        stateChanges = new AtomicInteger();
        viewModel.addPropertyChangeListener(event -> {
            if ("state".equals(event.getPropertyName())) {
                stateChanges.incrementAndGet();
            }
        });
    }

    @Test
    void invalidRequestClearsPreviousMapAndNotifiesView() {
        controller.execute(Library.ROBARTS);
        assertEquals(Library.ROBARTS, viewModel.getMatchedLocation().getLibrary());
        assertTrue(viewModel.getAllLocations().contains(viewModel.getMatchedLocation()));
        assertEquals(1, stateChanges.get());

        controller.execute(null);

        assertNull(viewModel.getMatchedLocation());
        assertTrue(viewModel.getAllLocations().isEmpty());
        assertEquals("No matched library found.", viewModel.getError());
        assertEquals(2, stateChanges.get());
    }

    @Test
    void validRequestRestoresMapAfterError() {
        controller.execute(null);
        assertEquals("No matched library found.", viewModel.getError());

        controller.execute(Library.GERSTEIN);

        LibraryLocation matchedLocation = viewModel.getMatchedLocation();
        assertEquals(Library.GERSTEIN, matchedLocation.getLibrary());
        assertTrue(viewModel.getAllLocations().contains(matchedLocation));
        assertNull(viewModel.getError());
        assertEquals(2, stateChanges.get());
    }
}
