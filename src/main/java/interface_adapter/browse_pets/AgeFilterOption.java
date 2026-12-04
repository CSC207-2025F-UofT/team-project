package interface_adapter.browse_pets;

/**
 * The age choices in the gallery's filter panel. Each choice is a life stage and the range of whole years it covers.
 */
public enum AgeFilterOption {
    /** No age filter. */
    ANY("Any age", null, null),
    /** Under one year old. */
    UNDER_ONE("Kitten", 0, 0),
    /** One to three years old. */
    ONE_TO_THREE("Young", 1, 3),
    /** Four to seven years old. */
    FOUR_TO_SEVEN("Adult", 4, 7),
    /** Eight years old or more. */
    EIGHT_PLUS("Senior", 8, Integer.MAX_VALUE);

    private final String label;
    private final Integer minYears;
    private final Integer maxYears;

    AgeFilterOption(String label, Integer minYears, Integer maxYears) {
        this.label = label;
        this.minYears = minYears;
        this.maxYears = maxYears;
    }

    /**
     * Finds the life stage of a cat.
     *
     * @param years the cat's age in whole years
     * @return the stage whose range contains the age
     * @throws IllegalArgumentException if the age is negative
     */
    public static AgeFilterOption forAge(int years) {
        for (AgeFilterOption option : values()) {
            if (option.covers(years)) {
                return option;
            }
        }
        throw new IllegalArgumentException("Age cannot be negative.");
    }

    private boolean covers(int years) {
        return minYears != null && years >= minYears && years <= maxYears;
    }

    /**
     * Returns the text shown in the age drop-down.
     *
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /**
     * Returns the youngest age in the range.
     *
     * @return the minimum age in years, or null when there is no age filter
     */
    public Integer getMinYears() {
        return minYears;
    }

    /**
     * Returns the oldest age in the range.
     *
     * @return the maximum age in years, or null when there is no age filter
     */
    public Integer getMaxYears() {
        return maxYears;
    }

    @Override
    public String toString() {
        return label;
    }
}
