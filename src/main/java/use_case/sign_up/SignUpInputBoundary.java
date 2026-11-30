package use_case.sign_up;

/**
 * The input boundary for submitting a registration form.
 */
public interface SignUpInputBoundary {

    /**
     * Attempts to register a new user with the submitted form values.
     * @param inputData the registration information
     */
    void execute(SignUpInputData inputData);
}
