package interface_adapter.researcher_data_fetch;

import use_case.researcher_graph_stats.ResearcherGraphInputData;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ResearcherDataFetchState {
    private List<CognitiveDataTable> table = new ArrayList<>();
    private LocalDate start;
    private LocalDate finish;
    private String error;
    private String testType = "";

    private ResearcherGraphInputData.GraphType type;
    public List<CognitiveDataTable> getTable() {
        return table;
    }

    public void setTable(List<CognitiveDataTable> table) {
        this.table = table;
    }

    public LocalDate getStart() {
        return start;
    }

    public void setStart(LocalDate start) {
        this.start = start;
    }

    public LocalDate getFinish() {
        return finish;
    }

    public void setFinish(LocalDate finish) {
        this.finish = finish;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
    }

    public ResearcherGraphInputData.GraphType getType() {
        return type;
    }

    public void setType(ResearcherGraphInputData.GraphType type) {
        this.type = type;
    }
}
