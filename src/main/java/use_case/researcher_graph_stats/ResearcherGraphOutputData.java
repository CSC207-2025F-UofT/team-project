package use_case.researcher_graph_stats;


import java.util.List;

public class ResearcherGraphOutputData {
    private final String type;
    private final String title;
    private final String xTitle;
    private final String yTitle;
    private final List<Object> xVal;
    private final List<Double> yVal;

    public ResearcherGraphOutputData(String type, String title, String xTitle, String yTitle,
                                     List<Object> xVal, List<Double> yVal){
        this.type = type;
        this.title = title;
        this.xTitle = xTitle;
        this.yTitle = yTitle;
        this.xVal = xVal;
        this.yVal = yVal;
    }


    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getxTitle() {
        return xTitle;
    }

    public String getyTitle() {
        return yTitle;
    }

    public List<Object> getxVal() {
        return xVal;
    }

    public List<Double> getyVal() {
        return yVal;
    }
}

