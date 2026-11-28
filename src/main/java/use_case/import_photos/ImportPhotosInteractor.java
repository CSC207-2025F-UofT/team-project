package use_case.import_photos;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Stream;

import entity.Photo;
import entity.Location;
import entity.LocationInfo;
import entity.Trip;
import entity.TripBuilder;
import use_case.IdGeneratorInterface;
import use_case.PhotoAccessException;
import use_case.PhotoAccessInterface;
import use_case.TripAccessException;
import use_case.TripAccessInterface;

public class ImportPhotosInteractor implements ImportPhotosInputBoundary {
    private static final Duration TRIP_TIME_THRESHOLD = Duration.ofHours(48);
    private static final double TRIP_DISTANCE_THRESHOLD = 5004.0;

    private final ImageImporterInterface imageImporter;
    private final GeocoderInterface geocoder;
    private final ReverseGeocoderInterface reverseGeocoder;
    private final PhotoAccessInterface photoAccess;
    private final TripAccessInterface tripAccess;
    private final IdGeneratorInterface idGenerator;
    private final ImportPhotosOutputBoundary presenter;

    public ImportPhotosInteractor(
        ImageImporterInterface imageImporter, GeocoderInterface geocoder,
        ReverseGeocoderInterface reverseGeocoder, PhotoAccessInterface photoAccess,
        TripAccessInterface tripAccess, IdGeneratorInterface idGenerator,
        ImportPhotosOutputBoundary presenter
    ) {
        this.imageImporter = imageImporter;
        this.geocoder = geocoder;
        this.reverseGeocoder = reverseGeocoder;
        this.photoAccess = photoAccess;
        this.tripAccess = tripAccess;
        this.idGenerator = idGenerator;
        this.presenter = presenter;
    }

    private List<Photo> getImportedPhotos(List<String> paths) {
        AtomicInteger successes = new AtomicInteger(0);
        List<String> failedPaths = new ArrayList<>();

        presenter.updateImportView(new ImportPhotosImportOutputData());

        return imageImporter.importImages(paths, new Consumer<ImageImportProgressData>() {
            @Override
            public void accept(ImageImportProgressData progressData) {
                if (progressData.getSuccess()) {
                    successes.incrementAndGet();
                } else {
                    failedPaths.add(progressData.getImagePath());
                }

                presenter.updateImportView(new ImportPhotosImportOutputData(
                    successes.get(), failedPaths, progressData.getTotalImages()
                ));
            }
        });
    }

    private void reverseGeocodePhotos(List<Photo> photos) {
        presenter.updateGeocodeView(new ImportPhotosGeocodeOutputData(photos.size()));

        int successes = 0;
        int failures = 0;
        int skipped = 0;

        for (Photo photo : photos) {
            Location location = photo.getLocation();
            LocationInfo locationInfo = null;

            if (location == null) {
                skipped += 1;

            } else {
                try {
                    locationInfo = reverseGeocoder.getLocationInfo(
                        location.getLatitude(), location.getLongitude()
                    );

                    successes += 1;

                } catch (ReverseGeocodeException e) {
                    failures += 1;
                }
            }

            if (locationInfo != null) {
                location.setInfo(locationInfo);
            }

            presenter.updateGeocodeView(new ImportPhotosGeocodeOutputData(
                photos.size(), successes, failures, skipped
            ));
        }
    }

    private List<Photo> getSortedTripEligiblePhotos(List<Photo> photos, Location exLocation, int exDistance) {
        Stream<Photo> includedPhotoStream = photos.stream()
            .filter(photo -> photo.getLocation() != null && photo.getTime() != null);

        if (exLocation != null) {
            includedPhotoStream = includedPhotoStream
                .filter(p -> p.getLocation().getDistanceFrom(exLocation) > exDistance);
        }

        return includedPhotoStream.sorted().toList();
    }

    private Trip generateTrip(List<Photo> tripPhotos) {
        return new TripBuilder()
            .setId(idGenerator.nextId())
            .setPhotos(tripPhotos)
            .generateTimeRange()
            .generateName()
            .build();
    }

    private static record GenerateTripsResult(List<Trip> newTrips, Map<String, List<Photo>> tripPhotos) {}

    private GenerateTripsResult generateTrips(List<Photo> orderedEligiblePhotos) {
        List<Trip> newTrips = new ArrayList<>();
        Map<String, List<Photo>> tripPhotos = new HashMap<>();
        List<Photo> currentTripPhotos = new ArrayList<>();

        for (Photo photo : orderedEligiblePhotos) {
            if (currentTripPhotos.isEmpty()) {
                currentTripPhotos.add(photo);
                continue;
            }

            Photo lastPhoto = currentTripPhotos.getLast();

            if (
                lastPhoto.getTimeTo(photo).compareTo(TRIP_TIME_THRESHOLD) > 0 ||
                lastPhoto.getLocation().getDistanceFrom(photo.getLocation()) > TRIP_DISTANCE_THRESHOLD
            ) {
                Trip newTrip = generateTrip(currentTripPhotos);
                newTrips.add(newTrip);
                tripPhotos.put(newTrip.getId(), List.copyOf(currentTripPhotos));
                currentTripPhotos.clear();
            }

            currentTripPhotos.add(photo);
        }

        if (!currentTripPhotos.isEmpty()) {
            Trip newTrip = generateTrip(currentTripPhotos);
            newTrips.add(newTrip);
            tripPhotos.put(newTrip.getId(), List.copyOf(currentTripPhotos));
        }

        return new GenerateTripsResult(newTrips, tripPhotos);
    }

