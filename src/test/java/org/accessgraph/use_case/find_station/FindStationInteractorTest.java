package org.accessgraph.use_case.find_station;

import org.accessgraph.entity.Station;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** The interactor is tested with a fake station list and a fake presenter: no Swing, no files. */
class FindStationInteractorTest {
    private static final LocalDate CHECKED = LocalDate.of(2026, 11, 9);
    private final FakePresenter presenter = new FakePresenter();

    private static final class FakePresenter implements FindStationOutputBoundary {
        private List<FindStationOutputData> matches;
        private FindStationOutputData station;
        private String failure;
        private int nothing;

        @Override public void presentMatches(List<FindStationOutputData> found) { matches = found; }
        @Override public void presentStation(FindStationOutputData shown) { station = shown; }
        @Override public void presentNothing() { nothing++; }
        @Override public void presentFailure(String message) { failure = message; }

        List<String> names() {
            return matches.stream().map(FindStationOutputData::getName).collect(Collectors.toList());
        }
    }

    private static Station station(String id, String name, Station.Accessibility accessibility) {
        return new Station(id, name, 43.6 + id.length() / 100.0, -79.4, accessibility,
                URI.create("https://www.ttc.ca/subway-stations/" + id), CHECKED);
    }

    private static List<Station> stations() {
        List<Station> stations = new ArrayList<>();
        for (String name : List.of("Union", "St Andrew", "St Clair", "St Clair West", "St George", "St Patrick",
                "Dundas West", "Eglinton West", "Finch West", "Castle Frank", "Museum", "Christie")) {
            stations.add(station(name.toLowerCase().replace(' ', '-'), name, Station.Accessibility.CONFIRMED));
        }
        stations.add(station("summerhill", "Summerhill", Station.Accessibility.LIMITED));
        stations.add(station("old-mill", "Old Mill", Station.Accessibility.UNKNOWN));
        return stations;
    }

    private FindStationInteractor interactor() { return new FindStationInteractor(FindStationInteractorTest::stations, presenter); }

    @Test
    void namesThatStartWithWhatWasTypedComeFirst() {
        interactor().search("st");

        // The five names beginning with "St" in alphabetical order, then one that only contains it.
        assertEquals(List.of("St Andrew", "St Clair", "St Clair West", "St George", "St Patrick", "Castle Frank"),
                presenter.names());
        assertEquals(FindStationInteractor.MOST_MATCHES, presenter.matches.size());
    }

    @Test
    void aLaterWordThatStartsWithItComesBeforeAMereMention() {
        interactor().search("we");

        assertEquals(List.of("Dundas West", "Eglinton West", "Finch West", "St Clair West"), presenter.names());
    }

    @Test
    void capitalsPunctuationAndSpacingDoNotMatter() {
        interactor().search("  ST. cLaIr  ");
        assertEquals(List.of("St Clair", "St Clair West"), presenter.names());

        interactor().search("old-mill");
        assertEquals(List.of("Old Mill"), presenter.names());
    }

    @Test
    void anEmptySearchShowsNothingAndAnUnmatchedOneSaysSo() {
        interactor().search("   ");
        assertEquals(1, presenter.nothing);
        assertNull(presenter.matches);

        interactor().search(null);
        assertEquals(2, presenter.nothing);

        interactor().search("zzz");
        assertEquals("No station has a name like that.", presenter.failure);
        assertNull(presenter.matches);
    }

    @Test
    void choosingAStationShowsWhatIsKnownAboutIt() {
        interactor().choose("summerhill");

        assertEquals("Summerhill", presenter.station.getName());
        assertEquals(FindStationOutputData.Listing.LIMITED, presenter.station.getListing());
        assertEquals(CHECKED, presenter.station.getCheckedOn());
        assertEquals(URI.create("https://www.ttc.ca/subway-stations/summerhill"), presenter.station.getSource());
        assertEquals(-79.4, presenter.station.getLongitude());
        assertEquals(43.7, presenter.station.getLatitude(), 1e-9);

        interactor().choose("old-mill");
        assertEquals(FindStationOutputData.Listing.UNCONFIRMED, presenter.station.getListing());
        interactor().choose("union");
        assertEquals(FindStationOutputData.Listing.ACCESSIBLE, presenter.station.getListing());
    }

    @Test
    void anUnknownStationOrAnUnreadableListIsReported() {
        interactor().choose("atlantis");
        assertEquals("That station is not in the station list.", presenter.failure);

        StationDirectory broken = () -> { throw new IOException("disk"); };
        new FindStationInteractor(broken, presenter).search("union");
        assertEquals("The station list could not be read.", presenter.failure);
        presenter.failure = null;
        new FindStationInteractor(broken, presenter).choose("union");
        assertEquals("The station list could not be read.", presenter.failure);
    }

    @Test
    void dismissingPutsTheSearchAway() {
        interactor().dismiss();

        assertEquals(1, presenter.nothing);
    }
}
