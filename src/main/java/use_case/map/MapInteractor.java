package use_case.map;

import java.util.List;

import use_case.PhotoAccessException;
import use_case.PhotoAccessInterface;
import use_case.TripAccessException;
import use_case.TripAccessInterface;
import use_case.map.input_data.SelectWaypointInputData;
import use_case.map.input_data.SelectedTripInputData;
import use_case.map.output_data.*;

import entity.Photo;
import entity.Trip;

public class MapInteractor implements MapInputBoundary {

    private final TripAccessInterface tripDataAccess;
    private final PhotoAccessInterface photoDataAccess;
    private final MapOutputBoundary presenter;

    public MapInteractor(TripAccessInterface tripDataAccess, PhotoAccessInterface photoDataAccess,
        MapOutputBoundary presenter) {
        this.tripDataAccess = tripDataAccess;
        this.photoDataAccess = photoDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void updateTripOptions() {
        try {
            List<Trip> trips = tripDataAccess.getTrips();
            List<TripSummary> summaries = trips.stream().map(trip -> new TripSummary(trip.getId(), trip.getName()))
                .toList();

            presenter.presentTripOptions(new TripOptionsOutputData(summaries));
        } catch (TripAccessException e) {
            presenter.presentError("Could not load the Trip options: " + e.getMessage());
        }
    }

    @Override
    public void selectTrip(SelectedTripInputData input) {
        if (input.tripId() == null) {
            showAllTrips();
        } else {
            showTrip(input.tripId());

        }
    }

    @Override
    public void selectWaypoint(SelectWaypointInputData input) {

        try {
            Trip trip = tripDataAccess.getTripById(input.tripId());
            Photo photo = photoDataAccess.getPhotoById(input.photoId());

            presenter.presentLocationDetails(
                new LocationDetailsOutputData(input.photoId(), trip.getName(), photo.getLocation().getLatitude(),
                    photo.getLocation().getLongitude(), photo.getLocation().getInfo().getCountry(), photo.getTime()));
        } catch (TripAccessException | PhotoAccessException e) {
            presenter.presentError("Could not the location: " + e.getMessage());
        }
    }

    private void showTrip(String selectedTripId) {
        try {
            Trip selectedTrip = tripDataAccess.getTripById(selectedTripId);

            List<TripRoute> routes = List.of(routeOf(selectedTrip));

            presenter.presentMap(
                    new MapOutputData(routes, new TripSummary(selectedTrip.getId(), selectedTrip.getName())));
        } catch (TripAccessException | PhotoAccessException e) {
            presenter.presentError("Could not load the map: " + e.getMessage());
        }
    }

    private void showAllTrips() {
        try {
            List<Trip> trips = tripDataAccess.getTrips();

            List<TripRoute> routes = trips.stream().map(this::routeOf).toList();

            presenter.presentMap(new MapOutputData(routes, new TripSummary(null, "All")));
        } catch (TripAccessException | PhotoAccessException e) {
            presenter.presentError("Could not load the map: " + e.getMessage());
        }
    }

    private TripRoute routeOf(Trip trip) {
        return new TripRoute(trip.getId(), pointsOf(trip));
    }

    private List<TripPoint> pointsOf(Trip trip) {
        return photoDataAccess.getPhotosByTripId(trip.getId()).stream()
                .filter(photo -> photo.getLocation() != null)
                .sorted()
                .map(photo -> new TripPoint(trip.getId(), photo.getId(), photo.getLocation().getLatitude(),
                        photo.getLocation().getLongitude()))
                .toList();
    }
}
