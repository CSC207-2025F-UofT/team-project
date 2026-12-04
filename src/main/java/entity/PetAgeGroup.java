package entity;

/** The life stage used in both the gallery filters and the cat's profile. */
public enum PetAgeGroup {
    KITTEN,
    YOUNG,
    ADULT,
    SENIOR,
    UNKNOWN;

    /** Finds the app's life stage for a cat whose age is known in whole years. */
    public static PetAgeGroup fromYears(int years) {
        if (years < 0) {
            return UNKNOWN;
        }
        if (years == 0) {
            return KITTEN;
        }
        if (years < 4) {
            return YOUNG;
        }
        if (years < 8) {
            return ADULT;
        }
        return SENIOR;
    }
}
