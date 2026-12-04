package data_visualizer_app.interface_adapter.load_from_web;

import data_visualizer_app.use_case.load_from_web.LoadFromWebInputBoundary;

public class LoadFromWebController
{
    private final LoadFromWebInputBoundary loadFromWebInteractor;

    public LoadFromWebController(LoadFromWebInputBoundary loadFromWebInteractor)
    {
        this.loadFromWebInteractor = loadFromWebInteractor;
    }

    public void execute()
    {
        // Replace null with actual payload
        this.loadFromWebInteractor.execute(null);
    }
}
