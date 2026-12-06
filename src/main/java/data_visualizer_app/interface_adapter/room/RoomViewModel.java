package data_visualizer_app.interface_adapter.room;

import java.util.ArrayList;
import java.util.List;

public class RoomViewModel
{
    private final List<RoomViewModelListener> listeners = new ArrayList<>();
    private RoomState state = new RoomState();

    public RoomState getState()
    {
        return this.state;
    }

    public void setState(RoomState state)
    {
        this.state = state;
    }

    public void addListener(RoomViewModelListener listener)
    {
        this.listeners.add(listener);
    }

    public void notifyStateChanged()
    {
        for (RoomViewModelListener listener : listeners)
        {
            listener.roomStateChanged();
        }
    }
}
