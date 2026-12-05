package entity;
import java.util.List;

public class PredictionFactory {
    public Prediction create(String title, String description, List<PredictionOption> predictionOptions, String author) {
        return new Prediction(title, description, predictionOptions, author);
    }
}
