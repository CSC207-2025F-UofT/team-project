package use_case.navigate;

public interface NavigateInputBoundary {

    /** Walks the player to a building, if it is open and they have the energy. */
    void execute(NavigateInputData inputData);

    /** Describes the campus map for today: every building, which are closed, and where the player is. */
    void showMap();
}
