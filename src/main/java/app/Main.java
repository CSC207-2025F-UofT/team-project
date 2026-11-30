package app;

import dataaccess.DatabaseException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import view.Theme;

/** Starts the Paper Trading App. */
public class Main {

  /**
   * Builds the window and shows it.
   *
   * @param args unused; use {@code -Ddata.mode=real} or {@code config.properties} for settings
   */
  public static void main(String[] args) {
    AppConfig config = AppConfig.load();
    Theme.install();
    SwingUtilities.invokeLater(() -> start(config));
  }

  private static void start(AppConfig config) {
    try {
      JFrame app =
          new AppBuilder(config)
              .addLoginView()
              .addDashboardView()
              .addSearchView()
              .addStockDetailView()
              .addTradeTicketView()
              .addOpenOrdersView()
              .addPortfolioView()
              .addTradeHistoryView()
              .addAccountStatementView()
              .addRealizedGainsView()
              .addSearchUseCase()
              .addViewStockUseCase()
              .addSignupUseCase()
              .addLoginUseCase()
              .addBuyUseCase()
              .addTradeHistoryUseCase()
              .addLogoutUseCase()
              .build();
      app.setVisible(true);
    } catch (DatabaseException e) {
      e.printStackTrace();
      JOptionPane.showMessageDialog(
          null, e.getMessage(), "The app could not start", JOptionPane.ERROR_MESSAGE);
    }
  }
}
