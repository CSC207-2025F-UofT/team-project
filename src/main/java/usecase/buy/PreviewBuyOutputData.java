package usecase.buy;

import entity.Money;

/**
 * What a buy would cost, and what a sale would bring in, at the current price. The real price
 * is fetched again when the order is filled, so both can still change; the fee is decided by
 * the same commission policy as buying and selling.
 *
 * @param ticker the stock symbol, in upper case
 * @param shares the number of shares
 * @param pricePerShare the current market price
 * @param commission the fee the commission policy would charge
 * @param estimatedTotal what buying would cost: {@code shares * pricePerShare + commission}
 * @param estimatedProceeds what selling would bring in: {@code shares * pricePerShare -
 *     commission}, negative when the fee is more than the sale
 */
public record PreviewBuyOutputData(
    String ticker, long shares, Money pricePerShare, Money commission, Money estimatedTotal,
    Money estimatedProceeds) {
}
