package usecase.setriskprofile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.DailyAggregate;
import entities.RiskProfile;
import entities.RiskProfilePreset;
import entities.RiskProfileSettings;
import entities.Stock;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import testutil.PriceHistories;
import usecase.shared.projection.SellProjector;
import usecase.shared.projection.TargetGainSellStrategy;

class SetRiskProfileInteractorTest {
  private static final double EPS = 1e-9;

  private StubStockDao stockDao;
  private StubSettingsDao settingsDao;
  private StubWatchlistDao watchlistDao;
  private RecordingPresenter presenter;
  private SetRiskProfileInteractor interactor;

  @BeforeEach
  void setUp() {
    stockDao = new StubStockDao();
    settingsDao = new StubSettingsDao();
    watchlistDao = new StubWatchlistDao();
    presenter = new RecordingPresenter();
    interactor = new SetRiskProfileInteractor(stockDao, settingsDao, watchlistDao, presenter,
            new SellProjector(new TargetGainSellStrategy()));
  }

  // Execution tests

  @Test
  void executeSuccessPresentsProjectionAndSavesSettings() {
    stockDao.history = PriceHistories.growing(10);
    final double lastClose = stockDao.history.get(9).getClose();

    interactor.execute(new SetRiskProfileInputData("AAPL", 1000, 0.05, 100, 6));

    assertNull(presenter.failMessage);
    SetRiskProfileOutputData out = presenter.successData;
    assertNotNull(out);
    assertEquals("AAPL", out.getTicker());
    assertEquals(1000, out.getAmount(), EPS);
    assertEquals(0.05, out.getTargetGain(), EPS);
    assertEquals(100, out.getMaxHoldingPeriod());
    assertEquals(6, out.getWindowMonths());
    assertEquals(lastClose, out.getProjection().getStartPrice(), EPS);
    assertTrue(out.getProjection().getEstimate().isTargetReached());

    // The data access object is asked for the requested window, ending today
    assertEquals("AAPL", stockDao.requestedStock.getTicker());
    assertEquals(stockDao.requestedTo.minusMonths(6), stockDao.requestedFrom);

    RiskProfileSettings saved = settingsDao.savedSettings;
    assertNotNull(saved);
    assertEquals(0.05, saved.getRiskProfile().getTargetGain(), EPS);
    assertEquals(100, saved.getRiskProfile().getMaxHoldingPeriod());
    assertEquals(6, saved.getPriceWindowMonths());
  }

  @Test
  void executeSaveFailureStillPresentsSuccessThenReportsError() {
    stockDao.history = PriceHistories.growing(10);
    settingsDao.saveException = new IOException("disk full");

    interactor.execute(new SetRiskProfileInputData("AAPL", 1000, 0.05, 100, 6));

    assertNotNull(presenter.successData);
    assertEquals("Estimate complete, but your settings could not be saved: disk full",
            presenter.failMessage);
  }

  @Test
  void executeEmptyTickerAsksUserToSelectStock() {
    interactor.execute(new SetRiskProfileInputData("", 1000, 0.05, 100, 6));

    assertEquals("Select a stock from your watchlist.", presenter.failMessage);
    assertNull(presenter.successData);
    assertNull(settingsDao.savedSettings);
  }

