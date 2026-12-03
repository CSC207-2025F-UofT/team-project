package interface_adapter.Loggedin;

import ViewManager.ViewManagerModel;
import interface_adapter.TestSelection.TestSelectionState;
import interface_adapter.TestSelection.TestSelectionViewModel;
import interface_adapter.add_mood.AddMoodState;
import interface_adapter.add_mood.MoodInputViewModel;
import interface_adapter.add_productivity.AddProductivityState;
import interface_adapter.add_productivity.ProductivityInputViewModel;
import interface_adapter.view_graph.ViewGraphState;
import interface_adapter.view_graph.ViewGraphViewModel;
import use_case.get_data.get_dataOutputBoundary;
import use_case.get_data.get_dataOutputData;
import view.ProductivityInputView;
import view.TestSelectionView;

/**
 * The Presenter for the get_data Use Case.
 */
public class get_dataPresenter implements get_dataOutputBoundary {

    private final ViewManagerModel viewManagerModel;

    private final LoggedinViewModel loggedinViewModel;
    private final MoodInputViewModel moodInputViewModel;
    private final ProductivityInputViewModel productivityInputViewModel;
    private final TestSelectionViewModel testSelectionViewModel;
    private final ViewGraphViewModel viewGraphViewModel;

    public get_dataPresenter(ViewManagerModel viewManagerModel, LoggedinViewModel loggedinViewModel,
                             MoodInputViewModel moodInputViewModel,
                             ProductivityInputViewModel productivityInputViewModel,
                             TestSelectionViewModel testSelectionViewModel,
                             ViewGraphViewModel viewGraphViewModel) {
        this.viewManagerModel = viewManagerModel;

        this.loggedinViewModel = loggedinViewModel;
        this.moodInputViewModel = moodInputViewModel;
        this.productivityInputViewModel = productivityInputViewModel;
        this.testSelectionViewModel = testSelectionViewModel;
        this.viewGraphViewModel = viewGraphViewModel;
    }

    @Override
    public void prepareSuccessView(get_dataOutputData outputData) {
        final LoggedinState state = loggedinViewModel.getState();
        state.setEntries(outputData.getEntries());
        state.setDataLoaded(true);
        state.setDataError("");
        loggedinViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final LoggedinState state = loggedinViewModel.getState();
        state.setDataError(errorMessage == null ? "Failed to load data." : errorMessage);
        loggedinViewModel.notifyStateChanged();
    }

    @Override
    public void switchToUserViewGraphView() {
        // to be added once ViewGraphInteractor pr is accepted
//        ViewGraphState viewGraphState = viewGraphViewModel.getState();
//
//        // carry username over to new view
//        viewGraphState.setUsername(loggedinViewModel.getState().getUsername());
//
//        viewGraphViewModel.notifyStateChanged();
//
//        // change the view
//        viewManagerModel.setState(ViewGraphViewModel.VIEW_NAME);
//        viewManagerModel.notifyViewChanged();
    }
    public void switchToTestSelectionView() {
        TestSelectionState testSelectionState = testSelectionViewModel.getState();

        // carry username over to new view
        testSelectionState.setUsername(loggedinViewModel.getState().getUsername());

        testSelectionViewModel.notifyStateChanged();

        // change the view
        viewManagerModel.setState(TestSelectionViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
    public void switchToProductivityInputView() {
        AddProductivityState addProductivityState = productivityInputViewModel.getState();

        // carry username over to new view
        addProductivityState.setUsername(loggedinViewModel.getState().getUsername());

        productivityInputViewModel.notifyStateChanged();

        // change the view
        viewManagerModel.setState(ProductivityInputViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
    public void switchToMoodInputView() {
        AddMoodState addMoodState = moodInputViewModel.getState();

        // carry username over to new view
        addMoodState.setUsername(loggedinViewModel.getState().getUsername());

        moodInputViewModel.notifyStateChanged();

        // change the view
        viewManagerModel.setState(MoodInputViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
