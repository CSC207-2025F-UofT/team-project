package data_visualizer_app.interface_adapter.load_from_web;

import data_visualizer_app.use_case.load_from_csv.LoadFromCSVOutputData;

public interface LoadFromWebOutputBoundary
{
    void prepareSuccessView(LoadFromCSVOutputData payload);

    void prepareFailView(String msg);
}
