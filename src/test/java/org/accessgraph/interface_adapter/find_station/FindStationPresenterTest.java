package org.accessgraph.interface_adapter.find_station;

import org.accessgraph.use_case.find_station.FindStationOutputData;
import org.accessgraph.use_case.find_station.FindStationOutputData.Listing;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FindStationPresenterTest {
    private final FindStationViewModel viewModel = new FindStationViewModel();
    private final FindStationPresenter presenter = new FindStationPresenter(viewModel);

    private static FindStationOutputData station(String name, Listing listing) {
        String id = name.toLowerCase().replace(' ', '-');
        return new FindStationOutputData(id, name, 43.6453, -79.3806, listing,
                URI.create("https://www.ttc.ca/subway-stations/" + id), LocalDate.of(2026, 11, 9));
    }

    @Test
    void matchesCarryAShortNoteOnAccessibility() {
        List<Object> notified = new ArrayList<>();
        viewModel.addPropertyChangeListener(event -> notified.add(event.getNewValue()));

        presenter.presentMatches(List.of(station("Union", Listing.ACCESSIBLE), station("Summerhill", Listing.LIMITED),
                station("Old Mill", Listing.UNCONFIRMED)));

        FindStationState state = viewModel.getState();
        assertEquals(List.of(state), notified);
        assertNull(state.getCard());
        assertEquals("", state.getMessage());
        assertEquals("union", state.getMatches().get(0).getId());
        assertEquals("Union", state.getMatches().get(0).getName());
        assertEquals("Accessible", state.getMatches().get(0).getNote());
        assertEquals(FindStationState.Standing.ACCESSIBLE, state.getMatches().get(0).getStanding());
        assertEquals("Limited access", state.getMatches().get(1).getNote());
        assertEquals(FindStationState.Standing.LIMITED, state.getMatches().get(1).getStanding());
        assertEquals("Not confirmed", state.getMatches().get(2).getNote());
        assertEquals(FindStationState.Standing.UNCONFIRMED, state.getMatches().get(2).getStanding());
    }

    @Test
    void aStationsCardSaysHowItIsListedWhenThatWasCheckedAndWhatItDoesNotPromise() {
        presenter.presentStation(station("Union", Listing.ACCESSIBLE));

        FindStationState.Card card = viewModel.getState().getCard();
        assertTrue(viewModel.getState().getMatches().isEmpty());
        assertEquals("union", card.getId());
        assertEquals("Union", card.getName());
        assertEquals("Listed as accessible", card.getStatus());
        assertEquals(FindStationState.Standing.ACCESSIBLE, card.getStanding());
        assertTrue(card.getDetail().contains("checked November 9, 2026"), card.getDetail());
        assertTrue(card.getDetail().contains("does not promise"), card.getDetail());
        assertEquals(URI.create("https://www.ttc.ca/subway-stations/union"), card.getSource());
        assertEquals(43.6453, card.getLatitude());
        assertEquals(-79.3806, card.getLongitude());

        presenter.presentStation(station("Summerhill", Listing.LIMITED));
        assertEquals("Listed with limited accessibility", viewModel.getState().getCard().getStatus());
        presenter.presentStation(station("Old Mill", Listing.UNCONFIRMED));
        assertEquals("Accessibility not confirmed", viewModel.getState().getCard().getStatus());
        assertEquals(FindStationState.Standing.UNCONFIRMED, viewModel.getState().getCard().getStanding());
    }

    @Test
    void nothingAndFailuresClearWhatWasShown() {
        presenter.presentStation(station("Union", Listing.ACCESSIBLE));
        presenter.presentFailure("No station has a name like that.");
        assertNull(viewModel.getState().getCard());
        assertEquals("No station has a name like that.", viewModel.getState().getMessage());

        presenter.presentNothing();
        assertNull(viewModel.getState().getCard());
        assertTrue(viewModel.getState().getMatches().isEmpty());
        assertEquals("", viewModel.getState().getMessage());
        assertEquals("", FindStationState.empty().getMessage());
    }
}
