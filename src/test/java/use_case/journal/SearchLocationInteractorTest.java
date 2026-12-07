package use_case.journal;

import entity.Location;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class SearchLocationInteractorTest {

    private static final Location CN_TOWER = new Location("CN Tower, Toronto", 43.64, -79.39);
    private static final byte[] MAP = {1, 2, 3};

    private final TestPresenter presenter = new TestPresenter();

    @Test
    void testFindsPlaceAndMap() {
        search(new FakeMapGateway(CN_TOWER, false, false), "CN Tower");

        assertNull(presenter.errorMessage);
        assertEquals("CN Tower, Toronto", presenter.successData.getName());
        assertEquals(43.64, presenter.successData.getLatitude());
        assertEquals(-79.39, presenter.successData.getLongitude());
        assertArrayEquals(MAP, presenter.successData.getMapImage());
    }

    @Test
    void testPlaceIsKeptWhenMapFails() {
        search(new FakeMapGateway(CN_TOWER, false, true), "CN Tower");

        assertNull(presenter.errorMessage);
        assertEquals("CN Tower, Toronto", presenter.successData.getName());
        assertNull(presenter.successData.getMapImage());
    }

    @Test
    void testPlaceNotFound() {
        search(new FakeMapGateway(null, false, false), "  zzqx  ");

        assertEquals("Could not find zzqx.", presenter.errorMessage);
        assertNull(presenter.successData);
    }

    @Test
    void testEmptyQuery() {
        search(new FakeMapGateway(CN_TOWER, false, false), "   ");

        assertEquals("Type a place to search for.", presenter.errorMessage);
    }

    @Test
    void testServiceErrorIsShown() {
        search(new FakeMapGateway(CN_TOWER, true, false), "CN Tower");

        assertEquals("Could not reach the map service.", presenter.errorMessage);
        assertNull(presenter.successData);
    }

    private void search(MapGateway mapGateway, String query) {
        new SearchLocationInteractor(mapGateway, presenter)
                .execute(new SearchLocationInputData(query));
    }

    private static class FakeMapGateway implements MapGateway {

        private final Location place;
        private final boolean searchFails;
        private final boolean mapFails;

        FakeMapGateway(Location place, boolean searchFails, boolean mapFails) {
            this.place = place;
            this.searchFails = searchFails;
            this.mapFails = mapFails;
        }

        @Override
        public Location findPlace(String query) throws IOException {
            if (searchFails) {
                throw new IOException("Could not reach the map service.");
            }
            return place;
        }

        @Override
        public byte[] getMapImage(Location location) throws IOException {
            if (mapFails) {
                throw new IOException("Map unavailable.");
            }
            return MAP;
        }
    }

    private static class TestPresenter implements SearchLocationOutputBoundary {

        private SearchLocationOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(SearchLocationOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
