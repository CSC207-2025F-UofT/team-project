package interfaceadapter.buy;

/**
 * What the success screen shows after a buy is filled. Money is in integer cents, so the
 * screen can format it the same way as every other screen.
 *
 * @param ticker the stock that was bought, such as {@code AAPL}
 * @param shares the number of shares bought
 * @param pricePerShareCents the price paid for each share, in cents
 * @param commissionCents the fee charged, in cents
 * @param totalCostCents everything taken from cash (shares plus fee), in cents
 * @param cashAfterCents the cash left in the account, in cents
 */
public record BuyConfirmation(
    String ticker,
    long shares,
    long pricePerShareCents,
    long commissionCents,
    long totalCostCents,
    long cashAfterCents) {}
