package data_visualizer_app.interface_adapter.room;

import data_visualizer_app.use_case.room.RoomOutputData;

public interface RoomOutputBoundary
{
    void prepareSuccessView(RoomOutputData payload);

    void prepareFailView(String msg);
}
