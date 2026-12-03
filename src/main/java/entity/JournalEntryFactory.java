package entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Standard recipes for journal entries, so nobody writes debits and credits by hand.
 *
 * <p>SCRUM-25 owns this class and adds {@code forSell}. Until then it has the two recipes
 * other tickets needed first: the opening deposit (written for SCRUM-26 sign-up) and the buy
 * (written for SCRUM-33). SCRUM-25 may change either one as long as the use case that calls
 * it is updated with it.
 */
public final class JournalEntryFactory {

  private JournalEntryFactory() {
  }

  /**
   * Creates the entry for money put into an account: debit Cash, credit Contributed capital.
   *
   * @param entryId unique id of the new entry
   * @param accountId the trading account receiving the money
   * @param postedAt when the deposit happened
   * @param amount how much was deposited; must be greater than zero
   * @return a balanced two-line entry
   * @throws NullPointerException if any argument is null
   * @throws IllegalArgumentException if {@code amount} is not greater than zero
   */
  public static JournalEntry forOpeningDeposit(
      String entryId, String accountId, Instant postedAt, Money amount) {
    return new JournalEntry(entryId, accountId, "Opening deposit", postedAt, List.of(
        new LedgerLine(LedgerAccount.CASH, EntrySide.DEBIT, amount),
        new LedgerLine(LedgerAccount.CONTRIBUTED_CAPITAL, EntrySide.CREDIT, amount)));
  }

  /**
   * Creates the entry for a filled buy: debit Investments at cost for the shares, debit
   * Commission expense for the fee, and credit Cash for both together. With no commission the
   * Commission expense line is left out, because a ledger line can't be zero.
   *
   * <p>The account, the amount and the description all come from the trade, so the entry
   * can't disagree with it.
   *
   * @param entryId unique id of the new entry
   * @param postedAt when the buy happened
   * @param trade the trade that filled the buy order; its account is the entry's account
   * @param commission the fee charged for the trade; zero or more
   * @return a balanced entry with two lines, or three when there is a commission
   * @throws NullPointerException if any argument is null
   * @throws IllegalArgumentException if {@code trade} is a sell or {@code commission} is
   *     negative
   */
  public static JournalEntry forBuy(
      String entryId, Instant postedAt, Trade trade, Money commission) {
    Objects.requireNonNull(trade, "trade");
    Objects.requireNonNull(commission, "commission");
    if (trade.side() != OrderSide.BUY) {
      throw new IllegalArgumentException("Trade " + trade.id() + " is a sell, not a buy");
    }
    if (commission.isNegative()) {
      throw new IllegalArgumentException("Commission can't be negative: " + commission);
    }
    Money sharesCost = trade.total();
    List<LedgerLine> lines = new ArrayList<>();
    lines.add(new LedgerLine(LedgerAccount.INVESTMENTS_AT_COST, EntrySide.DEBIT, sharesCost));
    if (commission.isPositive()) {
      lines.add(new LedgerLine(LedgerAccount.COMMISSION_EXPENSE, EntrySide.DEBIT, commission));
    }
    lines.add(new LedgerLine(LedgerAccount.CASH, EntrySide.CREDIT, sharesCost.add(commission)));
    String description = "Buy " + trade.quantity() + " " + trade.ticker();
    return new JournalEntry(entryId, trade.accountId(), description, postedAt, lines);
  }
}
