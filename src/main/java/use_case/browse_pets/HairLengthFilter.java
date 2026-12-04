package use_case.browse_pets;

import entity.Pet;

/**
 * Use Case 3 filter: keeps the cats whose coat length is the one the user picked, ignoring case.
 */
public final class HairLengthFilter implements PetFilter {
    private final String wanted;

    /**
     * Creates the filter.
     *
     * @param length the coat length to keep, such as "Short"
     */
    public HairLengthFilter(String length) {
        this.wanted = length.trim();
    }

    @Override
    public boolean matches(Pet pet) {
        return wanted.equalsIgnoreCase(pet.getProfileDetails().getHairLength());
    }
}
