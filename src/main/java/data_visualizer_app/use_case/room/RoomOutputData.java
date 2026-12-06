package data_visualizer_app.use_case.room;

import java.util.ArrayList;
import java.util.List;

public class RoomOutputData
{
    private final String roomCode;
    private final List<Double> trendLine;

    public RoomOutputData(String roomCode, List<Double> trendLine)
    {
        this.roomCode = roomCode;
        this.trendLine = trendLine;
    }

    public RoomOutputData(String roomCode)
    {
        this(roomCode, new ArrayList<>());
    }

    public String getRoomCode()
    {
        return this.roomCode;
    }

    public List<Double> getTrendLine()
    {
        return this.trendLine;
    }
}
