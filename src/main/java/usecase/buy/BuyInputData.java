package usecase.buy;

/**
 * What the user entered on the trade ticket to buy shares. The values are passed exactly as
 * entered; the buy use case decides whether they are valid.
 *
 * @param orderId the order's unique id, created by the trade ticket when it opens (or when a
 *     field changes) and reused by every click until then, so the same order is never bought
 *     twice
 * @param ticker the stock symbol to buy, such as {@code AAPL}
 * @param amount the number of whole shares to buy
 */
public record BuyInputData(String orderId, String ticker, long amount) {
}
