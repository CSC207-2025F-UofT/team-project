package use_case.journal;

import entity.JournalEntry;
import entity.Location;
import entity.Trip;
import use_case.trip_management.TripGateway;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Use Case 1: saves the journal entry for one day of a trip, with up to 3 photos.
 * Also saves the entry's location, if the user tagged one (Use Case 2).
 */
public class WriteJournalEntryInteractor
        implements WriteJournalEntryInputBoundary {

    private static final List<String> IMAGE_TYPES =
            Arrays.asList("jpg", "jpeg", "png", "gif");

    private final JournalGateway journalGateway;
    private final TripGateway tripGateway;
    private final PhotoStorage photoStorage;
    private final WriteJournalEntryOutputBoundary presenter;

    public WriteJournalEntryInteractor(
            JournalGateway journalGateway,
            TripGateway tripGateway,
            PhotoStorage photoStorage,
            WriteJournalEntryOutputBoundary presenter) {

        this.journalGateway = journalGateway;
        this.tripGateway = tripGateway;
        this.photoStorage = photoStorage;
        this.presenter = presenter;
    }

    @Override
    public void execute(WriteJournalEntryInputData inputData) {

        Trip trip = tripGateway.findById(inputData.getTripId());

        if (trip == null) {
            presenter.prepareFailView("Trip not found.");
            return;
        }

        if (!trip.getUserId().equals(inputData.getUserId())) {
            presenter.prepareFailView(
                    "You cannot write in another user's journal.");
            return;
        }

        LocalDate date = inputData.getDate();

        if (date == null
                || date.isBefore(trip.getStartDate())
                || date.isAfter(trip.getEndDate())) {

            presenter.prepareFailView(
                    "Pick a date between " + trip.getStartDate()
                            + " and " + trip.getEndDate() + ".");
            return;
        }

        if (inputData.getText() == null
                || inputData.getText().trim().isEmpty()) {
            presenter.prepareFailView("Write something before saving.");
            return;
        }

        List<String> photoPaths = inputData.getPhotoPaths();

        if (photoPaths.size() > JournalEntry.MAX_PHOTOS) {
            presenter.prepareFailView(
                    "You can attach at most " + JournalEntry.MAX_PHOTOS + " photos.");
            return;
        }

        for (String path : photoPaths) {
            if (!isImage(path)) {
                presenter.prepareFailView(
                        fileName(path) + " is not a supported image (jpg, jpeg, png, gif).");
                return;
            }
        }

        // Copy the photos into app storage so the entry keeps them if the originals move.
        List<String> storedPaths = new ArrayList<>();

        for (String path : photoPaths) {
            try {
                storedPaths.add(photoStorage.store(path));
            } catch (IOException e) {
                presenter.prepareFailView(
                        "Could not save photo " + fileName(path) + ".");
                return;
            }
        }

        JournalEntry entry = new JournalEntry(
                trip.getTripId(), date, inputData.getText());

        for (String path : storedPaths) {
            entry.addPhotoPath(path);
        }

        if (inputData.hasLocation()) {
            try {
                entry.setLocation(new Location(
                        inputData.getLocationName(),
                        inputData.getLatitude(),
                        inputData.getLongitude()));
            } catch (IllegalArgumentException e) {
                presenter.prepareFailView(
                        "That location is not valid. Search for it again.");
                return;
            }
        }

        boolean replacedExisting =
                journalGateway.findByTripAndDate(trip.getTripId(), date) != null;

        try {
            journalGateway.save(entry);
        } catch (RuntimeException e) {
            presenter.prepareFailView("Unable to save journal entry.");
            return;
        }

        presenter.prepareSuccessView(new WriteJournalEntryOutputData(
                date, storedPaths, replacedExisting));
    }

    private static boolean isImage(String path) {

        if (path == null || path.lastIndexOf('.') < 0) {
            return false;
        }

        String extension = path.substring(path.lastIndexOf('.') + 1);
        return IMAGE_TYPES.contains(extension.toLowerCase());
    }

    private static String fileName(String path) {

        if (path == null) {
            return "(missing file)";
        }

        int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return path.substring(slash + 1);
    }
}
