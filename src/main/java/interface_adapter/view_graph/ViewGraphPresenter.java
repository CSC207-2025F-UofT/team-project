package interface_adapter.view_graph;
import ViewManager.ViewManagerModel;
import interface_adapter.Loggedin.LoggedinViewModel;
import use_case.view_graph.ViewGraphOutputBoundry;
import use_case.view_graph.ViewGraphOutputData;

public class ViewGraphPresenter implements ViewGraphOutputBoundry {
    private final ViewManagerModel viewManagerModel;
    private final ViewGraphViewModel viewGraphViewModel;
    private final LoggedinViewModel loggedinViewModel;

    public ViewGraphPresenter(ViewManagerModel viewManagerModel, ViewGraphViewModel viewGraphViewModel,
                              LoggedinViewModel loggedinViewModel) {
        this.viewGraphViewModel = viewGraphViewModel;
        this.viewManagerModel = viewManagerModel;
        this.loggedinViewModel = loggedinViewModel;
    }

    public void prepareSuccessView(ViewGraphOutputData outputData) {
        ViewGraphState state = viewGraphViewModel.getState();

        // sets the need for a graph to be true
        state.setNeedGraph();

        // set titles
        state.setTitle(outputData.getxAxis() + " vs " + outputData.getyAxis());
        state.setxTitle(outputData.getxAxis());
        state.setyTitle(outputData.getyAxis());

        // set values
        state.setyValues(outputData.getyValues());
        state.setxValues(outputData.getxValues());

        state.setType(outputData.getType());

        // sets the success message
        state.setMessage("success");

        viewManagerModel.setState(viewGraphViewModel.VIEW_NAME);
        viewGraphViewModel.setState(state);
        viewGraphViewModel.notifyStateChanged();
    }

    public void prepareFailView(String message){
        ViewGraphState state = viewGraphViewModel.getState();
        // sets the error message
        state.setMessage(message);
        state.setNotNeedGraph();

        viewManagerModel.setState(viewGraphViewModel.VIEW_NAME);
        viewGraphViewModel.setState(state);
        viewGraphViewModel.notifyStateChanged();
    }

    public void returnToHome() {
        viewManagerModel.setState(LoggedinViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
        System.out.println("here");
    }
}
