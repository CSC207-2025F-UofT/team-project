package usecase.pricechange;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.DailyAggregate;
import entities.Stock;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import testutil.PriceHistories;
import usecase.shared.projection.SellEstimate;
import usecase.shared.projection.SellProjection;
import usecase.shared.projection.SellProjector;
import usecase.shared.projection.TargetGainSellStrategy;

class PriceChangeInteractorTest {
  private static final double EPS = 1e-9;

  private StubStockDao stockDao;
  private RecordingPresenter presenter;
  private PriceChangeInteractor interactor;

  @BeforeEach
  void setUp() {
    stockDao = new StubStockDao();
    presenter = new RecordingPresenter();
    interactor = new PriceChangeInteractor(stockDao, presenter,
            new SellProjector(new TargetGainSellStrategy()));
  }

  @Test
  void executeSmallChangeOnRisingStockRecommendsHolding() {
    stockDao.history = PriceHistories.growing(10);
    final double purchasePrice = stockDao.history.get(9).getClose();

    interactor.execute(new PriceChangeInputData("AAPL", 1000, 0.05, 100, 6, 0.01));

    assertNull(presenter.failMessage);
    PriceChangeOutputData out = presenter.successData;
    assertNotNull(out);
    assertEquals("AAPL", out.getTicker());

    SellProjection projection = out.getProjection();
    final double changedPrice = purchasePrice * 1.01;
    assertEquals(purchasePrice, projection.getStartPrice(), EPS);
    assertEquals(changedPrice, projection.getCurrentPrice(), EPS);

    SellEstimate estimate = projection.getEstimate();
    assertTrue(estimate.isTargetReached());
    assertTrue(estimate.getHoldPeriod() > 0);
    assertEquals(estimate.getShares() * (changedPrice - purchasePrice), out.getSellNowResult(),
            EPS);
    assertTrue(out.isHoldingBetter());
    assertTrue(out.isHoldingBetterAtLow());

    assertEquals("AAPL", stockDao.requestedStock.getTicker());
    assertEquals(stockDao.requestedTo.minusMonths(6), stockDao.requestedFrom);
  }

  @Test
  void executeChangePastTargetRecommendsSellingNow() {
    stockDao.history = PriceHistories.growing(10);
    final double purchasePrice = stockDao.history.get(9).getClose();
    final int shares = (int) (1000 / purchasePrice);

    interactor.execute(new PriceChangeInputData("AAPL", 1000, 0.05, 100, 6, 0.10));

    assertNull(presenter.failMessage);
    PriceChangeOutputData out = presenter.successData;
    assertNotNull(out);
    assertEquals(0, out.getProjection().getEstimate().getHoldPeriod());
    assertEquals(shares * purchasePrice * 0.10, out.getSellNowResult(), 1e-6);
    assertFalse(out.isHoldingBetter());
    assertFalse(out.isHoldingBetterAtLow());
  }

  @Test
  void executeEmptyTickerFails() {
    interactor.execute(new PriceChangeInputData("", 1000, 0.05, 100, 6, 0.01));

    assertEquals("Ticker cannot be empty", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executeNonPositiveAmountFails() {
    interactor.execute(new PriceChangeInputData("AAPL", -5, 0.05, 100, 6, 0.01));

    assertEquals("Amount must be positive", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executePriceChangeOfMinusOneHundredPercentFails() {
    interactor.execute(new PriceChangeInputData("AAPL", 1000, 0.05, 100, 6, -1));

    assertEquals("Price change must not cause a negative stock price", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executeInvalidRiskProfileFails() {
    interactor.execute(new PriceChangeInputData("AAPL", 1000, 0.05, 0, 6, 0.01));

    assertEquals("Maximum holding period must be positive", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executeDataAccessErrorFails() {
    stockDao.exception = new RuntimeException("API down");

    interactor.execute(new PriceChangeInputData("AAPL", 1000, 0.05, 100, 6, 0.01));

    assertEquals("Could not retrieve price data for AAPL: API down", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executeNullHistoryFails() {
    stockDao.history = null;

    interactor.execute(new PriceChangeInputData("AAPL", 1000, 0.05, 100, 6, 0.01));

    assertEquals("No price data found for AAPL", presenter.failMessage);
    assertNull(presenter.successData);
  }

  @Test
  void executeEmptyHistoryFails() {
    stockDao.history = new ArrayList<>();

    interactor.execute(new PriceChangeInputData("AAPL", 1000, 0.05, 100, 6, 0.01));

    assertEquals("No price data found for AAPL", presenter.failMessage);
    assertNull(presenter.successData);
  }

  private static class StubStockDao implements PriceChangeStockDataAccessInterface {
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

  private static class RecordingPresenter implements PriceChangeOutputBoundary {
    PriceChangeOutputData successData;
    String failMessage;

    @Override
    public void prepareSuccessView(PriceChangeOutputData outputData) {
      successData = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      failMessage = errorMessage;
    }
  }
}
