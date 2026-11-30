package org.example.citywatch.use_case.road_dashboard;

import org.example.citywatch.entity.Coordinates;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.SavedLocation;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.UserPreferences;
import org.example.citywatch.entity.UserProfile;
import org.example.citywatch.use_case.gateway.DataAccessException;
import org.example.citywatch.use_case.gateway.IncidentCache;
import org.example.citywatch.use_case.gateway.IncidentSnapshot;
import org.example.citywatch.use_case.gateway.ProfileRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;

public class NearbyRoadRestrictionFilter {
    private static final double EARTH_RADIUS_METERS = 6_317_000;
    private final IncidentCache cache;
    private final ProfileRepository profileRepository;

    public NearbyRoadRestrictionFilter(IncidentCache cache, ProfileRepository profileRepository) {
        this.cache = cache;
        this.profileRepository = profileRepository;
    }

    public List<NearbyRoadRestrictionMatch> findMatches(Optional<String> selectedLocationId, Optional<String> selectedCategory, Instant now)
        throws DataAccessException {
        // Profile Holds user's saved locations and preferences
        // Latest Snapshot contains restrictions currently listed by Toronto
        Optional<UserProfile> profile = profileRepository.load();
        Optional<IncidentSnapshot> snapshot = cache.getLatestSnapshot(IncidentSource.TORONTO_ROAD);

        // Returns Empty list if there is no profile or road snapshot - nothing to match
        if (profile.isEmpty() || snapshot.isEmpty()) {
            return List.of();
        }


        // If user selected a certain location then check that location only
        // otherwise check all saved locations if nothing was picked
        List<SavedLocation> locations = new ArrayList<>();
        for (SavedLocation location : profile.get().getSavedLocations()) {
            if (selectedLocationId.isEmpty() || selectedLocationId.get().equals(location.getId())) {
                locations.add(location);
            }
        }

        // Only save reports for selected category and the saved prefernces
        // Narrows downs the reports for which we have to check distance for
        UserPreferences preferences = profile.get().getPreferences();
        List<Incident> reports = new ArrayList<>();

        for (Incident incident : snapshot.get().getIncidents()) {
            if (matchesPrefernces(incident, selectedCategory, preferences, now)){
                reports.add(incident);
            }
        }

        // Distance filter just checks each eligible locations radius and
        // returns one match per report -- closest qualifying location
        return filterByDistance(reports, locations);
    }

    private static boolean matchesPrefernces(Incident incident, Optional<String> selectedCategory, UserPreferences preferences, Instant now) {
        Optional<String> category = incident.getCategory();

        //  Checks for the exact category
        // Any incident with no category fails
        if (selectedCategory.isPresent() && !selectedCategory.equals(category)) {
            return false;
        }

        if (!preferences.getCategories().isEmpty() && category.filter(preferences::acceptsCategory).isEmpty()) {
            return false;
        }

        // Report can be old but recently updated, use updated time when
        // toronto supplies it otherwise use the original reported time
        Optional<Instant> timestamp = incident.getSourceUpdatedAt().or(incident::getReportedAt);
        if (timestamp.isEmpty()) {
            // userpreference decides wheather reports of unknown age appear
            return preferences.getIncludeUnknownTimes();
        }

        // Passing in 'now' lets tests use a fixed time. A report exactly as old
        // as the limit still qualifies
        Duration age = Duration.between(timestamp.get(), now);
        return preferences.getMaximumAge().map(maximumAge -> age.compareTo(maximumAge) <= 0).orElse(true);

    }


    public List<NearbyRoadRestrictionMatch> filterByDistance(List<Incident> incidents, List<SavedLocation> locations) {
        List<NearbyRoadRestrictionMatch> matches = new ArrayList<>();

        for (Incident incident : incidents) {
            var coordinates = incident.getCoordinates();
            if (coordinates.isEmpty()){
                continue;
            }

            NearbyRoadRestrictionMatch closest = null;
            for  (SavedLocation location : locations) {
                double distance = distanceMetres(coordinates.get(), location.getCoordinates());
                if (distance > location.getRadiusMetres()){
                    continue;
                }
                if (closest == null || isCloser(location, distance, closest)) {
                    closest = new NearbyRoadRestrictionMatch(incident, location, distance);
                }
            }
            if (closest != null) {
                matches.add(closest);
            }
        }
        return List.copyOf(matches);
    }

    private static boolean isCloser(SavedLocation location, double distance, NearbyRoadRestrictionMatch closest) {
        int byDistance = Double.compare(distance, closest.getDistanceMetres());
        return byDistance < 0 || (byDistance == 0 && location.getId().compareTo(closest.getMatchedLocation().getId()) < 0);
    }

    static double distanceMetres(Coordinates first, Coordinates second) {
        double firstLat = Math.toRadians(first.getLatitude());
        double secondLat = Math.toRadians(second.getLatitude());

        double deltaLat = secondLat - firstLat;
        double deltaLon = Math.toRadians(second.getLongitude() - first.getLongitude());

        double halfLat = Math.sin(deltaLat / 2);
        double halfLon = Math.sin(deltaLon / 2);

        double a = halfLat * halfLat
                + Math.cos(firstLat) * Math.cos(secondLat) * halfLon * halfLon;

        return 2 * EARTH_RADIUS_METERS * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }
}