package use_case.save_data;
import java.time.LocalDate;

public interface save_dataDataAccessInterface {
    void saveTestResult(String username, LocalDate date, String testType, double score);
}
