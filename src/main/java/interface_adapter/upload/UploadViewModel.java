package interface_adapter.upload;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the Upload View.
 */
public class UploadViewModel {

    public static final String VIEW_NAME = "upload";

    public static final String TITLE_LABEL = "Upload a Photo";
    public static final String CHOOSE_IMAGE_BUTTON_LABEL = "Choose image...";
    public static final String NO_IMAGE_LABEL = "No image selected";
    public static final String PREVIEW_ERROR_LABEL = "Preview not available";
    public static final String PHOTO_TITLE_LABEL = "Title";
    public static final String CELESTIAL_OBJECT_LABEL = "Celestial object";
    public static final String DATE_TAKEN_LABEL = "Date taken (YYYY-MM-DD)";
    public static final String SUBMIT_BUTTON_LABEL = "Upload";
    public static final String BACK_BUTTON_LABEL = "Back";

    private final List<UploadViewModelListener> listeners = new ArrayList<>();

    private UploadState state = new UploadState();

    /**
     * Gets the current upload state.
     * @return The current upload state.
     */
    public UploadState getState() {
        return this.state;
    }

    /**
     * Replaces the current upload state.
     * @param state The new upload state.
     */
    public void setState(UploadState state) {
        this.state = state;
    }

    /**
     * Adds a listener to be notified when the state changes.
     * @param listener The listener to add.
     */
    public void addListener(UploadViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (UploadViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
