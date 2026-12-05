package interface_adapter.signup;

/*
 * Copied from the CSC207 ca-login example (Fall 2025 lab version):
 * https://github.com/annie-yts/ca-login
 */

/**
 * Listens for changes to the Signup screen's state.
 */
public interface SignupViewModelListener {

    /**
     * The signup state was updated.
     */
    void stateChanged();

}