package use_case.researcher_graph_stats;

import java.util.Date;

public class ResearcherGraphInputData {
    private final Date start;
    private final Date finish;
    private final String testType;

    public Date getStart() {
        return start;
    }

    public Date getFinish() {
        return finish;
    }

    public String getTestType() {
        return testType;
    }

    public GraphType getGraphType() {
        return graphType;
    }

    public enum GraphType{
        MOOD, ATTENTION, MEMORY
    }
    private final GraphType graphType;

    public ResearcherGraphInputData(Date start, Date finish, String testType, GraphType graphType){
        this.start = start;
        this.finish = finish;
        this.testType = testType;
        this.graphType = graphType;
    }
}
