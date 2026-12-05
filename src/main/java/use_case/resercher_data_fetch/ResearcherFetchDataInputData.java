package use_case.resercher_data_fetch;
import java.time.LocalDate;
import java.util.Date;

public class ResearcherFetchDataInputData {
    private final LocalDate start;
    private final LocalDate finish;
    private final String testType;

    public ResearcherFetchDataInputData(LocalDate start, LocalDate finish, String testType){
        this.start = start;
        this.finish = finish;
        this.testType = testType;

    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getFinish() {
        return finish;
    }


    public String getTestType() {
        return testType;
    }
}
