package com.terrain.interface_adapter.save_data;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

// view model for save data use case
public class SaveDataViewModel {
    public static final String MESSAGE = "message";

    // hook to notify listeners when the message changes, so the view can display it
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private String message = "";

    public String getMessage() {
        return message;
    }

    public void displayMessage(String message) {
        this.message = message;
        // notify listeners that the message has changed
        support.firePropertyChange(MESSAGE, null, this);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
