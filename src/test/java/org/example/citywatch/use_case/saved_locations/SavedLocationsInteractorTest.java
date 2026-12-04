package org.example.citywatch.use_case.saved_locations;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.example.citywatch.entity.Bookmark;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.SavedLocation;
import org.example.citywatch.entity.TransitSubscription;
import org.example.citywatch.entity.UserProfile;
import org.example.citywatch.test_support.InMemoryProfileRepository;
import org.example.citywatch.entity.Coordinates;
import org.example.citywatch.use_case.gateway.AddressGeocoder.Match;
import org.example.citywatch.use_case.gateway.DataAccessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class SavedLocationsInteractorTest {
    private InMemoryProfileRepository repository;
    private RecordingOutput output;
    private SavedLocationsInteractor interactor;

    private static final String HOME = "100 Queen St W";
    private static final String WORK = "100 Queen St E";
    private static final String UNIVERSITY = "27 King's College Cir";

    private int lookupCount;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProfileRepository();
        output = new RecordingOutput();
        interactor = new SavedLocationsInteractor(repository, address -> {
            lookupCount++;
            switch (address) {
                case HOME:
                    return List.of(match(HOME, 43.66, -79.39, true),
                            match(WORK, 43.67, -79.38, false));
                case WORK:
                    return List.of(match(WORK, 43.67, -79.38, true));
                case UNIVERSITY:
                    return List.of(match(UNIVERSITY, 43.65, -79.40, true));
                case "100 Queen St":
                    return List.of(match(HOME, 43.66, -79.39, false),
                            match(WORK, 43.67, -79.38, false));
                case "Timeout":
                    throw new DataAccessException("Toronto address lookup timed out. Please retry.");
                default:
                    return List.of();
            }
        }, output);
    }

    @Test
    void loadsAnEmptyList() {
        interactor.load();

        assertNotNull(output.data);
        assertTrue(output.data.locations.isEmpty());
        assertNull(output.error);
    }

    @Test
    void addsAValidLocation() {
        interactor.add(input(" Home ", HOME, "500"));

        SavedLocation saved = savedLocations().get(0);
        assertEquals("Home", saved.getLabel());
        assertEquals(43.66, saved.getCoordinates().getLatitude(), 0.000001);
        assertEquals(-79.39, saved.getCoordinates().getLongitude(), 0.000001);
        assertEquals(500, saved.getRadiusMetres(), 0.000001);
        assertFalse(saved.getId().isBlank());
        assertEquals(1, output.data.locations.size());
        assertEquals(HOME, saved.getAddress());
        assertNull(output.error);
    }

    @Test
    void editsWithoutChangingTheIdOrOtherLocations() {
        interactor.add(input(" Home ", HOME, "500"));
        String id = savedLocations().get(0).getId();

        interactor.add(input("Work", WORK, "200"));
        SavedLocation work = savedLocations().get(1);

        interactor.edit(id, input("University", UNIVERSITY, "1000"));

        SavedLocation edited = savedLocations().get(0);
        assertEquals(id, edited.getId());
        assertEquals("University", edited.getLabel());
        assertEquals(UNIVERSITY, edited.getAddress());
        assertEquals(43.65, edited.getCoordinates().getLatitude(), 0.000001);
        assertEquals(-79.40, edited.getCoordinates().getLongitude(), 0.000001);
        assertEquals(1000, edited.getRadiusMetres(), 0.000001);
        assertSame(work, savedLocations().get(1));
        assertEquals(2, output.data.locations.size());
        assertNull(output.error);
    }

    @Test
    void deletesOnlyTheSelectedLocation() {
        interactor.add(input(" Home ", HOME, "500"));
        String homeId = savedLocations().get(0).getId();

        interactor.add(input("Work", WORK, "200"));
        String workId = savedLocations().get(1).getId();

        interactor.delete(homeId);

        assertEquals(1, savedLocations().size());
        assertEquals(workId, savedLocations().get(0).getId());
        assertEquals(1, output.data.locations.size());
        assertNull(output.error);
    }

    @ParameterizedTest
    @CsvSource({
            "'',100 Queen St W,500",
            "'   ',100 Queen St W,500",
            "Home,'',500",
            "Home,Missing address,500",
            "Home,Timeout,500",
            "Home,100 Queen St W,abc",
            "Home,100 Queen St W,''",
            "Home,100 Queen St W,0",
            "Home,100 Queen St W,-1",
            "Home,100 Queen St W,NaN",
            "Home,100 Queen St W,Infinity"
    })
    void rejectsInvalidAddsAndEdits(String label, String address, String radius) {
        interactor.add(input("Existing", HOME, "100"));
        SavedLocation existing = savedLocations().get(0);
        SavedLocationsInputData invalid = input(label, address, radius);

        interactor.add(invalid);
        assertNotNull(output.error);
        assertEquals(1, savedLocations().size());
        assertSame(existing, savedLocations().get(0));

        interactor.edit(existing.getId(), invalid);
        assertNotNull(output.error);
        assertSame(existing, savedLocations().get(0));
    }

    @Test
    void waitsForAnAddressChoiceAndUsesItWithoutLookingUpAgain() {
        interactor.add(input("Home", "100 Queen St", "500"));

        assertTrue(savedLocations().isEmpty());
        assertEquals(List.of(HOME, WORK), List.of(
                output.choices.get(0).address, output.choices.get(1).address));

        interactor.add(new SavedLocationsInputData(
                "Home", "100 Queen St", "500", output.choices.get(1)));

        assertEquals(WORK, savedLocations().get(0).getAddress());
        assertEquals(1, lookupCount);
    }

    @Test
    void editingOnlyTheRadiusReusesCoordinatesForOldAndNewLocations() throws Exception {
        Coordinates legacyCoordinates = new Coordinates(43.66, -79.39);
        repository.save(UserProfile.empty("local").withSavedLocations(List.of(
                new SavedLocation("legacy", "Legacy", legacyCoordinates, 500))));

        interactor.edit("legacy", input("Legacy", "", "600"));
        assertSame(legacyCoordinates, savedLocations().get(0).getCoordinates());

        interactor.add(input("Home", HOME, "500"));
        SavedLocation home = savedLocations().get(1);
        interactor.edit(home.getId(), input("Home", HOME, "600"));

        assertSame(home.getCoordinates(), savedLocations().get(1).getCoordinates());
        assertEquals(600, savedLocations().get(1).getRadiusMetres(), 0.000001);
        assertEquals(1, lookupCount);
    }

    @Test
    void reportsMissingLocations() {
        interactor.edit("missing", input("Home", HOME, "500"));
        assertNotNull(output.error);

        interactor.delete("missing");
        assertNotNull(output.error);
        assertTrue(savedLocations().isEmpty());
    }

    @Test
    void failedSavesLeaveStoredLocationsUnchanged() {
        interactor.add(input("Home", HOME, "500"));
        SavedLocation original = savedLocations().get(0);
        repository.setFailOnSave(true);

        interactor.edit(original.getId(), input("Changed", WORK, "100"));
        assertNotNull(output.error);
        assertSame(original, savedLocations().get(0));

        interactor.delete(original.getId());
        assertNotNull(output.error);
        assertSame(original, savedLocations().get(0));

        interactor.add(input("Work", WORK, "200"));
        assertNotNull(output.error);
        assertEquals(1, savedLocations().size());
    }

    @Test
    void locationChangesPreserveOtherProfileData() throws Exception {
        IncidentKey key = new IncidentKey(
                IncidentSource.TORONTO_ROAD, "report-1");

        Bookmark bookmark = new Bookmark(
                key,
                Instant.parse("2026-11-17T12:00:00Z"),
                Optional.of("update-1"));

        TransitSubscription subscription = new TransitSubscription(
                TransitSubscription.Type.ROUTE,
                "501",
                "Queen",
                Set.of());

        UserProfile original = UserProfile.empty("test-profile")
                .withTransitSubscriptions(Set.of(subscription))
                .withBookmarks(Map.of(key, bookmark));

        repository.save(original);

        interactor.add(input("Home", HOME, "500"));

        UserProfile updated = repository.load().orElseThrow();

        assertNull(output.error);
        assertEquals(original.getId(), updated.getId());
        assertEquals(1, updated.getSavedLocations().size());
        assertSame(original.getPreferences(), updated.getPreferences());
        assertEquals(original.getTransitSubscriptions(),
                updated.getTransitSubscriptions());
        assertEquals(original.getBookmarks(), updated.getBookmarks());
    }

    private List<SavedLocation> savedLocations() {
        return repository.load()
                .map(UserProfile::getSavedLocations)
                .orElseGet(List::of);
    }

    private static SavedLocationsInputData input(String label, String address, String radius) {
        return new SavedLocationsInputData(label, address, radius, null);
    }

    private static Match match(String address, double latitude, double longitude, boolean exact) {
        return new Match(address, "former Toronto", new Coordinates(latitude, longitude), exact);
    }

    private static final class RecordingOutput
            implements SavedLocationsOutputBoundary {
        private SavedLocationsOutputData data;
        private String error;
        private List<Match> choices = List.of();

        @Override
        public void presentAddressChoices(List<Match> choices) {
            this.choices = List.copyOf(choices);
        }

        @Override
        public void presentLocations(SavedLocationsOutputData output) {
            data = output;
            error = null;
        }

        @Override
        public void presentError(String message) {
            error = message;
        }
    }
}