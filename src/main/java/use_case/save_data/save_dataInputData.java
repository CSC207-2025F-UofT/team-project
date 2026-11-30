package use_case.save_data;

import java.time.LocalDate;

public class save_dataInputData {
    private final String username;
    private final LocalDate date;
    private final String testType;
    private final double score;

    public save_dataInputData(String username, LocalDate date, String testType, double score) {
        this.username = username;
        this.date = date;
        this.testType = testType;
        this.score = score;
    }
    public String getUsername() { return username; }
    public LocalDate getDate() { return date; }
    public String getTestType() { return testType; }
    public double getScore() { return score; }
}
