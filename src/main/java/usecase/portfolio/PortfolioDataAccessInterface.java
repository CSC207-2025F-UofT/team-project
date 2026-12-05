package usecase.portfolio;

import entity.Account;
import entity.JournalEntry;
import java.util.List;
import java.util.Optional;

/**
 * The data the view-portfolio use case reads. The methods have the same signatures as the buy
 * and sell use cases', so the in-memory and SQLite data stores cover all of them with one
 * method each.
 */
public interface PortfolioDataAccessInterface {

  /**
   * Finds the trading account that belongs to a user, with the positions it holds.
   *
   * @param userId the id of the logged-in user
   * @return the user's account, or empty if they have none
   */
  Optional<Account> findAccountByUserId(String userId);

  /**
   * Returns every journal entry posted to an account, so its cash can be calculated.
   *
   * @param accountId the account whose entries are wanted
   * @return the account's journal entries, or an empty list if there are none
   */
  List<JournalEntry> findJournalEntries(String accountId);
}
