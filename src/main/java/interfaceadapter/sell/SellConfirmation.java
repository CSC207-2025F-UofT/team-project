package interfaceadapter.sell;

/**
 * What the success screen shows after a sell is filled. Money is in integer cents, so the
 * screen can format it the same way as every other screen.
 *
 * @param ticker the stock that was sold, such as {@code AAPL}
 * @param shares the number of shares sold
 * @param pricePerShareCents the price each share sold for, in cents
 * @param proceedsCents what the shares sold for in total, in cents
 * @param commissionCents the fee charged, in cents
 * @param realizedGainCents the gain on the sale in cents; negative for a loss
 * @param cashAfterCents the cash in the account afterwards, in cents
 * @param sharesLeft how many shares of the stock are still held
 */
public record SellConfirmation(
    String ticker,
    long shares,
    long pricePerShareCents,
    long proceedsCents,
    long commissionCents,
    long realizedGainCents,
    long cashAfterCents,
    long sharesLeft) {}
