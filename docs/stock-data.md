# Stock data

How the app gets prices, and how to work with the recorded data in tests. For a short overview, see
the [README](../README.md#apis).

## Providers

| API | Used for |
|---|---|
| [Finnhub](https://finnhub.io/docs/api) | Quotes, symbol search, company profile |
| [Twelve Data](https://twelvedata.com/docs) | Daily price history for charts, and fallback quotes |

Tested on 2026-10-29 with free-plan keys, using [`spike/MarketDataSpike.java`](../spike/MarketDataSpike.java).
Every endpoint we need returned data for AAPL and MSFT. One real response per endpoint is saved in
[`src/test/resources/api/`](../src/test/resources/api/).

| Endpoint | Provider | Result |
|---|---|---|
| Quote (`/quote`) | Finnhub | Works |
| Symbol search (`/search`) | Finnhub | Works |
| Company profile (`/stock/profile2`) | Finnhub | Works |
| Daily candles (`/stock/candle`) | Finnhub | **HTTP 403**, not on the free plan |
| US symbol list (`/stock/symbol?exchange=US`) | Finnhub | Works: 31,112 symbols with exchange codes, about 7 MB (checked 2026-10-31) |
| Daily time series (`/time_series`) | Twelve Data | Works |
| Quote (`/quote`) | Twelve Data | Works (used as the fallback) |

### Rate limits

Measured with `java spike/MarketDataSpike.java limits`:

- **Finnhub: 60 requests per minute.** 60 back-to-back quote calls succeeded in 5.2 s, and the 61st
  got HTTP 429 `Too many requests`. The `X-Ratelimit-Limit` and `X-Ratelimit-Remaining` response
  headers show the budget, so the gateway can read them.
- **Twelve Data: 8 credits per minute and 800 per day.** Each call costs 1 credit, including
  `/api_usage`. The 9th credit in a minute got HTTP 429 `run out of API credits for the current minute`.

### Decision

Finnhub serves quotes, symbol search and company profiles. Twelve Data serves daily price history
only, because Finnhub's candles need a paid plan. Twelve Data's 8 calls a minute is the tight
limit, so each symbol's daily history is cached and fetched at most once a day. The 60 Finnhub calls
a minute are shared by every screen that loads quotes (watchlist, portfolio), so those screens
should ask for several symbols together and stay well under the budget.

### When a provider fails

- If Finnhub fails or returns 429, quotes come from **Twelve Data `/quote`**, which works on the
  free plan.
- If Twelve Data is out of credits, charts show the **last cached history**.
- If both fail, the gateway throws `StockDataUnavailableException` and the screen shows an error
  instead of prices.

## Stock data in the code

Use cases get all stock data through
[`usecase.shared.StockDataGateway`](../src/main/java/usecase/shared/StockDataGateway.java):
`search`, `getQuote`, `getProfile` and `getDailyHistory`. Each one throws the checked
`StockDataUnavailableException` when data can't be fetched, so every interactor has to handle it.

## The real gateway

[`dataaccess.RealStockDataGateway`](../src/main/java/dataaccess/RealStockDataGateway.java) is the
gateway in real data mode, built by `AppBuilder` when both API keys are set. It uses two clients in
`dataaccess`, which share one HTTP client
([`ApiClient`](../src/main/java/dataaccess/ApiClient.java)) with a 30-second limit per request:

| Method | Comes from | When that fails |
|---|---|---|
| `search` | Finnhub `/search`, plus the US symbol list for each result's exchange | Throws |
| `getQuote` | Finnhub `/quote` | Twelve Data `/quote`; throws if that fails too |
| `getProfile` | Finnhub `/stock/profile2` | Throws |
| `getDailyHistory` | Twelve Data `/time_series` | The last history fetched, however old; throws if there is none |

- **API keys go in request headers, never in URLs** (`X-Finnhub-Token` and
  `Authorization: apikey ...`), so they can't end up in an error message or a log.
- **Daily history is fetched at most once a day per ticker, a year at a time.** The 1M, 6M and 1Y
  charts all come from that one fetch, so viewing a stock costs one Twelve Data credit a day. "Today"
  is the date in New York. The history is kept in memory only, so restarting the app fetches it
  again.
- **Search needs an exchange, which Finnhub's `/search` doesn't return.** It comes from Finnhub's US
  symbol list, `/stock/symbol?exchange=US`: one free call that returned 31,159 symbols with their
  exchange code (`XNAS` = NASDAQ, `XNYS` = NYSE) on 2026-12-01. It's about 7 MB, so it is fetched at
  most once a day and saved to `data/finnhub-us-symbols.tsv` (about 330 KB) for the next run. If it
  is more than a day old and Finnhub fails, the old copy is used. Results not in the list are foreign
  listings (such as `603020.SS`) and are dropped. Never call `/stock/profile2` once per search
  result: one search for "apple" returned 11 results, which would use up the quote budget.

### What the services send

Checked live on 2026-12-01:

- **Finnhub** answers an unknown ticker's quote with HTTP 200 and all zeros (`"t": 0`), and its
  profile with `{}`. Both become `StockDataUnavailableException`.
- **Twelve Data** answers problems with a matching HTTP status and a JSON error in the body: 400
  `No data is available on the specified dates` (a weekend, for example), 401 for a missing or bad
  key, 404 for an unknown ticker and 429 when out of credits. The gateway treats 400 "no data" as an
  empty history.
- **Twelve Data's `end_date` leaves that day out** for daily data: asking for 2026-11-23 to
  2026-11-25 returned only the 23rd and 24th. The client asks for one day more.

## The fake gateway

[`dataaccess.FakeStockDataGateway`](../src/main/java/dataaccess/FakeStockDataGateway.java) serves
real recorded responses for **AAPL, MSFT, GOOGL, AMZN and NVDA**: quote, profile and one year of
daily history (2025-10-20 to 2026-10-30). Use it in every test that needs stock data; tests must
never call the real APIs.

**Fix the clock to the last recorded day.** The recorded history stops at
`FakeStockDataGateway.LAST_RECORDED_DAY` (2026-10-30). Anything that works out dates from today,
like the chart's 1M, 6M and 1Y ranges, must use a `Clock` fixed to that day when running on the
fake, in tests and in fake data mode. With the real date, the 1M chart is empty from 2026-12-01,
the 6M chart from 2027-05-01 and the 1Y chart from 2027-10-31.

The recorded files are in [`src/main/resources/fake-stock-data/`](../src/main/resources/fake-stock-data/).
They are main resources, not test resources, because the running app uses them in fake data mode.
Provider parsing tests can use them as well as the responses in `src/test/resources/api/`.

### Re-recording or adding tickers

Each ticker costs one Twelve Data credit, at most 8 a minute:

```bash
java spike/MarketDataSpike.java fake AAPL MSFT GOOGL AMZN NVDA
```

- **Adding a ticker:** also add it to `FakeStockDataGateway.TICKERS`, or the fake won't load it.
- **Re-recording:** the new data has new prices and dates, so the build fails until you update the
  values `FakeStockDataGatewayTest` checks (for example AAPL's price, quote time and the number of
  trading days), `FIRST_RECORDED_DAY` and `LAST_RECORDED_DAY` in the fake, and the dates on this
  page.
