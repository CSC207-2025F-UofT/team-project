package use_case.change_currency;

import java.io.IOException;

/** Coordinates currency requests; it does not depend on JSON, Swing, or HTTP details. */
public final class ChangeCurrencyInteractor implements ChangeCurrencyInputBoundary {
    private final ChangeCurrencyDataAccessInterface dataAccess;
    private final ChangeCurrencyOutputBoundary presenter;

    public ChangeCurrencyInteractor(
            ChangeCurrencyDataAccessInterface dataAccess,
            ChangeCurrencyOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ChangeCurrencyInputData inputData) {
        try {
            switch (inputData.getAction()) {
                case LOAD_CURRENCY_CODES:
                    presenter.present(new ChangeCurrencyOutputData(
                        dataAccess.getCurrencyCodes(), null, null, ""));
                    break;
                case LOAD_SYMBOL:
                    presenter.present(new ChangeCurrencyOutputData(
                        null, dataAccess.getSymbol(inputData.getCurrencyCode()), null, ""));
                    break;
                case LOAD_ACCOUNT_CURRENCY:
                    presenter.present(new ChangeCurrencyOutputData(
                        null, null,
                        dataAccess.getAccountCurrency(inputData.getAccountSelection()), ""));
                    break;
                case UPDATE_ACCOUNT_CURRENCY:
                    dataAccess.updateAccountCurrency(
                        inputData.getAccountSelection(), inputData.getCurrencyCode());
                    presenter.present(new ChangeCurrencyOutputData(
                        null, null, inputData.getCurrencyCode(),
                        "Account currency updated successfully."));
                    break;
                case LOAD_EXCHANGE_RATE_RANGE:
                    presenter.present(new ChangeCurrencyOutputData(
                        null, null, null, "",
                        dataAccess.getCadPerUnitForRange(inputData.getCurrencyCode(),
                            inputData.getStartDate(), inputData.getEndDate())));
                    break;
                default:
                    presenter.presentError("Unsupported currency action.");
            }
        } catch (IOException | IllegalArgumentException exception) {
            presenter.presentError(exception.getMessage());
        }
    }
}
