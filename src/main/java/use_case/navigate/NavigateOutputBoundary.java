package use_case.navigate;

public interface NavigateOutputBoundary {

    /** The player walked to a new building (and may have collapsed on the way). */
    void prepareSuccessView(NavigateOutputData outputData);

    /** Today's map. */
    void prepareMapView(MapOutputData outputData);

    /** The walk did not happen: closed, too tired, already there, no game. Nothing changed. */
    void prepareFailView(String errorMessage);
}
