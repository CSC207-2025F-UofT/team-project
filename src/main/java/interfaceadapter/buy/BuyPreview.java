package interfaceadapter.buy;

/**
 * What the ticket shows before the user clicks "Buy" or "Sell": the current price, the fee,
 * and the estimated total of a buy or proceeds of a sale, in integer cents. It names the
 * order it prices, so the ticket can ignore a preview that arrives after the user typed
 * something else.
 *
 * @param ticker the stock that was priced, in upper case
 * @param shares the number of shares that was priced
 * @param pricePerShareCents the current price, in cents
 * @param commissionCents the fee, in cents
 * @param estimatedTotalCents shares times price plus the fee, in cents
 * @param estimatedProceedsCents shares times price minus the fee, in cents
 */
public record BuyPreview(
    String ticker,
    long shares,
    long pricePerShareCents,
    long commissionCents,
    long estimatedTotalCents,
    long estimatedProceedsCents) {}
