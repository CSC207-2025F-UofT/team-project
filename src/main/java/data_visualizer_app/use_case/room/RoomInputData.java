package data_visualizer_app.use_case.room;

public class RoomInputData
{
    private final String roomCode;
    private final String xAxis;
    private final String yAxis;

    public RoomInputData(String roomCode, String xAxis, String yAxis)
    {
        this.roomCode = roomCode;
        this.xAxis = xAxis;
        this.yAxis = yAxis;
    }

    public RoomInputData(String roomCode)
    {
        this(roomCode, "", "");
    }

    public String getRoomCode()
    {
        return this.roomCode;
    }

    public String getXAxis()
    {
        return this.xAxis;
    }

    public String getYAxis()
    {
        return this.yAxis;
    }
}
