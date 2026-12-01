package use_case.history;

//Defines the output boundary for the history use case.
public interface HistoryOutputBoundary {

  void prepareSuccessView(HistoryOutputData outputData);
  void prepareFailView(String error);
}