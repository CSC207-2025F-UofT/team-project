package use_case.save_preferences;

/**
 * The adopter's saved answers, as plain flags (not an entity).
 */
public class SavedPreferences {
    private final boolean hasChildren;
    private final boolean hasOtherPets;
    private final boolean canHandleMedicalNeeds;
    private final boolean canHandleKitten;
    private final boolean hasQuietHome;

    /**
     * Creates the saved answers.
     *
     * @param hasChildren whether there are children at home
     * @param hasOtherPets whether there are other pets at home
     * @param canHandleMedicalNeeds whether the adopter can care for a cat with medical needs
     * @param canHandleKitten whether the adopter can take on a kitten
     * @param hasQuietHome whether the adopter's home is quiet
     */
    public SavedPreferences(boolean hasChildren, boolean hasOtherPets, boolean canHandleMedicalNeeds,
                            boolean canHandleKitten, boolean hasQuietHome) {
        this.hasChildren = hasChildren;
        this.hasOtherPets = hasOtherPets;
        this.canHandleMedicalNeeds = canHandleMedicalNeeds;
        this.canHandleKitten = canHandleKitten;
        this.hasQuietHome = hasQuietHome;
    }

    /**
     * Returns whether there are children at home.
     *
     * @return true if there are
     */
    public boolean hasChildren() {
        return hasChildren;
    }

    /**
     * Returns whether there are other pets at home.
     *
     * @return true if there are
     */
    public boolean hasOtherPets() {
        return hasOtherPets;
    }

    /**
     * Returns whether the adopter can care for a cat with medical needs.
     *
     * @return true if they can
     */
    public boolean canHandleMedicalNeeds() {
        return canHandleMedicalNeeds;
    }

    /**
     * Returns whether the adopter can take on a kitten.
     *
     * @return true if they can
     */
    public boolean canHandleKitten() {
        return canHandleKitten;
    }

    /**
     * Returns whether the adopter's home is quiet.
     *
     * @return true if they can
     */
    public boolean hasQuietHome() {
        return hasQuietHome;
    }
}
