package use_case.browse_pets;

import java.util.Locale;

import entity.Pet;

/**
 * Use Case 3 filter: keeps the cats whose coat colour contains the text the user typed, ignoring case.
 */
public final class ColorFilter implements PetFilter {
    private final String wanted;

    /**
     * Creates the filter.
     *
     * @param text the colour text to look for
     */
    public ColorFilter(String text) {
        this.wanted = normalize(text);
    }

    private static String normalize(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean matches(Pet pet) {
        return normalize(pet.getProfileDetails().getColor()).contains(wanted);
    }
}
