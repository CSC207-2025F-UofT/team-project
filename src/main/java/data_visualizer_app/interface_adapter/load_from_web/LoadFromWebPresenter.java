package data_visualizer_app.interface_adapter.load_from_web;

import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVOutputData;

public class LoadFromWebPresenter implements LoadFromWebOutputBoundary
{
    private final LoadFromWebViewModel loadFromWebViewModel;
    private final ViewManagerModel viewManagerModel;

    public LoadFromWebPresenter(LoadFromWebViewModel loadFromWebViewModel, ViewManagerModel viewManagerModel)
    {
        this.loadFromWebViewModel = loadFromWebViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(LoadFromCSVOutputData payload)
    {

    }

    @Override
    public void prepareFailView(String msg)
    {

    }
}
