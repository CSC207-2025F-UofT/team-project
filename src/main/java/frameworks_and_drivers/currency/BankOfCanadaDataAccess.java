package frameworks_and_drivers.currency;

import org.json.JSONArray;
import org.json.JSONObject;
import use_case.change_currency.BankOfCanadaDataAccessInterface;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Outer-layer HTTP client for Bank of Canada Valet foreign-exchange observations. */
public final class BankOfCanadaDataAccess implements BankOfCanadaDataAccessInterface {
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    private static final ConcurrentMap<String, CachedRateRange> RANGE_CACHE = new ConcurrentHashMap<>();

    private final String currencyCode;
    private final LocalDate date;
    private final BigDecimal exchangeRate;

    public BankOfCanadaDataAccess(String currencyCode, LocalDate date)
        throws IOException, InterruptedException {
        validate(currencyCode, date);
        this.currencyCode = currencyCode;
        this.date = date;
        this.exchangeRate = "CAD".equals(currencyCode)
            ? BigDecimal.ONE
            : getRateForDate(getCadPerUnitForRange(currencyCode, date, date), date);
    }

    private static void validate(String currencyCode, LocalDate date) {
        if (currencyCode == null || !currencyCode.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency must be a three-letter ISO code.");
        }
        if (date == null) throw new IllegalArgumentException("An exchange-rate date is required.");
    }

    /**
     * Loads a whole observation range with one request. Callers displaying many
     * transactions can therefore fetch once per currency instead of once per row.
     */
    public static NavigableMap<LocalDate, BigDecimal> getCadPerUnitForRange(
        String currencyCode, LocalDate startDate, LocalDate endDate)
        throws IOException, InterruptedException {
        validate(currencyCode, startDate);
        if (endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("The end date must not precede the start date.");
        }
        if ("CAD".equals(currencyCode)) {
            NavigableMap<LocalDate, BigDecimal> cad = new TreeMap<>();
            cad.put(startDate, BigDecimal.ONE);
            cad.put(endDate, BigDecimal.ONE);
            return cad;
        }

        CachedRateRange cached = RANGE_CACHE.get(currencyCode);
        if (cached != null && !cached.startDate.isAfter(startDate)
            && !cached.endDate.isBefore(endDate)) {
            return new TreeMap<>(cached.rates);
        }

        String series = "FX" + currencyCode + "CAD";
        String url = "https://www.bankofcanada.ca/valet/observations/" + series
            + "/json?start_date=" + startDate.minusDays(7) + "&end_date=" + endDate;
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(15))
            .GET()
            .build();
        HttpResponse<String> response = HTTP_CLIENT.send(
            request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Bank of Canada request failed: HTTP " + response.statusCode());
        }

        JSONObject json;
        try {
            json = new JSONObject(response.body());
        } catch (RuntimeException exception) {
            throw new IOException("Bank of Canada returned invalid JSON.", exception);
        }
        JSONArray observations = json.optJSONArray("observations");
        if (observations == null || observations.length() == 0) {
            throw new IOException("No exchange-rate observations are available for "
                + currencyCode + " in the requested date range.");
        }

        NavigableMap<LocalDate, BigDecimal> rates = new TreeMap<>();
        for (int i = 0; i < observations.length(); i++) {
            JSONObject observation = observations.getJSONObject(i);
            JSONObject seriesData = observation.optJSONObject(series);
            if (seriesData == null) continue;
            String value = seriesData.optString("v", "");
            if (value.isEmpty() || "null".equals(value)) continue;
            BigDecimal rate;
            try {
                rate = new BigDecimal(value);
            } catch (NumberFormatException exception) {
                continue;
            }
            if (rate.signum() <= 0) continue;
            LocalDate observationDate = LocalDate.parse(observation.getString("d"));
            rates.put(observationDate, rate);
        }

        if (rates.isEmpty() || rates.floorEntry(startDate) == null) {
            throw new IOException("No valid exchange-rate observation is available for "
                + currencyCode + " on or before " + startDate + ".");
        }

        CachedRateRange loaded = new CachedRateRange(startDate, endDate, rates);
        RANGE_CACHE.put(currencyCode, loaded);
        return new TreeMap<>(rates);
    }

    /** Returns the latest published observation on or before the requested date. */
    public static BigDecimal getRateForDate(
        NavigableMap<LocalDate, BigDecimal> rates, LocalDate requestedDate) throws IOException {
        if (rates == null || requestedDate == null) {
            throw new IOException("Exchange-rate data is unavailable.");
        }
        Map.Entry<LocalDate, BigDecimal> observation = rates.floorEntry(requestedDate);
        if (observation == null) {
            throw new IOException("No exchange-rate observation is available for " + requestedDate + ".");
        }
        return observation.getValue();
    }

    @Override
    public BigDecimal getCadPerUnit(String currencyCode, LocalDate date) {
        return exchangeRate;
    }

    @Override
    public String getCurrencyCode(String currencyCode, LocalDate date) {
        return this.currencyCode;
    }

    @Override
    public LocalDate getDate(String currencyCode, LocalDate date) {
        return this.date;
    }

    @Override
    public BigDecimal exchangeCurrency(BankOfCanadaDataAccess fromCurrency,
                                       BankOfCanadaDataAccess toCurrency) {
        return fromCurrency.exchangeRate.divide(toCurrency.exchangeRate, MathContext.DECIMAL64);
    }

    private static final class CachedRateRange {
        private final LocalDate startDate;
        private final LocalDate endDate;
        private final NavigableMap<LocalDate, BigDecimal> rates;

        private CachedRateRange(LocalDate startDate, LocalDate endDate,
                                NavigableMap<LocalDate, BigDecimal> rates) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.rates = new TreeMap<>(rates);
        }
    }
}
