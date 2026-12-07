package use_case.change_currency;

import java.io.IOException;

/** Coordinates currency requests; it does not depend on JSON, Swing, or HTTP details. */
public final class ChangeCurrencyInteractor implements ChangeCurrencyInputBoundary {
    private final ChangeCurrencyDataAccessInterface dataAccess;
    private final ChangeCurrencyOutputBoundary presenter;
    public ChangeCurrencyInteractor(ChangeCurrencyDataAccessInterface dataAccess, ChangeCurrencyOutputBoundary presenter) {
        this.dataAccess = dataAccess; this.presenter = presenter;
    }
    @Override
    public void execute(ChangeCurrencyInputData input) {
        try {
            switch (input.getAction()) {
                case LOAD_CURRENCY_CODES:
                    presenter.present(new ChangeCurrencyOutputData(dataAccess.getCurrencyCodes(), null, null, ""));
                    break;
                case LOAD_SYMBOL:
                {String[] currencyCodes = dataAccess.getCurrencyCodes();
                  for (String currencyCode: currencyCodes) {
                    if (input.getCurrencyCode().equals(currencyCode)) {
                      presenter.present(new ChangeCurrencyOutputData(null, dataAccess.getSymbol(input.getCurrencyCode()), null, ""));
                      return;
                    }
                  }
                  throw new IllegalArgumentException("Unsupported currency code.");}

                case LOAD_ACCOUNT_CURRENCY:
                  String currency = dataAccess.getAccountCurrency(input.getUserProfileId(), input.getAccountSelection());
                  if (!(currency == null)) {
                    presenter.present(new ChangeCurrencyOutputData(null, null,
                        dataAccess.getAccountCurrency(input.getUserProfileId(), input.getAccountSelection()), ""));
                    return;
                  }
                  throw new IllegalArgumentException("Combination of ProfileID and Account is not available!");

                case UPDATE_ACCOUNT_CURRENCY:
                    String[] currencyCodes = dataAccess.getCurrencyCodes();

                    for (String currencyCode: currencyCodes) {
                      if (input.getCurrencyCode().equals(currencyCode)) {
                        dataAccess.updateAccountCurrency(input.getUserProfileId(), input.getAccountSelection(),
                            input.getCurrencyCode());
                        presenter.present(new ChangeCurrencyOutputData(null, null, input.getCurrencyCode(),
                            "Account currency updated successfully."));
                        return;
                      }
                    }
                    throw new IllegalArgumentException("Unsupported currency code.");
                case LOAD_EXCHANGE_RATE_RANGE:
                    presenter.present(new ChangeCurrencyOutputData(null, null, null, "",
                        dataAccess.getCadPerUnitForRange(input.getCurrencyCode(), input.getStartDate(), input.getEndDate())));
                    break;
            }
        } catch (IOException | IllegalArgumentException exception) {
            presenter.presentError(exception.getMessage());
        }
    }
}
