package usecase.buy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.CommissionPolicy;
import entity.CompanyProfile;
import entity.FlatFeeCommission;
import entity.Money;
import entity.PricePoint;
import entity.Quote;
import entity.Stock;
import entity.ZeroCommission;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

class PreviewBuyInteractorTest {

  private static final Money PRICE = Money.of("190.00");

  private final RecordingPresenter presenter = new RecordingPresenter();

  private boolean priceAvailable = true;

  private final StockDataGateway stockData = new StockDataGateway() {
    @Override
    public Quote getQuote(String ticker) throws StockDataUnavailableException {
      if (!priceAvailable) {
        throw new StockDataUnavailableException("down");
      }
      Instant now = Instant.parse("2026-11-28T14:30:00Z");
      return new Quote(ticker, PRICE, PRICE, PRICE, PRICE, PRICE, now);
    }

    @Override
    public List<Stock> search(String query) {
      throw new UnsupportedOperationException();
    }

    @Override
    public CompanyProfile getProfile(String ticker) {
      throw new UnsupportedOperationException();
    }

    @Override
    public List<PricePoint> getDailyHistory(String ticker, LocalDate from, LocalDate to) {
      throw new UnsupportedOperationException();
    }
  };

  @Test
  void execute_flatFee_showsTheFeeAndTotalBeforeBuying() {
    preview(new FlatFeeCommission(), " aapl ", 10);

    assertEquals(new PreviewBuyOutputData("AAPL", 10, PRICE, Money.of("4.95"),
        Money.of("1904.95"), Money.of("1895.05")), presenter.preview);
  }

  @Test
  void execute_zeroCommission_showsNoFee() {
    preview(new ZeroCommission(), "AAPL", 10);

    assertEquals(new PreviewBuyOutputData("AAPL", 10, PRICE, Money.ZERO,
        Money.of("1900.00"), Money.of("1900.00")), presenter.preview);
  }

  @Test
  void execute_feeMoreThanTheSale_showsNegativeProceeds() {
    preview(new FlatFeeCommission(Money.of("2000.00")), "AAPL", 10);

    assertEquals(Money.of("-100.00"), presenter.preview.estimatedProceeds());
  }

  @Test
  void execute_noTickerOrNoShares_showsNoPreview() {
    preview(new FlatFeeCommission(), " ", 10);
    preview(new FlatFeeCommission(), null, 10);
    preview(new FlatFeeCommission(), "AAPL", 0);

    assertEquals(3, presenter.noPreviewCalls);
    assertNull(presenter.preview);
  }

  @Test
  void execute_priceUnavailable_showsNoPreview() {
    priceAvailable = false;

    preview(new FlatFeeCommission(), "AAPL", 10);

    assertEquals(1, presenter.noPreviewCalls);
    assertNull(presenter.preview);
  }

  @Test
  void constructor_nullArgument_throws() {
    assertThrows(NullPointerException.class,
        () -> new PreviewBuyInteractor(stockData, null, presenter));
  }

  private void preview(CommissionPolicy policy, String ticker, long shares) {
    new PreviewBuyInteractor(stockData, policy, presenter)
        .execute(new PreviewBuyInputData(ticker, shares));
  }

  private static final class RecordingPresenter implements PreviewBuyOutputBoundary {
    private PreviewBuyOutputData preview;
    private int noPreviewCalls;

    @Override
    public void preparePreviewView(PreviewBuyOutputData outputData) {
      preview = outputData;
    }

    @Override
    public void prepareNoPreviewView() {
      noPreviewCalls++;
    }
  }
}
