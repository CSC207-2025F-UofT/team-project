package use_case.filter_pets;

import entity.Pet;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;

public class FilterPetsInteractor implements FilterPetsInputBoundary{
    private final FilterPetsDataAccessInterface petDataAccess;
    private final FilterPetsOutputBoundary outputBoundary;

    public FilterPetsInteractor(FilterPetsDataAccessInterface petDataAccess, FilterPetsOutputBoundary outputBoundary) {
        this.petDataAccess = petDataAccess;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(FilterPetsInputData inputData) {
        // if nothing is passed to execute, it prepares fail view.
        if (inputData == null) {
            outputBoundary.prepareFailView("Filter input cannot be null.");
            return;
        }

        List<Pet> allPets;
        // checks whether retrieving the list of all pets works properly
        try {
            allPets = petDataAccess.getAllPets();
        } catch (Exception e) {
            outputBoundary.prepareFailView("Failed to retrieve pets: " + e.getMessage());
            return;
        }
        if (allPets == null) {
            outputBoundary.prepareFailView("No pet data");
            return;
        }

        Set<String> breedSet = new LinkedHashSet<>(); // set that stores available breeds without duplicate
        List<Pet> matched = new ArrayList<>(); // this is a set of pets that satisfies all filter conditions

        // normalize to make sure that inputs are consistent (by trimming and converting them into lowercase)
        String breedFilter = normalize(inputData.getBreed());
        String sizeFilter = normalize(inputData.getSize());
        String ageFilter = normalize(inputData.getAgeGroup());
        String genderFilter = normalize(inputData.getGender());


        for (Pet pet : allPets) {
            if (pet == null) {
                continue; // just in case there's null element in the list
            }
            // add the breed to the available breed set (adding this breed to the breed filter dropdown)
            if (pet.getBreed() != null){
                breedSet.add(pet.getBreed().trim()); // since breedSet is LinkedHasSet, duplicate will be removed
            }
            // add the pet to matched set only when the pet's information satisfies all filter conditions
            if (matchesBreed(pet.getBreed(), breedFilter) && matchesSize(pet.getWeight(), sizeFilter) &&
                    matchesAge(pet.getAge(), ageFilter) && matchesGender(pet.getGender(), genderFilter)) {
                matched.add(pet);
            }

        }

        List<String> availableBreeds = new ArrayList<>(breedSet); // converting breedSet into List
        FilterPetsOutputData outputData = new FilterPetsOutputData(
                matched,
                availableBreeds,
                breedFilter,
                sizeFilter,
                ageFilter,
                genderFilter
        );
        outputBoundary.prepareSuccessView(outputData);

    }

    // it removes space, convert to lower case
    private String normalize(String value) {
        return value.trim().toLowerCase();
    }

    // checks whether the breed of the pet matches the breed selected from the filter
    private boolean matchesBreed(String petBreed, String filter) {
        // nothing is selected from the filter
        if (filter.equals("breed")) {
            return true;
        }
        // when specific breed is selected from the dropdown
        return petBreed != null && petBreed.trim().toLowerCase().equals(filter);
    }

    // checks whether the size of the pet matches the size selected from the filter
    private boolean matchesSize(double weightKg, String filter) {
        // filter not selected
        if (filter.equals("size")) {
            return true;
        }
        // filter selected
        if ("small".equals(filter)) {
            return weightKg < 10.0;
        } else if ("medium".equals(filter)) {
            return weightKg >= 10.0 && weightKg < 25.0;
        } else if ("large".equals(filter)) {
            return weightKg >= 25.0;
        } else {
            return false;
        }
    }

    // checks whether the age of the pet matches the age group selected from the filter
    private boolean matchesAge(int petAge, String filter) {
        // no selection
        if (filter.equals("age")) {
            return true;
        }
        // filter selected
        if ("puppy".equals(filter)) {
            return petAge <= 1;
        } else if ("adult".equals(filter)) {
            return petAge > 1 && petAge < 7;
        } else if ("senior".equals(filter)) {
            return petAge >= 7;
        } else {
            return false;
        }
    }

    // checks whether the gender of the pet matches the gender selected from the filter
    private boolean matchesGender(String petGender, String filter) {
        // no selection
        if (filter.equals("gender")){
            return true;
        }
        // filter selected
        return petGender != null && petGender.trim().toLowerCase().equals(filter);
    }


}