  @Test
  void executeNonPositiveAmountFails() {
    interactor.execute(new SetRiskProfileInputData("AAPL", 0, 0.05, 100, 6));

    assertEquals("Amount must be positive", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executeInvalidRiskProfileFails() {
    interactor.execute(new SetRiskProfileInputData("AAPL", 1000, -0.1, 100, 6));

    assertEquals("Target gain must be positive", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executeInvalidWindowFails() {
    interactor.execute(new SetRiskProfileInputData("AAPL", 1000, 0.05, 100, 0));

    assertEquals("Past price window must be positive", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executeDataAccessErrorFails() {
    stockDao.exception = new RuntimeException("API down");

    interactor.execute(new SetRiskProfileInputData("AAPL", 1000, 0.05, 100, 6));

    assertEquals("Could not retrieve price data for AAPL: API down", presenter.failMessage);
    assertNull(presenter.successData);
    assertNull(settingsDao.savedSettings);
  }

  @Test
  void executeNullHistoryFails() {
    stockDao.history = null;

    interactor.execute(new SetRiskProfileInputData("AAPL", 1000, 0.05, 100, 6));

    assertEquals("No price data found for AAPL", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executeEmptyHistoryFails() {
    stockDao.history = new ArrayList<>();

    interactor.execute(new SetRiskProfileInputData("AAPL", 1000, 0.05, 100, 6));

    assertEquals("No price data found for AAPL", presenter.failMessage);
    assertNull(presenter.successData);
  }

  // Load settings tests

  @Test
  void loadSettingsWithNothingSavedUsesModerateDefaults() {
    settingsDao.loaded = Optional.empty();

    interactor.loadSettings();

    assertNull(presenter.failMessage);
    SetRiskProfileSettingsOutputData out = presenter.settingsData;
    assertNotNull(out);
    assertEquals("MODERATE", out.getSelectedPreset());
    assertEquals(RiskProfilePreset.MODERATE.getTargetGain(), out.getTargetGain(), EPS);
    assertEquals(RiskProfilePreset.MODERATE.getMaxHoldingPeriod(), out.getMaxHoldingPeriod());
    assertEquals(12, out.getWindow());

    List<SetRiskProfileSettingsOutputData.Preset> presets = out.getPresets();
    assertEquals(RiskProfilePreset.values().length, presets.size());
    for (int i = 0; i < presets.size(); i++) {
      RiskProfilePreset expected = RiskProfilePreset.values()[i];
      assertEquals(expected.name(), presets.get(i).getName());
      assertEquals(expected.getTargetGain(), presets.get(i).getTargetGain(), EPS);
      assertEquals(expected.getMaxHoldingPeriod(), presets.get(i).getMaxHoldingPeriod());
    }
  }

  @Test
  void loadSettingsWithSavedPresetSelectsIt() {
    settingsDao.loaded = Optional.of(
            new RiskProfileSettings(RiskProfilePreset.AGGRESSIVE.toRiskProfile(), 3));

    interactor.loadSettings();

    SetRiskProfileSettingsOutputData out = presenter.settingsData;
    assertEquals("AGGRESSIVE", out.getSelectedPreset());
    assertEquals(3, out.getWindow());
    assertNull(presenter.failMessage);
  }

  @Test
  void loadSettingsWithSavedCustomProfileSelectsNoPreset() {
    settingsDao.loaded = Optional.of(new RiskProfileSettings(new RiskProfile(0.42, 77), 9));

    interactor.loadSettings();

    SetRiskProfileSettingsOutputData out = presenter.settingsData;
    assertNull(out.getSelectedPreset());
    assertEquals(0.42, out.getTargetGain(), EPS);
    assertEquals(77, out.getMaxHoldingPeriod());
    assertEquals(9, out.getWindow());
    assertNull(presenter.failMessage);
  }

  @Test
  void loadSettingsReadErrorUsesDefaultsAndReportsError() {
    settingsDao.loadException = new IOException("corrupt file");

    interactor.loadSettings();

    SetRiskProfileSettingsOutputData out = presenter.settingsData;
    assertNotNull(out);
    assertEquals("MODERATE", out.getSelectedPreset());
    assertEquals(12, out.getWindow());
    assertEquals("Could not load your saved settings, so defaults were used: corrupt file",
            presenter.failMessage);
  }

  // Watchlist tests

  @Test
  void executeTickerNotInWatchlistFails() {
    stockDao.history = PriceHistories.growing(10);

    interactor.execute(new SetRiskProfileInputData("MSFT", 1000, 0.05, 100, 6));

    assertEquals("MSFT is not in your watchlist.", presenter.failMessage);
    assertNull(presenter.successData);
    assertNull(stockDao.requestedStock);
  }

  @Test
  void executeWatchlistReadErrorFails() {
    watchlistDao.exception = new IOException("disk error");

    interactor.execute(new SetRiskProfileInputData("AAPL", 1000, 0.05, 100, 6));

    assertEquals("Could not load your watchlist: disk error", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void loadWatchlistPresentsTickersInOrder() {
    watchlistDao.stocks = List.of(new Stock("TSLA"), new Stock("AAPL"));

    interactor.loadWatchlist();

    assertEquals(List.of("TSLA", "AAPL"), presenter.watchlistTickers);
    assertNull(presenter.watchlistFailMessage);
  }

  @Test
  void loadWatchlistReadErrorReportsFailure() {
    watchlistDao.exception = new IOException("disk error");

    interactor.loadWatchlist();

    assertEquals("Could not load your watchlist: disk error", presenter.watchlistFailMessage);
    assertNull(presenter.watchlistTickers);
  }

  private static class StubWatchlistDao implements SetRiskProfileWatchlistDataAccessInterface {
    List<Stock> stocks = List.of(new Stock("AAPL"));
    IOException exception;

    @Override
    public List<Stock> getWatchlistStocks() throws IOException {
      if (exception != null) {
        throw exception;
      }
      return stocks;
    }
  }

  private static class StubStockDao implements SetRiskProfileStockDataAccessInterface {
    ArrayList<DailyAggregate> history;
    RuntimeException exception;
    Stock requestedStock;
    LocalDate requestedFrom;
    LocalDate requestedTo;

    @Override
    public ArrayList<DailyAggregate> getDailyAggregates(Stock stock, LocalDate from,
                                                        LocalDate to) {
      requestedStock = stock;
      requestedFrom = from;
      requestedTo = to;
      if (exception != null) {
        throw exception;
      }
      return history;
    }
  }

  private static class StubSettingsDao implements SetRiskProfileSettingsDataAccessInterface {
    Optional<RiskProfileSettings> loaded = Optional.empty();
    IOException loadException;
    IOException saveException;
    RiskProfileSettings savedSettings;

    @Override
    public Optional<RiskProfileSettings> loadSettings() throws IOException {
      if (loadException != null) {
        throw loadException;
      }
      return loaded;
    }

    @Override
    public void saveSettings(RiskProfileSettings settings) throws IOException {
      if (saveException != null) {
        throw saveException;
      }
      savedSettings = settings;
    }
  }

  private static class RecordingPresenter implements SetRiskProfileOutputBoundary {
    SetRiskProfileOutputData successData;
    SetRiskProfileSettingsOutputData settingsData;
    String failMessage;
    List<String> watchlistTickers;
    String watchlistFailMessage;

    @Override
    public void prepareSuccessView(SetRiskProfileOutputData outputData) {
      successData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      failMessage = errorMessage;
    }

    @Override
    public void prepareSettingsView(SetRiskProfileSettingsOutputData outputData) {
      settingsData = outputData;
    }

    @Override
    public void prepareWatchlistView(List<String> tickers) {
      watchlistTickers = tickers;
    }

    @Override
    public void prepareWatchlistFailView(String errorMessage) {
      watchlistFailMessage = errorMessage;
    }
  }
}
