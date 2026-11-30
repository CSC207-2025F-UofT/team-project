package dataaccess;

import entity.Account;
import entity.JournalEntry;
import entity.User;
import java.util.Objects;
import java.util.Optional;
import usecase.login.LoginUserDataAccessInterface;
import usecase.signup.SignupUserDataAccessInterface;

/** Keeps users in SQLite, for sign-up and login. */
public class SqliteUserDataAccessObject
    implements SignupUserDataAccessInterface, LoginUserDataAccessInterface {

  private final SqliteDatabase database;
  private final UsersTable users = new UsersTable();
  private final AccountsTable accounts = new AccountsTable();
  private final JournalEntriesTable journalEntries = new JournalEntriesTable();

  /**
   * Creates the data access object.
   *
   * @param database where everything is kept
   * @throws NullPointerException if {@code database} is null
   */
  public SqliteUserDataAccessObject(SqliteDatabase database) {
    this.database = Objects.requireNonNull(database, "database");
  }

  /**
   * Returns whether a user with this username already exists, ignoring case.
   *
   * @param username the username to look for
   * @return true if the username is taken
   * @throws DatabaseException if the database fails
   */
  @Override
  public boolean existsByUsername(String username) {
    return findByUsername(username).isPresent();
  }

  /**
   * Saves a new user together with their account and opening deposit. All three are saved,
   * or none is.
   *
   * @param user the user to save
   * @param account the user's trading account, which holds no positions yet
   * @param openingDeposit the journal entry that puts the starting cash in the account
   * @throws IllegalStateException if a user with the same username (ignoring case) already
   *     exists; nothing is saved
   * @throws DatabaseException if the database fails; nothing is saved
   */
  @Override
  public void saveNewUser(User user, Account account, JournalEntry openingDeposit) {
    Objects.requireNonNull(user, "user");
    Objects.requireNonNull(account, "account");
    Objects.requireNonNull(openingDeposit, "openingDeposit");
    database.inTransaction(connection -> {
      users.insert(connection, user);
      accounts.insert(connection, account);
      journalEntries.insert(connection, openingDeposit, null);
    });
  }

  /**
   * Finds the user with this username, ignoring case.
   *
   * @param username the username to look for
   * @return the user, or an empty {@code Optional} if nobody has that username
   * @throws DatabaseException if the database fails
   */
  @Override
  public Optional<User> findByUsername(String username) {
    return database.read(connection -> users.findByUsername(connection, username));
  }
}
