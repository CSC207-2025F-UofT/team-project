package use_case.change_currency;

public interface CurrencyWriterOutputDataBoundary {
  void prepareSuccessView(CurrencyWriterOutputData outputData);
  void prepareFailView(String error);
}
