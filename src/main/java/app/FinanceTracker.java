package app;

import frameworks_and_drivers.persistence.JsonTransactionDataAccess;
import frameworks_and_drivers.currency.JsonCurrencyDataAccess;
import frameworks_and_drivers.upload_receipt.OpenAIReceiptScanner;
import interface_adapter.change_currency.ChangeCurrencyController;
import interface_adapter.change_currency.ChangeCurrencyPresenter;
import interface_adapter.change_currency.ChangeCurrencyViewModel;
import interface_adapter.upload_receipt.ReceiptScanController;
import interface_adapter.upload_receipt.ReceiptScanPresenter;
import interface_adapter.upload_receipt.ReceiptScanViewModel;
import interface_adapter.login.LoginViewModel;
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
import use_case.upload_receipt.ReceiptScanInputBoundary;
import use_case.upload_receipt.ReceiptScanInteractor;
import use_case.upload_receipt.ReceiptScanOutputBoundary;
import use_case.upload_receipt.ReceiptScannerDataAccessInterface;
import view.FinanceTrackerView;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Path;

/** Application entry point and composition root. */
public final class FinanceTracker {
    private FinanceTracker() { }

    private static void launch() throws IOException, InterruptedException {
        LoginViewModel login = LoginApp.open();
        if (!login.isSuccessful()) return;

        int profileId = login.getId();
        String profileName = login.getUserName();

        TransactionDashboardViewModel dashboardModel = new TransactionDashboardViewModel();
        TransactionDataAccessInterface transactionData =
            new JsonTransactionDataAccess(Path.of("data/Profiles.json"));
        TransactionDashboardOutputBoundary dashboardPresenter =
            new TransactionDashboardPresenter(dashboardModel);
        TransactionDashboardInputBoundary dashboardInteractor =
            new TransactionDashboardInteractor(transactionData, dashboardPresenter);
        TransactionDashboardController dashboardController =
            new TransactionDashboardController(dashboardInteractor);

        ChangeCurrencyViewModel currencyViewModel = new ChangeCurrencyViewModel();
        ChangeCurrencyOutputBoundary currencyPresenter = new ChangeCurrencyPresenter(currencyViewModel);
        ChangeCurrencyDataAccessInterface currencyDataAccess =
            new JsonCurrencyDataAccess(Path.of("data/Profiles.json"), Path.of("data/Currencies.json"));
        ChangeCurrencyInputBoundary currencyInteractor =
            new ChangeCurrencyInteractor(currencyDataAccess, currencyPresenter);
        ChangeCurrencyController currencyController = new ChangeCurrencyController(currencyInteractor);

        ReceiptScanViewModel receiptScanViewModel = new ReceiptScanViewModel();

        ReceiptScannerDataAccessInterface receiptScanner = new OpenAIReceiptScanner();

        ReceiptScanOutputBoundary receiptScanPresenter = new ReceiptScanPresenter(receiptScanViewModel);

        ReceiptScanInputBoundary receiptScanInteractor = new ReceiptScanInteractor(receiptScanner, receiptScanPresenter);

        ReceiptScanController receiptScanController = new ReceiptScanController(receiptScanInteractor);

        new FinanceTrackerView(dashboardController, dashboardModel, profileId, profileName,
            currencyController, currencyViewModel, receiptScanController, receiptScanViewModel, ()   -> {
                try {
                    launch();
                } catch (IOException | InterruptedException exception) {
                    if (exception instanceof InterruptedException) Thread.currentThread().interrupt();
                    throw new RuntimeException(exception);
                }
            });
    }

  public static void main(String[] args) {
    try {
      ProcessBuilder process = new ProcessBuilder(
          "powershell.exe",
          "-Command",
          "Invoke-WebRequest -Uri 'https://www.bankofcanada.ca/valet/observations/group/FX_RATES_DAILY/csv' -OutFile 'data/ExchangeRatesNew.csv'"
      );

      if (process.inheritIO().start().waitFor() == 0) {
        java.nio.file.Files.move(
            java.nio.file.Path.of("data/ExchangeRatesNew.csv"),
            java.nio.file.Path.of("data/ExchangeRates.csv"),
            java.nio.file.StandardCopyOption.REPLACE_EXISTING
        );
      } else {
        System.out.println("Exchange rate update failed.");
      }

    } catch (IOException exception) {
      System.out.println("Could not update exchange rates.");
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
    }

    SwingUtilities.invokeLater(() -> {
      try {
        FinanceTracker.launch();
      } catch (IOException | InterruptedException exception) {
        if (exception instanceof InterruptedException)
          Thread.currentThread().interrupt();
        throw new RuntimeException(exception);
      }
    });
  }
}