    private static record ModifyTripsResult(List<Trip> modifiedTrips, List<Trip> unmergedTrips) {}

    private ModifyTripsResult modifyExistingTrips(GenerateTripsResult result) {
        List<Trip> oldTrips = tripAccess.getTrips();
        List<Trip> unmergedTrips = new ArrayList<>();
        Set<Trip> modifiedTrips = new LinkedHashSet<>();
        Map<String, List<Photo>> tripPhotosCache = new HashMap<>();

        for (Trip newTrip : result.newTrips()) {
            List<Photo> newTripPhotos = result.tripPhotos().get(newTrip.getId());
            Trip tripToMergeWith = null;

            for (Trip oldTrip : oldTrips) {
                if (
                    newTrip.getStartTime().minus(TRIP_TIME_THRESHOLD).isAfter(oldTrip.getEndTime()) ||
                    oldTrip.getStartTime().minus(TRIP_TIME_THRESHOLD).isAfter(newTrip.getEndTime())
                ) {
                    continue;
                }

                List<Photo> oldTripPhotos = tripPhotosCache.get(oldTrip.getId());

                if (oldTripPhotos == null) {
                    oldTripPhotos = photoAccess.getPhotosByTripId(oldTrip.getId());
                    tripPhotosCache.put(oldTrip.getId(), oldTripPhotos);
                }

                Photo firstPhoto = newTripPhotos.getFirst();
                Photo closestToFirst = oldTripPhotos.stream()
                    .filter(p -> p.getLocation() != null && p.getTime() != null)
                    .min(Comparator.comparing(p -> firstPhoto.getTimeTo(p).abs()))
                    .orElse(null);

                if (
                    closestToFirst != null &&
                    firstPhoto.getTimeTo(closestToFirst).abs().compareTo(TRIP_TIME_THRESHOLD) <= 0 &&
                    firstPhoto.getLocation().getDistanceFrom(closestToFirst.getLocation())
                        <= TRIP_DISTANCE_THRESHOLD
                ) {
                    tripToMergeWith = oldTrip;
                    break;
                }

                Photo lastPhoto = newTripPhotos.getLast();
                Photo closestToLast = oldTripPhotos.stream()
                    .filter(p -> p.getLocation() != null && p.getTime() != null)
                    .min(Comparator.comparing(p -> lastPhoto.getTimeTo(p).abs()))
                    .orElse(null);

                if (
                    closestToLast != null &&
                    lastPhoto.getTimeTo(closestToLast).abs().compareTo(TRIP_TIME_THRESHOLD) <= 0 &&
                    lastPhoto.getLocation().getDistanceFrom(closestToLast.getLocation())
                        <= TRIP_DISTANCE_THRESHOLD
                ) {
                    tripToMergeWith = oldTrip;
                    break;
                }
            }

            if (tripToMergeWith == null) {
                unmergedTrips.add(newTrip);

            } else {
                modifiedTrips.add(tripToMergeWith);

                for (Photo photo : newTripPhotos) {
                    tripToMergeWith.addPhoto(photo);
                }
            }
        }

        return new ModifyTripsResult(List.copyOf(modifiedTrips), unmergedTrips);
    }

    public void execute(ImportPhotosInputData inputData) {
        String exLocationDesc = inputData.getExcludeLocationDesc();
        int exDistance = inputData.getExcludeDistance();
        Location exLocation = null;

        if (exLocationDesc != null) {
            try {
                exLocation = geocoder.getLocation(exLocationDesc);

                if (exLocation == null) {
                    presenter.prepareInvalidExclusionView("Location \"" + exLocationDesc + "\" not found");
                    return;
                }

            } catch (GeocodeException e) {
                presenter.prepareInvalidExclusionView(e.getMessage());
                return;
            }
        }

        try {
            List<Photo> photos = getImportedPhotos(inputData.getPaths());
            reverseGeocodePhotos(photos);

            try {
                presenter.preparePhotoSavingView();
                photoAccess.writePhotos(photos);

            } catch (PhotoAccessException e) {
                imageImporter.cleanupImages(photos);
                presenter.preparePhotoSaveFailureView(e.getMessage());

                return;
            }

            presenter.prepareTripGenerationView();

            List<Photo> tripEligiblePhotos = getSortedTripEligiblePhotos(photos, exLocation, exDistance);
            GenerateTripsResult genResult = generateTrips(tripEligiblePhotos);

            List<Trip> modifiedTrips;
            List<Trip> newTrips;

            try {
                ModifyTripsResult modResult = modifyExistingTrips(genResult);

                modifiedTrips = modResult.modifiedTrips();
                newTrips = modResult.unmergedTrips();

            } catch (PhotoAccessException | TripAccessException e) {
                presenter.prepareTripFetchFailureView(e.getMessage());

                return;
            }

            try {
                presenter.prepareTripSavingView();
                tripAccess.writeTrips(Stream.concat(modifiedTrips.stream(), newTrips.stream()).toList());

                presenter.prepareTripSaveSuccessView(new ImportPhotosTripOutputData(
                    tripEligiblePhotos.size(),
                    modifiedTrips.stream().map(Trip::getName).toList(),
                    newTrips.stream().map(Trip::getName).toList()
                ));

            } catch (TripAccessException e) {
                presenter.prepareTripSaveFailureView(e.getMessage());
            }

        } catch (ImageImportException e) {
            presenter.prepareImportFailureView(e.getMessage());
        }
    }
}
