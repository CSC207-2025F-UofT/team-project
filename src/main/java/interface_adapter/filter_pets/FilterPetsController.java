package interface_adapter.filter_pets;

import use_case.filter_pets.FilterPetsInputBoundary;
import use_case.filter_pets.FilterPetsInputData;

public class FilterPetsController {
    private final FilterPetsInputBoundary interactor;

    public FilterPetsController(FilterPetsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String breed, String size, String ageGroup, String gender) {
        FilterPetsInputData inputData = new FilterPetsInputData(breed, size, ageGroup, gender);
        interactor.execute(inputData);
    }
}