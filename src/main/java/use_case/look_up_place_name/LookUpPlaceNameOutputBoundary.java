package use_case.look_up_place_name;

// The Output Boundary for the Look Up Place Name Use Case.
public interface LookUpPlaceNameOutputBoundary {

    // Presents the place name found for a position.
    void prepareSuccessView(LookUpPlaceNameOutputData outputData);

    // Presents that no place name could be found for the position.
    void prepareFailView(double latitude, double longitude);
}
