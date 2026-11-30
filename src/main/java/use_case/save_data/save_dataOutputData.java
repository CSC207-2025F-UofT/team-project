package use_case.save_data;
import entities.CognitiveData;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.List;

public class save_dataOutputData {
    private final LocalDate date;
    private final String testType;
    private final double score;

    public save_dataOutputData(LocalDate date, String testType, double score) {
        this.date = date;
        this.testType = testType;
        this.score = score;
    }

    public double getScore() {
        return score;
    }
    public LocalDate getDate() {
        return date;
    }

    public String getTestType() {
        return testType;
    }
}
