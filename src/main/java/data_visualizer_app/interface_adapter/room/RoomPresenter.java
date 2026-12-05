package data_visualizer_app.interface_adapter.room;

import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.use_case.room.RoomOutputData;

public class RoomPresenter implements RoomOutputBoundary
{
    private final RoomViewModel roomViewModel;
    private final ViewManagerModel viewManagerModel;

    public RoomPresenter(RoomViewModel roomViewModel, ViewManagerModel viewManagerModel)
    {
        this.roomViewModel = roomViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(RoomOutputData payload)
    {

    }

    @Override
    public void prepareFailView(String msg)
    {

    }
}
