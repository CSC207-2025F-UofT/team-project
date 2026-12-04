package use_case.open_add_stamp;

/**
 * Input boundary for opening the Add Stamp screen.
 */
public interface OpenAddStampInputBoundary {

    /**
     * Prepares the Add Stamp screen for whoever is logged in.
     */
    void execute();
}