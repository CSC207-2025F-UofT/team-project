package data_visualizer_app.use_case.load_from_web;

import data_visualizer_app.interface_adapter.load_from_web.LoadFromWebOutputBoundary;

public class LoadFromWebInteractor implements LoadFromWebInputBoundary
{
    private final LoadFromWebOutputBoundary loadFromWebPresenter;

    public LoadFromWebInteractor(LoadFromWebOutputBoundary loadFromWebPresenter)
    {
        this.loadFromWebPresenter = loadFromWebPresenter;
    }

    @Override
    public void execute(LoadFromWebInputData payload)
    {

    }
}
