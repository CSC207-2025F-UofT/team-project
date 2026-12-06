package use_case.browse_pets;

import entity.Pet;
import entity.PetAgeGroup;

/** Keeps cats in the life stage shown on their profiles. */
public record AgeGroupFilter(PetAgeGroup ageGroup) implements PetFilter {
    @Override
    public boolean matches(Pet pet) {
        return ageGroup == pet.getAgeGroup();
    }
}
