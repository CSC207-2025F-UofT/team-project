package use_case.browse_pets;

import java.util.Objects;

import entity.ExternalPetListing;
import entity.Pet;

/** Matches the reported vaccination status shown on a cat's profile. */
public class VaccinatedFilter implements PetFilter {
    private final Boolean expected;

    /** Keeps pets reported as vaccinated. */
    public VaccinatedFilter() {
        this(true);
    }

    /** Matches the specified vaccination status. A null value matches unreported status. */
    public VaccinatedFilter(Boolean expected) {
        this.expected = expected;
    }

    @Override
    public boolean matches(Pet pet) {
        final ExternalPetListing source = pet.getExternalListing();
        final Boolean actual = source == null ? Boolean.valueOf(pet.isVaccinated()) : source.vaccinated();
        return Objects.equals(expected, actual);
    }
}
