package use_case.trip_memories;

import entity.Trip;
import use_case.trip_management.TripGateway;
import use_case.write_journal_entry.WriteJournalEntryInputBoundary;
import use_case.write_journal_entry.WriteJournalEntryInputData;
import use_case.write_journal_entry.WriteJournalEntryOutputBoundary;

import java.util.function.Supplier;

public class AuthorizedJournalEntryInteractor implements WriteJournalEntryInputBoundary {

  private final WriteJournalEntryInputBoundary delegate;
  private final TripGateway tripGateway;
  private final Supplier<String> currentUserId;
  private final WriteJournalEntryOutputBoundary presenter;

  public AuthorizedJournalEntryInteractor(
      WriteJournalEntryInputBoundary delegate,
      TripGateway tripGateway,
      Supplier<String> currentUserId,
      WriteJournalEntryOutputBoundary presenter) {

    this.delegate = delegate;
    this.tripGateway = tripGateway;
    this.currentUserId = currentUserId;
    this.presenter = presenter;
  }

  @Override
  public void execute(WriteJournalEntryInputData input) {

    if (input == null
        || input.getTripId() == null
        || input.getTripId().trim().isEmpty()) {

      presenter.prepareFailView("Please select a trip.");
      return;
    }

    String userId = currentUserId.get();

    if (userId == null || userId.trim().isEmpty()) {
      presenter.prepareFailView(
          "Please log in first.");
      return;
    }

    final Trip trip;

    try {
      trip = tripGateway.findById(input.getTripId());
    } catch (RuntimeException e) {
      presenter.prepareFailView(
          "Unable to verify trip ownership.");
      return;
    }

    if (trip == null
        || !userId.equals(trip.getUserId())) {

      presenter.prepareFailView("You cannot write to this trip.");
      return;
    }
    // Only authorized requests reach Jeff's
    // existing journal-saving interactor.
    delegate.execute(input);
  }
}
