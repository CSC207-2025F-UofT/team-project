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
                    presenter.present(new ChangeCurrencyOutputData(null, dataAccess.getSymbol(input.getCurrencyCode()), null, ""));
                    break;
                case LOAD_ACCOUNT_CURRENCY:
                    presenter.present(new ChangeCurrencyOutputData(null, null,
                        dataAccess.getAccountCurrency(input.getUserProfileId(), input.getAccountSelection()), ""));
                    break;
                case UPDATE_ACCOUNT_CURRENCY:
                    dataAccess.updateAccountCurrency(input.getUserProfileId(), input.getAccountSelection(),
                        input.getCurrencyCode());
                    presenter.present(new ChangeCurrencyOutputData(null, null, input.getCurrencyCode(),
                        "Account currency updated successfully."));
                    break;
                case LOAD_EXCHANGE_RATE_RANGE:
                    presenter.present(new ChangeCurrencyOutputData(null, null, null, "",
                        dataAccess.getCadPerUnitForRange(input.getCurrencyCode(), input.getStartDate(), input.getEndDate())));
                    break;
                default: presenter.presentError("Unsupported currency action.");
            }
        } catch (IOException | IllegalArgumentException exception) {
            presenter.presentError(exception.getMessage());
        }
    }
}
