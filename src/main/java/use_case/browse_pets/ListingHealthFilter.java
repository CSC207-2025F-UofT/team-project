package use_case.browse_pets;

import java.util.Objects;

import entity.ExternalPetListing;
import entity.Pet;

/** Matches one profile health field, including an unreported value. */
public record ListingHealthFilter(Field field, Boolean expected) implements PetFilter {
    /** Health fields shown on both local and RescueGroups profiles. */
    public enum Field {
        MICROCHIPPED,
        VACCINATED,
        SPAYED_NEUTERED
    }

    @Override
    public boolean matches(Pet pet) {
        final ExternalPetListing source = pet.getExternalListing();
        final Boolean actual = switch (field) {
            case MICROCHIPPED -> pet.getProfileDetails().getMicrochipped();
            case VACCINATED -> source == null ? Boolean.valueOf(pet.isVaccinated()) : source.vaccinated();
            case SPAYED_NEUTERED -> source == null ? Boolean.valueOf(pet.isSpayedNeutered()) : source.spayedNeutered();
        };
        return Objects.equals(actual, expected);
    }
}
