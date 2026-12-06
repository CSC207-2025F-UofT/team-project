package data_visualizer_app.interface_adapter.room;

import java.util.List;

public class RoomState
{
    private String roomCode;
    private List<Double> trendLine;
    private String errorMsg;
    private boolean inRoom;

    public String getRoomCode()
    {
        return this.roomCode;
    }

    public void setRoomCode(String roomCode)
    {
        this.roomCode = roomCode;
    }

    public List<Double> getTrendLine()
    {
        return this.trendLine;
    }

    public void setTrendLine(List<Double> trendLine)
    {
        this.trendLine = trendLine;
    }

    public String getErrorMsg()
    {
        return this.errorMsg;
    }

    public void setErrorMsg(String errorMsg)
    {
        this.errorMsg = errorMsg;
    }

    public boolean isInRoom()
    {
        return this.inRoom;
    }

    public void setInRoom(boolean inRoom)
    {
        this.inRoom = inRoom;
    }
}
