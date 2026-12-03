package UseCases.Suggest;

import BoundaryData.InputData;

public class SuggestInputData extends InputData {
    private final SuggestOutputBoundary callback;

    public SuggestInputData(SuggestOutputBoundary callback) {
        this.callback = callback;
    }

    public SuggestOutputBoundary getCallback() {
        return callback;
    }
}
