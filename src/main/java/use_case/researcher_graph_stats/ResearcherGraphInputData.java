package use_case.researcher_graph_stats;

import java.time.chrono.ChronoLocalDate;

public class ResearcherGraphInputData {
    private final ChronoLocalDate start;
    private final ChronoLocalDate finish;
    private final String testType;

    public ChronoLocalDate getStart() {
        return start;
    }

    public ChronoLocalDate getFinish() {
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

    public ResearcherGraphInputData(ChronoLocalDate start, ChronoLocalDate finish, String testType, GraphType graphType){
        this.start = start;
        this.finish = finish;
        this.testType = testType;
        this.graphType = graphType;
    }
}
