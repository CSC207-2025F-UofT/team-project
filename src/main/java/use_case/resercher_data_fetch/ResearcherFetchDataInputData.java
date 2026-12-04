package use_case.resercher_data_fetch;
import java.util.Date;

public class ResearcherFetchDataInputData {
    private final Date start;
    private final Date finish;
    private final String testType;

    public ResearcherFetchDataInputData(Date start, Date finish, String testType){
        this.start = start;
        this.finish = finish;
        this.testType = testType;

    }

    public Date getStart() {
        return start;
    }

    public Date getFinish() {
        return finish;
    }


    public String getTestType() {
        return testType;
    }
}
