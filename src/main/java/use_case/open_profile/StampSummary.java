package use_case.open_profile;

import java.time.LocalDate;

/**
 * One dish stamp as the Profile needs it: plain data, so the outer layers never see the DishStamp
 * entity.
 */
public class StampSummary {

    private final String stampId;
    private final String dishName;
    private final LocalDate date;
    private final String place;
    private final String restaurantName;
    private final int rating;
    private final String notes;

    /**
     * Creates the summary of one stamp, ready to show in the stamp log.
     *
     * @param stampId the stamp's ID (used to delete it)
     * @param dishName the dish's name
     * @param date the day the dish was eaten
     * @param place where it was eaten, e.g. "HOME" or "RESTAURANT"
     * @param restaurantName the restaurant's name, or null
     * @param rating the rating, 1 to 5
     * @param notes the user's notes, or null
     */
    public StampSummary(
            String stampId,
            String dishName,
            LocalDate date,
            String place,
            String restaurantName,
            int rating,
            String notes) {
        this.stampId = stampId;
        this.dishName = dishName;
        this.date = date;
        this.place = place;
        this.restaurantName = restaurantName;
        this.rating = rating;
        this.notes = notes;
    }

    public String getStampId() {
        return stampId;
    }

    public String getDishName() {
        return dishName;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getPlace() {
        return place;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public int getRating() {
        return rating;
    }

    public String getNotes() {
        return notes;
    }
}
