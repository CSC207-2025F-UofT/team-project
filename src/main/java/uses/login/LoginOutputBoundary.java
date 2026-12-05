package uses.login;

public interface LoginOutputBoundary {
    void prepareSuccessView(LoginOutputData loginOutputData);
    void prepareFailView(String errorMessage);
}
