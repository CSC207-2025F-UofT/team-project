package interface_adapter.browse_pets;

import entity.PetAgeGroup;

/**
 * The life-stage choices in the gallery's filter panel.
 */
public enum AgeFilterOption {
    /** No age filter. */
    ANY("Any age", null),
    /** Kitten life stage. */
    UNDER_ONE("Kitten", PetAgeGroup.KITTEN),
    /** Young life stage. */
    ONE_TO_THREE("Young", PetAgeGroup.YOUNG),
    /** Adult life stage. */
    FOUR_TO_SEVEN("Adult", PetAgeGroup.ADULT),
    /** Senior life stage. */
    EIGHT_PLUS("Senior", PetAgeGroup.SENIOR);

    private final String label;
    private final PetAgeGroup ageGroup;

    AgeFilterOption(String label, PetAgeGroup ageGroup) {
        this.label = label;
        this.ageGroup = ageGroup;
    }

    /**
     * Returns the text shown in the age drop-down.
     *
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    public PetAgeGroup getAgeGroup() {
        return ageGroup;
    }

    @Override
    public String toString() {
        return label;
    }
}
