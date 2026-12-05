package use_case.fetch_predictions;

import entity.Prediction;

import java.util.List;

public class FetchPredictionsOutputData {

    private final List<Prediction> predictions;

    public FetchPredictionsOutputData(List<Prediction> predictions){
        this.predictions = predictions;
    }

    public List<Prediction> getPredictions() { return this.predictions; }
}
