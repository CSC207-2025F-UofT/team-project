package dataaccess;

import entity.JournalEntry;
import entity.LedgerAccount;
import entity.LedgerBalance;
import entity.Money;
import java.util.List;

/**
 * Reads the cost of the shares sold from a sale's journal entry. Both data stores take exactly
 * this amount off the position, so the ledger's Investments at cost always equals the sum of
 * the positions, even if more shares were bought while the sale was running.
 */
final class SaleCost {

  private SaleCost() {
  }

  /**
   * Returns what the sale's entry credits to Investments at cost.
   *
   * @param sellEntry the journal entry of a sale
   * @return the cost of the shares sold; zero or more
   */
  static Money of(JournalEntry sellEntry) {
    // Investments at cost grows with a debit, so a sale's credit gives a negative balance.
    return Money.ZERO.subtract(
        LedgerBalance.balanceOf(LedgerAccount.INVESTMENTS_AT_COST, List.of(sellEntry)));
  }
}
