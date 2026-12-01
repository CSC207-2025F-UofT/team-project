package data_visualizer_app.interface_adapter.customize_data;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the customize data view's state and tells the view when it changes.
 */
public class CustomizeDataViewModel
{
    public static final String VIEW_NAME = "customize data";
    public static final String[] SHAPE_OPTIONS = {"Circle", "Square", "Triangle", "Diamond"};

    private final List<CustomizeDataViewModelListener> listeners = new ArrayList<>();
    private CustomizeDataState state = new CustomizeDataState();

    public CustomizeDataState getState()
    {
        return state;
    }

    public void setState(CustomizeDataState state)
    {
        this.state = state;
    }

    public void addListener(CustomizeDataViewModelListener listener)
    {
        listeners.add(listener);
    }

    public void notifyStateChanged()
    {
        for (CustomizeDataViewModelListener listener : listeners)
        {
            listener.stateChanged();
        }
    }
}
