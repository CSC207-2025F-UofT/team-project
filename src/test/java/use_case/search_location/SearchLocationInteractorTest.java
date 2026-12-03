package use_case.search_location;

import entity.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SearchLocationInteractorTest {
    private static final Location CN_TOWER = new Location("CN Tower, Toronto, ON, Canada", 43.6426, -79.3871);
    private static final byte[] MAP = {9, 8, 7};

    private FakeMapService mapService;
    private RecordingPresenter presenter;

    @BeforeEach
    void setUp() {
        mapService = new FakeMapService();
        presenter = new RecordingPresenter();
    }

    private void run(String query) {
        new SearchLocationInteractor(mapService, presenter).execute(new SearchLocationInputData(query));
    }

    @Test
    void findsPlaceAndDrawsMap() {
        mapService.place = CN_TOWER;
        mapService.map = MAP;

        run("CN Tower, Toronto");

        assertNull(presenter.error);
        assertEquals("CN Tower, Toronto, ON, Canada", presenter.output.getName());
        assertEquals(43.6426, presenter.output.getLatitude());
        assertEquals(-79.3871, presenter.output.getLongitude());
        assertArrayEquals(MAP, presenter.output.getMapImage());
        assertEquals("CN Tower, Toronto", mapService.lastQuery);
    }

    @Test
    void trimsTheQuery() {
        mapService.place = CN_TOWER;

        run("   CN Tower  ");

        assertEquals("CN Tower", mapService.lastQuery);
    }

    @Test
    void stillSucceedsWhenOnlyTheMapFails() {
        mapService.place = CN_TOWER;
        mapService.mapFails = true;

        run("CN Tower");

        assertNull(presenter.error);
        assertEquals("CN Tower, Toronto, ON, Canada", presenter.output.getName());
        assertNull(presenter.output.getMapImage());
    }

    @Test
    void rejectsEmptyQuery() {
        run("  ");

        assertEquals("Type a place to search for.", presenter.error);
        assertNull(mapService.lastQuery);
    }

    @Test
    void reportsPlaceThatCannotBeFound() {
        mapService.place = null;

        run("Zzyzx Nowhere");

        assertEquals("Could not find Zzyzx Nowhere.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void reportsServiceThatCannotBeReached() {
        mapService.searchFails = true;

        run("CN Tower");

        assertEquals("Could not reach the map service.", presenter.error);
    }

    @Test
    void reportsMissingApiKey() {
        mapService.available = false;

        run("CN Tower");

        assertEquals("Location search is unavailable: no Geoapify API key is set.", presenter.error);
        assertNull(mapService.lastQuery);
    }

    /** Returns canned answers instead of calling Geoapify. */
    private static class FakeMapService implements MapService {
        private boolean available = true;
        private Location place;
        private byte[] map;
        private boolean searchFails;
        private boolean mapFails;
        private String lastQuery;

        @Override
        public boolean isAvailable() {
            return available;
        }

        @Override
        public Location findPlace(String query) throws IOException {
            lastQuery = query;
            if (searchFails) {
                throw new IOException("offline");
            }
            return place;
        }

        @Override
        public byte[] getMapImage(Location location) throws IOException {
            if (mapFails) {
                throw new IOException("offline");
            }
            return map;
        }
    }

    /** Records what the interactor sent to the presenter. */
    private static class RecordingPresenter implements SearchLocationOutputBoundary {
        private SearchLocationOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(SearchLocationOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
