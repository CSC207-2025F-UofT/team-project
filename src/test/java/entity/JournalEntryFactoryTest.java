package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class JournalEntryFactoryTest {

  private static final Instant NOW = Instant.parse("2026-11-17T14:30:00Z");

  @Test
  void forOpeningDeposit_hundredThousand_putsItInCashAndContributedCapital() {
    // Inputs
    Money amount = Money.of("100000.00");

    // Action
    JournalEntry entry = JournalEntryFactory.forOpeningDeposit("entry-1", "acc-1", NOW, amount);

    // Assertion
    assertEquals("entry-1", entry.id());
    assertEquals("acc-1", entry.accountId());
    assertEquals(NOW, entry.postedAt());
    List<JournalEntry> entries = List.of(entry);
    assertEquals(amount, LedgerBalance.balanceOf(LedgerAccount.CASH, entries));
    assertEquals(amount, LedgerBalance.balanceOf(LedgerAccount.CONTRIBUTED_CAPITAL, entries));
  }

  @Test
  void forOpeningDeposit_zeroAmount_throws() {
    // Action / Assertion
    assertThrows(IllegalArgumentException.class,
        () -> JournalEntryFactory.forOpeningDeposit("entry-1", "acc-1", NOW, Money.ZERO));
  }

  @Test
  void forBuy_withCommission_matchesTheLedgerDocExample() {
    // Inputs: docs/ledger.md, "Buy 10 AAPL at $150 with a $1 fee"
    Trade trade = new Trade("AAPL", OrderSide.BUY, 10, Money.of("150.00"), NOW, "acc-1", "trade-1");

    // Action
    JournalEntry entry = JournalEntryFactory.forBuy("entry-1", NOW, trade, Money.of("1.00"));

    // Assertion
    assertEquals(List.of(
        new LedgerLine(LedgerAccount.INVESTMENTS_AT_COST, EntrySide.DEBIT, Money.of("1500.00")),
        new LedgerLine(LedgerAccount.COMMISSION_EXPENSE, EntrySide.DEBIT, Money.of("1.00")),
        new LedgerLine(LedgerAccount.CASH, EntrySide.CREDIT, Money.of("1501.00"))),
        entry.lines());
  }

  @Test
  void forBuy_sellTrade_throws() {
    // Inputs
    Trade sell = new Trade(
        "AAPL", OrderSide.SELL, 10, Money.of("190.00"), NOW, "acc-1", "trade-1");

    // Action / Assertion
    assertThrows(IllegalArgumentException.class,
        () -> JournalEntryFactory.forBuy("entry-1", NOW, sell, Money.ZERO));
  }

  @Test
  void forBuy_zeroCommission_leavesOutTheCommissionLine() {
    // Inputs
    Trade trade = new Trade("AAPL", OrderSide.BUY, 10, Money.of("190.00"), NOW, "acc-1", "trade-1");

    // Action
    JournalEntry entry = JournalEntryFactory.forBuy("entry-1", NOW, trade, Money.ZERO);

    // Assertion
    assertEquals(List.of(
        new LedgerLine(LedgerAccount.INVESTMENTS_AT_COST, EntrySide.DEBIT, Money.of("1900.00")),
        new LedgerLine(LedgerAccount.CASH, EntrySide.CREDIT, Money.of("1900.00"))),
        entry.lines());
  }

  @Test
  void forBuy_trade_takesAccountAndDescriptionFromIt() {
    // Inputs
    Trade trade = new Trade("AAPL", OrderSide.BUY, 10, Money.of("190.00"), NOW, "acc-1", "trade-1");

    // Action
    JournalEntry entry = JournalEntryFactory.forBuy("entry-1", NOW, trade, Money.ZERO);

    // Assertion
    assertEquals("entry-1", entry.id());
    assertEquals("acc-1", entry.accountId());
    assertEquals("Buy 10 AAPL", entry.description());
    assertEquals(NOW, entry.postedAt());
  }

  @Test
  void forBuy_afterDeposit_cashDropsByCostPlusCommission() {
    // Inputs
    JournalEntry deposit =
        JournalEntryFactory.forOpeningDeposit("entry-0", "acc-1", NOW, Money.of("10000.00"));
    Trade trade = new Trade("AAPL", OrderSide.BUY, 10, Money.of("150.00"), NOW, "acc-1", "trade-1");

    // Action
    JournalEntry buy = JournalEntryFactory.forBuy("entry-1", NOW, trade, Money.of("1.00"));

    // Assertion: the ledger doc's worked example, $10,000 - $1,501
    List<JournalEntry> entries = List.of(deposit, buy);
    assertEquals(Money.of("8499.00"), LedgerBalance.balanceOf(LedgerAccount.CASH, entries));
    assertEquals(Money.of("1500.00"),
        LedgerBalance.balanceOf(LedgerAccount.INVESTMENTS_AT_COST, entries));
  }

  @Test
  void forBuy_negativeCommission_throws() {
    // Inputs
    Trade trade = new Trade("AAPL", OrderSide.BUY, 10, Money.of("190.00"), NOW, "acc-1", "trade-1");

    // Action / Assertion
    assertThrows(IllegalArgumentException.class,
        () -> JournalEntryFactory.forBuy("entry-1", NOW, trade, Money.of("-1.00")));
  }

  @Test
  void forBuy_nullTrade_throws() {
    // Action / Assertion
    assertThrows(NullPointerException.class,
        () -> JournalEntryFactory.forBuy("entry-1", NOW, null, Money.ZERO));
  }
}
