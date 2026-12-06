package entity;

import java.time.LocalDate;
import java.time.LocalTime;

public class Activity {

    private final String activityId;
    private final String tripId;
    private final String name;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final String location;
    private final String description;

    public Activity(
            String activityId,
            String tripId,
            String name,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String location,
            String description) {

        if (activityId == null || activityId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity ID cannot be empty.");
        }

        if (tripId == null || tripId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Trip ID cannot be empty.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity name cannot be empty.");
        }

        if (date == null) {
            throw new IllegalArgumentException(
                    "Activity date cannot be null.");
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Activity times cannot be null.");
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time.");
        }

        this.activityId = activityId;
        this.tripId = tripId;
        this.name = name.trim();
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location == null
                ? "" : location.trim();
        this.description = description == null
                ? "" : description.trim();
    }

    public String getActivityId() {
        return activityId;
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
