package UseCases.UpdateMatchStatus;

import BoundaryData.InputData;

public class MatchStatusInputData extends InputData{
    private final boolean swipe;

    public MatchStatusInputData(boolean swipe) {
        this.swipe = swipe;
    }

    boolean getSwipe() {
        return this.swipe;
    }
}
