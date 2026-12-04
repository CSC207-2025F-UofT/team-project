package test_support;

import java.math.BigDecimal;
import java.util.List;

import entity.Pet;
import entity.PetProfileDetails;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;

/** Fictional listings for tests of the local store and gallery. */
public final class CatProfiles {
    private CatProfiles() {
    }

    /** Creates a small set of cats with different filter values. */
    public static List<Pet> createPets() {
        return List.of(
                new Pet("cocoa", "Cocoa", Species.CAT, "Snowshoe", 9, PetSex.FEMALE, List.of(),
                        "", false, true, true, null, "photos/cocoa.png", PetStatus.AVAILABLE,
                        new PetProfileDetails("Chocolate", "Short", true)),
                new Pet("finch", "Finch", Species.CAT, "Domestic Longhair", 2, PetSex.MALE, List.of(),
                        "", false, false, true, BigDecimal.ZERO, "", PetStatus.AVAILABLE,
                        new PetProfileDetails("Black", "Long", null)));
    }
}
