package use_case.filter_pets;

import entity.Pet;
import java.util.List;

public class FilterPetsOutputData {
    private final List<Pet> filteredPets;
    private final List<String> availableBreeds; // dropdown of breed filter changes based on available breeds
    private final String selectedBreed;
    private final String selectedSize;
    private final String selectedAgeGroup;
    private final String selectedGender;

    public FilterPetsOutputData(List<Pet> filteredPets, List<String> availableBreeds,
                                String selectedBreed, String selectedSize, String selectedAgeGroup,
                                String selectedGender) {
        this.filteredPets = filteredPets;
        this.availableBreeds = availableBreeds;
        this.selectedBreed = selectedBreed;
        this.selectedSize = selectedSize;
        this.selectedAgeGroup = selectedAgeGroup;
        this.selectedGender = selectedGender;
    }

    public List<Pet> getFilteredPets() {
        return filteredPets;
    }
    public List<String> getAvailableBreeds() {
        return availableBreeds;
    }
    public String getSelectedBreed() {
        return selectedBreed;
    }
    public String getSelectedSize() {
        return selectedSize;
    }
    public String getSelectedAgeGroup() {
        return selectedAgeGroup;
    }
    public String getSelectedGender() {
        return selectedGender;
    }
}
