package usecase.search;

import entity.Stock;
import java.util.ArrayList;
import java.util.List;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

/**
 * Searches for stocks by ticker or company name (US-03).
 *
 * <p>Blank queries are rejected without calling the gateway, so they never use up the data
 * service's request limit.
 */
public class SearchInteractor implements SearchInputBoundary {

  private final StockDataGateway gateway;
  private final SearchOutputBoundary presenter;

  /**
   * Creates the interactor.
   *
   * @param gateway where stock data comes from
   * @param presenter receives the outcome of each search
   */
  public SearchInteractor(StockDataGateway gateway, SearchOutputBoundary presenter) {
    this.gateway = gateway;
    this.presenter = presenter;
  }

  @Override
  public void execute(SearchInputData inputData) {
    String query = inputData.query() == null ? "" : inputData.query().trim();
    if (query.isEmpty()) {
      presenter.prepareEmptyQueryView();
      return;
    }

    List<Stock> stocks;
    try {
      stocks = gateway.search(query);
    } catch (StockDataUnavailableException e) {
      presenter.prepareUnavailableView(query);
      return;
    }

    if (stocks.isEmpty()) {
      presenter.prepareNoResultsView(query);
      return;
    }
    List<SearchOutputData.Result> results = new ArrayList<>();
    for (Stock stock : stocks) {
      results.add(new SearchOutputData.Result(stock.ticker(), stock.name(), stock.exchange()));
    }
    presenter.prepareSuccessView(new SearchOutputData(query, results));
  }
}
