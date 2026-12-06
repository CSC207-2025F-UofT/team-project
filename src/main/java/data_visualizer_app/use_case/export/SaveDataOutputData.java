package data_visualizer_app.use_case.export;

/**
 * Output data for a successful export operation.
 */
public class SaveDataOutputData {

    /** The success message to be displayed. */
    private final String message;

    /**
     * Constructs the output data.
     *
     * @param message the success message
     */
    public SaveDataOutputData(String message){
        this.message = message;
    }

    /**
     * Gets the success message.
     *
     * @return the message
     */
    public String getMessage(){
        return message;
    }
}
