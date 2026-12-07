package use_case.fetch_predictions;

import entity.Prediction;

import java.util.List;

public interface FetchPredictionsDataAccessInterface {


    List<Prediction> fetch();
}
