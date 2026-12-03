package app;

import frameworks_and_drivers.persistence.JsonTransactionDataAccess;
import frameworks_and_drivers.currency.JsonCurrencyDataAccess;
import interface_adapter.change_currency.ChangeCurrencyController;
import interface_adapter.change_currency.ChangeCurrencyPresenter;
import interface_adapter.change_currency.ChangeCurrencyViewModel;
import interface_adapter.transactions.TransactionDashboardController;
import interface_adapter.transactions.TransactionDashboardPresenter;
import interface_adapter.transactions.TransactionDashboardViewModel;
import use_case.transactions.TransactionDashboardInputBoundary;
import use_case.transactions.TransactionDashboardInteractor;
import use_case.transactions.TransactionDashboardOutputBoundary;
import use_case.transactions.TransactionDataAccessInterface;
import use_case.change_currency.ChangeCurrencyDataAccessInterface;
import use_case.change_currency.ChangeCurrencyInputBoundary;
import use_case.change_currency.ChangeCurrencyInteractor;
import use_case.change_currency.ChangeCurrencyOutputBoundary;
import view.FinanceTrackerView;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Path;

/** Application entry point and composition root. */
public final class FinanceTracker {
    private FinanceTracker() { }

    private static void launch() throws IOException, InterruptedException {
        TransactionDashboardViewModel dashboardModel = new TransactionDashboardViewModel();
        // All user, account, and transaction data lives in this one JSON database.
        TransactionDataAccessInterface transactionData =
            new JsonTransactionDataAccess(Path.of("data/Profiles.json"));
        TransactionDashboardOutputBoundary dashboardPresenter =
            new TransactionDashboardPresenter(dashboardModel);
        TransactionDashboardInputBoundary dashboardInteractor =
            new TransactionDashboardInteractor(transactionData, dashboardPresenter);
        TransactionDashboardController dashboardController =
            new TransactionDashboardController(dashboardInteractor);
        MultiUserManager manager = new MultiUserManager();
        ChangeCurrencyViewModel currencyViewModel = new ChangeCurrencyViewModel();
        ChangeCurrencyOutputBoundary currencyPresenter =
            new ChangeCurrencyPresenter(currencyViewModel);
        ChangeCurrencyDataAccessInterface currencyDataAccess =
            new JsonCurrencyDataAccess(
                Path.of("data/Profiles.json"), Path.of("data/Currencies.json"));
        ChangeCurrencyInputBoundary currencyInteractor =
            new ChangeCurrencyInteractor(currencyDataAccess, currencyPresenter);
        ChangeCurrencyController currencyController =
            new ChangeCurrencyController(currencyInteractor);

        new FinanceTrackerView(
            dashboardController, dashboardModel, manager, currencyController, currencyViewModel);
    }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      try {
        FinanceTracker.launch();
      } catch (IOException | InterruptedException e) {
        if (e instanceof InterruptedException) {
          Thread.currentThread().interrupt();
        }
        throw new RuntimeException(e);
      }
    });
  }
}
