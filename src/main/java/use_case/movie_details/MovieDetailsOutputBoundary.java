package use_case.movie_details;

public interface MovieDetailsOutputBoundary {
    void prepareSuccessView(MovieDetailsOutputData outputData);

    void prepareFailView(String errorMessage);
}
