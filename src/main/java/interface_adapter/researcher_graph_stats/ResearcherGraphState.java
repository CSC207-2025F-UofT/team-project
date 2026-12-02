package interface_adapter.researcher_graph_stats;

import interface_adapter.graphs.GraphData;
import interface_adapter.researcher_data_fetch.CognitiveDataTable;

import java.util.Date;
import java.util.List;

public class ResearcherGraphState {
    private List<CognitiveDataTable> table;
    private Date start;
    private Date finish;
    private String error;
    private String testType;
    private GraphData data;


    public List<CognitiveDataTable> getTable() {
        return table;
    }

    public void setTable(List<CognitiveDataTable> table) {
        this.table = table;
    }

    public Date getStart() {
        return start;
    }

    public void setStart(Date start) {
        this.start = start;
    }

    public Date getFinish() {
        return finish;
    }

    public void setFinish(Date finish) {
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

    public GraphData getData() {
        return data;
    }

    public void setData(GraphData data) {
        this.data = data;
    }
}
