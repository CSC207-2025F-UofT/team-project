package data_visualizer_app.interface_adapter.room;

import data_visualizer_app.use_case.room.RoomInputBoundary;
import data_visualizer_app.use_case.room.RoomInputData;

public class RoomController
{
    private final RoomInputBoundary roomInteractor;

    public RoomController(RoomInputBoundary roomInteractor)
    {
        this.roomInteractor = roomInteractor;
    }

    public void execute(String roomCode, String xAxis, String yAxis)
    {
        final RoomInputData roomCodePayload = new RoomInputData(roomCode, xAxis, yAxis);
        this.roomInteractor.execute(roomCodePayload);
    }
}
