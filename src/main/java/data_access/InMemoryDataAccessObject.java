package data_access;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import entity.Photo;
import entity.Trip;
import use_case.PhotoAccessException;
import use_case.PhotoAccessInterface;
import use_case.TripAccessException;
import use_case.TripAccessInterface;

/**
 * In-memory storage for trips and photos. Implements each use case's
 * data-access interface as those use cases are added.
 */
public class InMemoryDataAccessObject implements PhotoAccessInterface, TripAccessInterface {
    private final Map<String, Photo> photos = new HashMap<>();
    private final Map<String, Trip> trips = new LinkedHashMap<>();
    private boolean photoReadFailMode = false;
    private boolean photoWriteFailMode = false;
    private boolean tripReadFailMode = false;
    private boolean tripWriteFailMode = false;

    @Override
    public Photo getPhotoById(String id) {
        if (photoReadFailMode) throw new PhotoAccessException("Photo read failed");

        return photos.get(id);
    }

    @Override
    public List<Photo> getPhotos() {
        if (photoReadFailMode) throw new PhotoAccessException("Photo read failed");

        return new ArrayList<>(photos.values());
    }

    @Override
    public List<Photo> getPhotosByTripId(String tripId) {
        if (photoReadFailMode) throw new PhotoAccessException("Photo read failed");

        Trip trip = trips.get(tripId);
        if (trip == null) return List.of();

        return trip.getPhotoIds().stream().map(photos::get).filter(Objects::nonNull).toList();
    }

    @Override
    public void writePhoto(Photo photo) {
        if (photoWriteFailMode) throw new PhotoAccessException("Photo write failed");

        photos.put(photo.getId(), photo);
    }

    @Override
    public void writePhotos(List<Photo> toWrite) {
        if (photoWriteFailMode) throw new PhotoAccessException("Photo write failed");

        toWrite.forEach(this::writePhoto);
    }

    @Override 
    public Trip getTripById(String id) {
        if (tripReadFailMode) throw new TripAccessException("Trip read failed");

        return trips.get(id);
    }

    @Override
    public List<Trip> getTrips() {
        if (tripReadFailMode) throw new TripAccessException("Trip read failed");

        return new ArrayList<>(trips.values());
    }

    @Override 
    public void writeTrip(Trip trip) {
        if (tripWriteFailMode) throw new TripAccessException("Trip write failed");

        trips.put(trip.getId(), trip);
    }

    @Override 
    public void writeTrips(List<Trip> toWrite) {
        if (tripWriteFailMode) throw new TripAccessException("Trip write failed");

        toWrite.forEach(this::writeTrip);
    }

    @Override
    public void deleteTripById(String tripId) {
        if (tripWriteFailMode) throw new TripAccessException("Trip write failed");

        trips.remove(tripId);
    }

    public void setPhotoReadFailMode(boolean mode) {
        photoReadFailMode = mode;
    }

    public void setPhotoWriteFailMode(boolean mode) {
        photoWriteFailMode = mode;
    }

    public void setTripReadFailMode(boolean mode) {
        tripReadFailMode = mode;
    }

    public void setTripWriteFailMode(boolean mode) {
        tripWriteFailMode = mode;
    }
}
