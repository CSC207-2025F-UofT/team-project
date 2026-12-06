package data_visualizer_app.use_case.room;

public interface RoomInputBoundary
{
    void executeJoinUpdateRoom(RoomInputData roomCodePayload);

    void executeSyncRoom(RoomInputData roomDataPayload);

    void executeLeaveRoom(RoomInputData roomCodePayload);
}
