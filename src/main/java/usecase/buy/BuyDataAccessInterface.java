package usecase.buy;

import entity.Account;
import entity.JournalEntry;
import entity.Order;
import entity.Trade;
import java.util.List;
import java.util.Optional;

/**
 * The data the buy use case reads and saves. The in-memory and SQLite data stores both
 * implement it, so the buy use case works the same with either.
 */
public interface BuyDataAccessInterface {

  /**
   * Checks whether an order with this id was already saved, whatever its status.
   *
   * @param orderId the order id to look for
   * @return {@code true} if an order with this id exists
   */
  boolean existsByOrderId(String orderId);

  /**
   * Finds the trading account that belongs to a user.
   *
   * @param userId the id of the logged-in user
   * @return the user's account, or empty if they have none
   */
  Optional<Account> findAccountByUserId(String userId);

  /**
   * Returns every journal entry posted to an account, so its cash balance can be calculated.
   *
   * @param accountId the account whose entries are wanted
   * @return the account's journal entries, or an empty list if there are none
   */
  List<JournalEntry> findJournalEntries(String accountId);

  /**
   * Saves a filled buy all-or-nothing: the order, the trade, the account's position and the
   * journal entry are either all saved or none of them are. The store adds the trade's shares
   * to the position itself, only after the order id has passed the duplicate check, so a
   * refused order never changes the position. Everything belongs to the account named by
   * {@code order.getAccountId()}. The sell use case saves through this same method: for a
   * SELL order the store takes the shares off the position instead (see
   * {@code usecase.sell.SellDataAccessInterface}).
   *
   * @param order the filled order
   * @param trade the trade that filled it
   * @param journalEntry the ledger entry that moves the cash
   * @throws DuplicateOrderException if an order with the same id was already saved; nothing
   *     is saved in that case
   */
  void executeTrade(Order order, Trade trade, JournalEntry journalEntry);

  /**
   * Saves an order that was rejected, so it shows in the order history and its id can't be
   * used again. Nothing else changes.
   *
   * @param order the rejected order, which names the account that placed it
   * @throws DuplicateOrderException if an order with the same id was already saved
   */
  void saveRejectedOrder(Order order);
}
