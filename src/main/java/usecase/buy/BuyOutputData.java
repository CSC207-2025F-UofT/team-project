package usecase.buy;

import entity.Money;

/**
 * The result of a filled buy order, passed to the presenter. It carries numbers, not a
 * message, so the presenter decides how the confirmation is worded.
 *
 * @param ticker the stock symbol that was bought, in upper case
 * @param shares the number of whole shares bought
 * @param pricePerShare the market price each share was bought at
 * @param totalCost everything taken from cash: {@code shares * pricePerShare + commission}
 * @param commission the fee charged for the trade (zero until commissions are added)
 * @param cashAfter the account's cash balance after the buy, read from the ledger
 */
public record BuyOutputData(
    String ticker,
    long shares,
    Money pricePerShare,
    Money totalCost,
    Money commission,
    Money cashAfter) {}
