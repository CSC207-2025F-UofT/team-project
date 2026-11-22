package dataaccess;

import entity.CompanyProfile;
import entity.PricePoint;
import entity.Quote;
import entity.Stock;
import org.jetbrains.annotations.NotNull;
import usecase.shared.StockDataGateway;
import usecase.shared.StockDataUnavailableException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A {@link StockDataGateway} that serves stock data held in memory, for the stocks it was given
 * or that were added with {@link #addTicker}.
 *
 * <p>Every lookup goes through {@link #search}, so a ticker can be given either as its symbol
 * (for example {@code "AAPL"}) or as its company name (for example {@code "Apple Inc"}), ignoring
 * case.
 */
public class InMemoryStockDataGateway implements StockDataGateway {
    /** The stocks this gateway knows about, in the order they were added. */
    private List<Stock> tickers;
    /** Latest quote for each known stock. */
    private Map<Stock, Quote> quotes;
    /** Company profile for each known stock. */
    private Map<Stock, CompanyProfile> profiles;
    /** Daily price history for each known stock, oldest first. */
    private Map<Stock, List<PricePoint>> histories;

    /**
     * Creates a gateway that serves the given data.
     *
     * <p>The collections are used as they are, not copied, so they must be modifiable if
     * {@link #addTicker} will be called, and later changes to them show up in this gateway.
     *
     * @param tickers the stocks to serve
     * @param quotes the latest quote for each stock in {@code tickers}
     * @param profiles the company profile for each stock in {@code tickers}
     * @param histories the daily price history for each stock in {@code tickers}, oldest first
     */
    public InMemoryStockDataGateway(List<Stock> tickers, Map<Stock, Quote> quotes, Map<Stock, CompanyProfile> profiles,
                        Map<Stock, List<PricePoint>> histories){
        this.tickers = tickers;
        this.quotes = quotes;
        this.profiles = profiles;
        this.histories = histories;
    }

    /**
     * Default constructor
     */
    public InMemoryStockDataGateway(){
        this.tickers = new ArrayList<>();
        this.quotes  = new HashMap<>();
        this.profiles = new HashMap<>();
        this.histories = new HashMap<>();
    }

    /**
     * Adds a stock and its data, so it can be searched for and looked up.
     *
     * @param ticker the stock to add
     * @param quote the stock's latest quote
     * @param profile the stock's company profile
     * @param history the stock's daily price history, oldest first
     * @throws IllegalArgumentException if this gateway already has {@code ticker}; nothing is
     *     changed in that case
     */
    public void addTicker(Stock ticker, Quote quote, CompanyProfile profile, List<PricePoint> history){
        if (tickers.contains(ticker)){
            throw new IllegalArgumentException("Ticker already exists: " + ticker.name());
        }
        else {
            tickers.add(ticker);
            quotes.put(ticker, quote);
            profiles.put(ticker, profile);
            histories.put(ticker, history);
        }
    }

    /**
     * Finds the stock whose ticker symbol or company name equals the query, ignoring case.
     *
     * <p>Only exact matches count: {@code "aapl"} finds AAPL, but {@code "app"} finds nothing.
     * If more than one stock matches, the one added first is returned.
     *
     * @param query the ticker symbol or company name to look for
     * @return a list holding the one matching stock
     * @throws IllegalArgumentException if {@code query} is null
     * @throws StockDataUnavailableException if no stock matches
     */
    public List<Stock> search(String query) throws StockDataUnavailableException, IllegalArgumentException{
        if (query == null){
            throw new IllegalArgumentException("query can't be null");
        }
        for (var ticker : tickers){
            if (ticker.name().equalsIgnoreCase(query) || ticker.ticker().equalsIgnoreCase(query)){
                return List.of(ticker);
            }
        }
        throw new StockDataUnavailableException("Couldn't find the wanted stock");
    }

    /**
     * Gets the latest quote for a stock.
     *
     * @param ticker the stock's ticker symbol or company name, matched as in {@link #search}
     * @return the stock's latest quote, or null if it was added without one
     * @throws IllegalArgumentException if {@code ticker} is null
     * @throws StockDataUnavailableException if no stock matches {@code ticker}
     */
    public Quote getQuote(String ticker) throws StockDataUnavailableException, IllegalArgumentException{
        return quotes.get(search(ticker).get(0));
    }

    /**
     * Gets the company profile for a stock.
     *
     * @param ticker the stock's ticker symbol or company name, matched as in {@link #search}
     * @return the stock's company profile, or null if it was added without one
     * @throws IllegalArgumentException if {@code ticker} is null
     * @throws StockDataUnavailableException if no stock matches {@code ticker}
     */
    public CompanyProfile getProfile(String ticker) throws StockDataUnavailableException, IllegalArgumentException{
        return profiles.get(search(ticker).get(0));
    }

    /**
     * Gets a stock's daily prices between two dates, for its chart.
     *
     * @param ticker the stock's ticker symbol or company name, matched as in {@link #search}
     * @param from the first day to include
     * @param to the last day to include; not before {@code from}
     * @return the stock's price points from {@code from} to {@code to}, both included, in the
     *     order they were stored; empty if none fall in the range
     * @throws IllegalArgumentException if {@code to} is before {@code from}, or {@code ticker}
     *     is null
     * @throws StockDataUnavailableException if no stock matches {@code ticker}
     */
    public List<PricePoint> getDailyHistory(String ticker, LocalDate from, LocalDate to)
            throws StockDataUnavailableException{
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("End date " + to + " is before start date " + from);
        }
        List<PricePoint> history = histories.get(search(ticker).get(0));
        return getPricePoints(from, to, history);
    }

    /**
     * Picks out the price points that fall between two dates.
     *
     * @param from the first day to include
     * @param to the last day to include
     * @param history the price points to pick from
     * @return the points dated from {@code from} to {@code to}, both included, in the order they
     *     appear in {@code history}; never null, and cannot be modified
     */
    @NotNull
    public static List<PricePoint> getPricePoints(LocalDate from, LocalDate to, List<PricePoint> history) {
        List<PricePoint> inRange = new ArrayList<>();
        for (PricePoint point : history) {
            if (!point.date().isBefore(from) && !point.date().isAfter(to)) {
                inRange.add(point);
            }
        }
        return List.copyOf(inRange);
    }

}
