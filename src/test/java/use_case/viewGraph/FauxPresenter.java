package use_case.viewGraph;

import use_case.view_graph.ViewGraphOutputBoundry;
import use_case.view_graph.ViewGraphOutputData;

import java.util.List;

public class FauxPresenter implements ViewGraphOutputBoundry {
    private ViewGraphOutputData output;

    public void prepareSuccessView(ViewGraphOutputData output) {
        this.output = output;
    }

    public void prepareFailView(String message) {};


    public String outputxAxis() { return this.output.getxAxis(); }
    public String outputyAxis() { return this.output.getyAxis(); }

    public List<Object> outputxValues() { return this.output.getxValues(); }
    public double outputyValue(int correspondingX) {
        return this.output.getyValues().get(correspondingX);
    }

    public String outputType() { return this.output.getType(); }
}
