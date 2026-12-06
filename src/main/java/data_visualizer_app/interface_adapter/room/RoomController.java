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

    public void execute(boolean inRoom, String roomCode, String xAxis, String yAxis)
    {
        if (inRoom)
        {
            this.executeSyncRoom(roomCode);
            return;
        }

        this.executeJoinUpdateRoom(roomCode, xAxis, yAxis);
    }

    public void executeLeaveRoom(String roomCode)
    {
        final RoomInputData roomCodePayload = new RoomInputData(roomCode);
        this.roomInteractor.executeLeaveRoom(roomCodePayload);
    }

    // A direct call from the view is discouraged
    public void executeJoinUpdateRoom(String roomCode, String xAxis, String yAxis)
    {
        final RoomInputData roomDataPayload = new RoomInputData(roomCode, xAxis, yAxis);
        this.roomInteractor.executeJoinUpdateRoom(roomDataPayload);
    }

    // A direct call from the view is discouraged
    public void executeSyncRoom(String roomCode)
    {
        final RoomInputData roomCodePayload = new RoomInputData(roomCode);
        this.roomInteractor.executeSyncRoom(roomCodePayload);
    }
}
