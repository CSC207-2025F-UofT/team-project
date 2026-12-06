package use_case.filter_pets;

public interface FilterPetsOutputBoundary {
    void prepareSuccessView(FilterPetsOutputData outputData);
    void prepareFailView(String errorMessage);
}
