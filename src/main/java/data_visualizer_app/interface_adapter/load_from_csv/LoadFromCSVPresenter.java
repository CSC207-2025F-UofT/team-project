package data_visualizer_app.interface_adapter.load_from_csv;

import data_visualizer_app.interface_adapter.LoadFromCSVOutputBoundary;
import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.interface_adapter.data_to_visualisation.DataToVisualizationViewModel;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVOutputData;

public class LoadFromCSVPresenter implements LoadFromCSVOutputBoundary
{
    private final LoadFromCSVViewModel loadFromCSVViewModel;
    private final ViewManagerModel viewManagerModel;

    public LoadFromCSVPresenter(LoadFromCSVViewModel loadFromCSVViewModel, ViewManagerModel viewManagerModel)
    {
        this.loadFromCSVViewModel = loadFromCSVViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(LoadFromCSVOutputData csvContentPayload)
    {
        // Do success logic and updates
        System.out.println("Loaded " + csvContentPayload.getRowCount() + " rows with columns "
                + csvContentPayload.getColumnNames());

        this.loadFromCSVViewModel.notifyStateChanged();
        this.viewManagerModel.setState(DataToVisualizationViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String msg)
    {
        // Do failure logic and updates
        System.out.println(msg);
        this.loadFromCSVViewModel.notifyStateChanged();
    }
}
