package usecase.buy;

/**
 * The order on the trade ticket, as typed so far.
 *
 * @param ticker the stock symbol, such as {@code AAPL}
 * @param amount the number of whole shares
 */
public record PreviewBuyInputData(String ticker, long amount) {
}
