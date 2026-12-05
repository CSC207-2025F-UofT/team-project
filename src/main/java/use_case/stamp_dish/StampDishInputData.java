package use_case.stamp_dish;

import entities.PlaceType;

/** What the user entered in the Add Stamp form, passed from the controller to the interactor. */
public class StampDishInputData {
    private final String userId;
    private final String dishId;
    private final String dishName;
    private final String country;
    private final String category;
    private final String thumbnailUrl;
    private final String dateText;
    private final PlaceType placeType;
    private final int rating;
    private final String notes;
    private final String restaurantName;

    /**
     * Creates the input data.
     *
     * @param userId the logged-in user's id
     * @param dishId TheMealDB id, or an empty string for a manual dish
     * @param dishName the dish's name
     * @param country the dish's ISO alpha-3 country code
     * @param category TheMealDB category, or an empty string for a manual dish
     * @param thumbnailUrl link to the dish's photo, or an empty string for a manual dish
     * @param dateText the date the user ate the dish, as typed (YYYY-MM-DD)
     * @param placeType where the user ate the dish
     * @param rating the user's rating of the dish
     * @param notes the user's notes, may be empty
     * @param restaurantName the restaurant's name, may be empty
     */
    public StampDishInputData(
            String userId,
            String dishId,
            String dishName,
            String country,
            String category,
            String thumbnailUrl,
            String dateText,
            PlaceType placeType,
            int rating,
            String notes,
            String restaurantName) {
        this.userId = userId;
        this.dishId = dishId;
        this.dishName = dishName;
        this.country = country;
        this.category = category;
        this.thumbnailUrl = thumbnailUrl;
        this.dateText = dateText;
        this.placeType = placeType;
        this.rating = rating;
        this.notes = notes;
        this.restaurantName = restaurantName;
    }

    /**
     * Returns the logged-in user's id.
     *
     * @return the logged-in user's id
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Returns the dish's TheMealDB id.
     *
     * @return the dish's TheMealDB id, or an empty string for a manual dish
     */
    public String getDishId() {
        return dishId;
    }

    /**
     * Returns the dish's name.
     *
     * @return the dish's name
     */
    public String getDishName() {
        return dishName;
    }

    /**
     * Returns the dish's country code.
     *
     * @return the dish's ISO alpha-3 country code
     */
    public String getCountry() {
        return country;
    }

    /**
     * Returns the dish's TheMealDB category.
     *
     * @return the dish's category, or an empty string for a manual dish
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns the link to the dish's photo.
     *
     * @return the link to the dish's photo, or an empty string for a manual dish
     */
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    /**
     * Returns the date the user ate the dish, as typed.
     *
     * @return the date text, expected as YYYY-MM-DD
     */
    public String getDateText() {
        return dateText;
    }

    /**
     * Returns where the user ate the dish.
     *
     * @return where the user ate the dish
     */
    public PlaceType getPlaceType() {
        return placeType;
    }

    /**
     * Returns the user's rating of the dish.
     *
     * @return the user's rating of the dish
     */
    public int getRating() {
        return rating;
    }

    /**
     * Returns the user's notes.
     *
     * @return the user's notes, may be empty
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Returns the restaurant's name.
     *
     * @return the restaurant's name, may be empty
     */
    public String getRestaurantName() {
        return restaurantName;
    }
}
