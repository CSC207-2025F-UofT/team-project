package use_case.create_prediction;
import java.util.List;
/**
 * The Input Data for the Signup Use Case.
 */


public class CreatePredictionInputData {

    private final String title;
    private final String description;
    private final List<String> predictionOptions;
    private final String author;

    public CreatePredictionInputData(String title, String description, List<String> predictionOptions, String author) {
        this.title = title;
        this.description = description;
        this.predictionOptions = predictionOptions;
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getPredictionOptions() {
        return predictionOptions;
    }

    public String getAuthor() { return author; }
}
