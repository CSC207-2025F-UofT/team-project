package data_visualizer_app.use_case.room;

import data_visualizer_app.entity.DataTable;

import java.util.List;

public interface RoomRemoteDataAccessInterface
{
    List<Double> syncRoomTrendLine(String roomCode);

    List<Double> computeAndUpdateRoomTrendLine(String roomCode, DataTable dataTable, String xAxis, String yAxis);

    void leaveRoom(String roomCode);
}
