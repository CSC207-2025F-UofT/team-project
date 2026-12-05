package interface_adapter.researcher_graph_stats;

import interface_adapter.graphs.GraphData;


import java.util.Date;
import java.util.List;

public class ResearcherGraphState {
    private String type;
    private String title;
    private String xTitle;
    private String yTitle;
    private List<Object> xVal;
    private List<Double> yVal;
    private String err;


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getxTitle() {
        return xTitle;
    }

    public void setxTitle(String xTitle) {
        this.xTitle = xTitle;
    }

    public String getyTitle() {
        return yTitle;
    }

    public void setyTitle(String yTitle) {
        this.yTitle = yTitle;
    }

    public List<Object> getxVal() {
        return xVal;
    }

    public void setxVal(List<Object> xVal) {
        this.xVal = xVal;
    }

    public List<Double> getyVal() {
        return yVal;
    }

    public void setyVal(List<Double> yVal) {
        this.yVal = yVal;
    }

    public String getError() {
        return err;
    }

    public void setError(String err) {
        this.err = err;
    }
}
