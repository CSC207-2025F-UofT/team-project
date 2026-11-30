package use_case.sign_up;

/** Receives the success or failure of a registration attempt. */
public interface SignUpOutputBoundary {
    void prepareSuccessView(SignUpOutputData outputData);

    void prepareFailView(String message);
}
