package use_case.activity_scheduling;

import java.time.LocalDate;
import java.time.LocalTime;

public class CreateActivityInputData {

    private final String userId;
    private final String tripId;
    private final String name;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final String location;
    private final String description;

    public CreateActivityInputData(
            String userId,
            String tripId,
            String name,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String location,
            String description) {

        this.userId = userId;
        this.tripId = tripId;
        this.name = name;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.description = description;
    }

    public String getUserId() {
        return userId;
    }

    public String getTripId() {
        return tripId;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }
}
