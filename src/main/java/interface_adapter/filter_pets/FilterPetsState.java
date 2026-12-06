// stores selected filter values, filtered pets, error message
// stores current state of data

package interface_adapter.filter_pets;

import entity.Pet;
import java.util.Collections;
import java.util.List;

public class FilterPetsState {
    private List<Pet> pets = Collections.emptyList(); // initial value is an empty list
    private List<String> breedOptions = Collections.emptyList(); // initial value is an empty list
    private String selectedBreed = "Breed";
    private String selectedSize = "Size";
    private String selectedAgeGroup = "Age";
    private String selectedGender = "Gender";
    private String errorMessage; // default = null

    // filtered pets that are currently stored
    public List<Pet> getPets() {
        return pets;
    }
    public void setPets(List<Pet> pets){
        this.pets = pets;
    }

    public List<String> getBreedOptions() {
        return breedOptions;
    }
    public void setBreedOptions(List<String> breedOptions){
        this.breedOptions = breedOptions;
    }

    public String getSelectedBreed(){
        return selectedBreed;
    }
    public void setSelectedBreed(String selectedBreed) {
        this.selectedBreed = selectedBreed;
    }

    public String getSelectedSize(){
        return selectedSize;
    }
    public void setSelectedSize(String selectedSize) {
        this.selectedSize = selectedSize;
    }

    public String getSelectedAgeGroup() {
        return selectedAgeGroup;
    }
    public void setSelectedAgeGroup(String selectedAgeGroup) {
        this.selectedAgeGroup = selectedAgeGroup;
    }

    public String getSelectedGender() {
        return selectedGender;
    }
    public void setSelectedGender(String selectedGender) {
        this.selectedGender = selectedGender;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}

