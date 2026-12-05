package interface_adapter.world_map;

import java.util.List;

/**
 * What the world map shows for one country, already formatted by the presenter so the view only
 * displays text.
 */
public final class CountrySummary {
    /** The summary for a country with no dish stamps. */
    public static final CountrySummary UNTRIED = new CountrySummary(List.of(), "", "", "");

    private final List<StampLine> stamps;
    private final String averageRating;
    private final String firstTried;
    private final String lastTried;

    /**
     * Creates a summary.
     *
     * @param stamps the country's stamps, in the order they were recorded
     * @param averageRating e.g. "4.50 / 5", or an empty string if untried
     * @param firstTried the first date a dish was tried, or an empty string if untried
     * @param lastTried the latest date a dish was tried, or an empty string if untried
     */
    public CountrySummary(
            List<StampLine> stamps, String averageRating, String firstTried, String lastTried) {
        this.stamps = List.copyOf(stamps);
        this.averageRating = averageRating;
        this.firstTried = firstTried;
        this.lastTried = lastTried;
    }

    /**
     * Returns the country's stamps.
     *
     * @return the stamps, in the order they were recorded
     */
    public List<StampLine> getStamps() {
        return stamps;
    }

    /**
     * Returns how many dish stamps the country has.
     *
     * @return the number of stamps
     */
    public int getStampCount() {
        return stamps.size();
    }

    /**
     * Returns the average rating.
     *
     * @return e.g. "4.50 / 5", or an empty string if untried
     */
    public String getAverageRating() {
        return averageRating;
    }

    /**
     * Returns the first date a dish was tried.
     *
     * @return the date as text, or an empty string if untried
     */
    public String getFirstTried() {
        return firstTried;
    }

    /**
     * Returns the latest date a dish was tried.
     *
     * @return the date as text, or an empty string if untried
     */
    public String getLastTried() {
        return lastTried;
    }

    /** One stamp, as shown in the side panel. */
    public static final class StampLine {
        private final String dishName;
        private final String date;
        private final String rating;
        private final String place;
        private final String restaurantName;
        private final String notes;

        /**
         * Creates a stamp line.
         *
         * @param dishName the dish's name
         * @param date the date it was eaten
         * @param rating e.g. "5/5"
         * @param place e.g. "Restaurant"
         * @param restaurantName the restaurant, or an empty string
         * @param notes the user's notes, or an empty string
         */
        public StampLine(
                String dishName,
                String date,
                String rating,
                String place,
                String restaurantName,
                String notes) {
            this.dishName = dishName;
            this.date = date;
            this.rating = rating;
            this.place = place;
            this.restaurantName = restaurantName;
            this.notes = notes;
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
         * Returns the date it was eaten.
         *
         * @return the date as text
         */
        public String getDate() {
            return date;
        }

        /**
         * Returns the rating.
         *
         * @return e.g. "5/5"
         */
        public String getRating() {
            return rating;
        }

        /**
         * Returns where it was eaten.
         *
         * @return e.g. "Restaurant"
         */
        public String getPlace() {
            return place;
        }

        /**
         * Returns the restaurant's name.
         *
         * @return the restaurant, or an empty string
         */
        public String getRestaurantName() {
            return restaurantName;
        }

        /**
         * Returns the user's notes.
         *
         * @return the notes, or an empty string
         */
        public String getNotes() {
            return notes;
        }
    }
}
