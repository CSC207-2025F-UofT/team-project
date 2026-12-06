package usecase.buy;

import entity.Money;

/**
 * What a buy would cost at the current price. The real price is fetched again when the order
 * is filled, so the total can still change; the fee is decided by the same commission policy.
 *
 * @param ticker the stock symbol, in upper case
 * @param shares the number of shares
 * @param pricePerShare the current market price
 * @param commission the fee the commission policy would charge
 * @param estimatedTotal {@code shares * pricePerShare + commission}
 */
public record PreviewBuyOutputData(
    String ticker, long shares, Money pricePerShare, Money commission, Money estimatedTotal) {
}
