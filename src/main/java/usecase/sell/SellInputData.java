package usecase.sell;

/**
 * What the user entered on the trade ticket to sell shares. The values are passed exactly as
 * entered; the sell use case decides whether they are valid.
 *
 * @param orderId the order's unique id, created by the trade ticket and reused by every click
 *     until the order changes, so the same order is never sold twice
 * @param ticker the stock symbol to sell, such as {@code AAPL}
 * @param amount the number of whole shares to sell
 */
public record SellInputData(String orderId, String ticker, long amount) {
}
