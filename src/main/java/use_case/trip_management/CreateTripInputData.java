package use_case.trip_management;

import java.time.LocalDate;

public class CreateTripInputData {

    private final String userId;
    private final String destination;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public CreateTripInputData(
            String userId,
            String destination,
            LocalDate startDate,
            LocalDate endDate) {

        this.userId = userId;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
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
}

