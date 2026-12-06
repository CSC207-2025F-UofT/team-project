package use_case.trip_management;

import java.time.LocalDate;

public class CreateTripOutputData {

    private final String tripId;
    private final String destination;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public CreateTripOutputData(
            String tripId,
            String destination,
            LocalDate startDate,
            LocalDate endDate) {

        this.tripId = tripId;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getTripId() {
        return tripId;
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
}
