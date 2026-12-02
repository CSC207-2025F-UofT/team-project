package use_case.LaTeXTranslation;

public interface LaTeXOutputBoundary {
    public void prepareSuccessView(LaTeXOutputData c);
    public void prepareFailView(String errorMessage);
}
