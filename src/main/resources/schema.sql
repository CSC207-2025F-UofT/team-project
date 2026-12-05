-- The database's tables. SqliteDatabase runs this file every time the app starts, so every
-- statement must be safe to run again. New tables can simply be added, but after changing an
-- existing one, raise SqliteDatabase.SCHEMA_VERSION: IF NOT EXISTS leaves old tables as they are.
--
-- Conventions:
--   * STRICT makes column types real rules: an INTEGER column refuses anything that
--     isn't a whole number.
--   * Money is whole cents (*_cents). Times are milliseconds since 1970-01-01 UTC (*_millis).
--   * Enums are stored by name, and each CHECK lists the names the Java enum has.
--   * Cash isn't stored: it is calculated from the journal entries (docs/ledger.md).

-- NOCASE makes "Alice" and "alice" the same username.
CREATE TABLE IF NOT EXISTS users (
  id            TEXT NOT NULL PRIMARY KEY,
  username      TEXT NOT NULL UNIQUE COLLATE NOCASE,
  password_hash TEXT NOT NULL
) STRICT;

-- UNIQUE: each user owns one trading account.
CREATE TABLE IF NOT EXISTS accounts (
  id      TEXT NOT NULL PRIMARY KEY,
  user_id TEXT NOT NULL UNIQUE REFERENCES users (id)
) STRICT;

-- One row per ticker an account holds. A position with no shares left has no row.
CREATE TABLE IF NOT EXISTS positions (
  account_id       TEXT    NOT NULL REFERENCES accounts (id),
  ticker           TEXT    NOT NULL,
  quantity         INTEGER NOT NULL CHECK (quantity > 0),
  total_cost_cents INTEGER NOT NULL CHECK (total_cost_cents > 0),
  PRIMARY KEY (account_id, ticker)
) STRICT;

-- The primary key is what blocks a repeated order id. Every order is a market order.
CREATE TABLE IF NOT EXISTS orders (
  id         TEXT    NOT NULL PRIMARY KEY,
  account_id TEXT    NOT NULL REFERENCES accounts (id),
  ticker     TEXT    NOT NULL,
  side       TEXT    NOT NULL CHECK (side IN ('BUY', 'SELL')),
  quantity   INTEGER NOT NULL CHECK (quantity > 0),
  status     TEXT    NOT NULL CHECK (status IN ('PENDING', 'FILLED', 'REJECTED'))
) STRICT;

-- UNIQUE: an order is filled by one trade at most. The account, ticker, quantity and side are
-- the order's, so they aren't repeated here.
CREATE TABLE IF NOT EXISTS trades (
  id                    TEXT    NOT NULL PRIMARY KEY,
  order_id              TEXT    NOT NULL UNIQUE REFERENCES orders (id),
  price_per_share_cents INTEGER NOT NULL CHECK (price_per_share_cents > 0),
  sold_at_millis        INTEGER NOT NULL
) STRICT;

-- trade_id is the trade that moved the cash, or NULL if it wasn't a trade (the opening deposit).
CREATE TABLE IF NOT EXISTS journal_entries (
  id               TEXT    NOT NULL PRIMARY KEY,
  account_id       TEXT    NOT NULL REFERENCES accounts (id),
  trade_id         TEXT    UNIQUE REFERENCES trades (id),
  description      TEXT    NOT NULL,
  posted_at_millis INTEGER NOT NULL
) STRICT;

-- Every buy reads all of the account's entries, so finding them must not scan the whole table.
CREATE INDEX IF NOT EXISTS journal_entries_by_account ON journal_entries (account_id);

-- The lines of each entry, numbered from 1 so they are read back in the same order.
CREATE TABLE IF NOT EXISTS journal_lines (
  entry_id       TEXT    NOT NULL REFERENCES journal_entries (id),
  line_number    INTEGER NOT NULL CHECK (line_number >= 1),
  ledger_account TEXT    NOT NULL CHECK (ledger_account IN (
    'CASH', 'INVESTMENTS_AT_COST', 'COMMISSION_EXPENSE', 'CONTRIBUTED_CAPITAL',
    'REALIZED_GAINS')),
  side           TEXT    NOT NULL CHECK (side IN ('DEBIT', 'CREDIT')),
  amount_cents   INTEGER NOT NULL CHECK (amount_cents > 0),
  PRIMARY KEY (entry_id, line_number)
) STRICT;

-- The stocks each user follows without buying them (US-09). position numbers them from 1 in
-- the order they were added. The primary key keeps a ticker on a user's list at most once;
-- the 50-stock limit is checked by the Watchlist entity.
CREATE TABLE IF NOT EXISTS watchlist (
  user_id  TEXT    NOT NULL REFERENCES users (id),
  ticker   TEXT    NOT NULL,
  position INTEGER NOT NULL CHECK (position >= 1),
  PRIMARY KEY (user_id, ticker)
) STRICT;
