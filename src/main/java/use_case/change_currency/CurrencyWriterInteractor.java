package use_case.change_currency;

import java.io.IOException;

public class CurrencyWriterInteractor implements CurrencyWriterInputDataBoundary {

  private final CurrencyWriterDataAccessInterface dataAccess;
  private final CurrencyWriterOutputDataBoundary presenter;

  public CurrencyWriterInteractor(CurrencyWriterDataAccessInterface dataAccess, CurrencyWriterOutputDataBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(CurrencyWriterInputData inputData) throws IOException {
    int profileID = dataAccess.getProfileID(inputData.getProfileID(), inputData.getAccountID(), inputData.getSource(), inputData.getChangedCurrency());
    int accountID = dataAccess.getAccountID(inputData.getProfileID(), inputData.getAccountID(), inputData.getSource(), inputData.getChangedCurrency());
    String changedCurrency = dataAccess.getChangedCurrency(inputData.getProfileID(), inputData.getAccountID(), inputData.getSource(), inputData.getChangedCurrency());
    String isSuccessful = dataAccess.writeNewCurrency(inputData.getProfileID(), inputData.getAccountID(), inputData.getSource(), inputData.getChangedCurrency());

    if (isSuccessful.equals("Success")) {
      CurrencyWriterOutputData outputData = new CurrencyWriterOutputData(profileID, accountID, changedCurrency);
      presenter.prepareSuccessView(outputData);
    } else {
      presenter.prepareFailView("Unable to Change Currency");
    }}}
