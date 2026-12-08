package entity;

import java.time.LocalDate;

public class Trip {

    private final String tripId;
    private final String userId;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;

    public Trip(String tripId, String userId,
                String destination, LocalDate startDate,
                LocalDate endDate) {

        if (tripId == null || tripId.trim().isEmpty()) {
            throw new IllegalArgumentException("Trip ID cannot be empty.");
        }

        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }

        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination cannot be empty.");
        }

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Trip dates cannot be null.");
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date.");
        }
        this.tripId = tripId;
        this.userId = userId;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getTripId() {
        return tripId;
    }

    public String getUserId() {
        return userId;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Returns whether the given date falls on or between the trip's start and end dates.
     */
    public boolean isWithinTripDates(LocalDate date) {
        return date != null
                && !date.isBefore(startDate)
                && !date.isAfter(endDate);
    }

    /**
     * Returns the given date if it falls during the trip, otherwise the trip's first day.
     * Screens use this to pick a sensible default date for a new journal entry or activity.
     */
    public LocalDate dateDuringTrip(LocalDate date) {
        return isWithinTripDates(date) ? date : startDate;
    }
}
