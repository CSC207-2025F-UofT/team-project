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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Outer-layer HTTP client for Bank of Canada Valet foreign-exchange observations. */
public final class BankOfCanadaDataAccess implements BankOfCanadaDataAccessInterface {
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    private static final ConcurrentMap<String, BigDecimal> RATE_CACHE = new ConcurrentHashMap<>();

    private final String currencyCode;
    private final LocalDate date;
    private final BigDecimal exchangeRate;

    public BankOfCanadaDataAccess(String currencyCode, LocalDate date)
        throws IOException, InterruptedException {
        if (currencyCode == null || !currencyCode.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency must be a three-letter ISO code.");
        }
        if (date == null) throw new IllegalArgumentException("An exchange-rate date is required.");

        this.currencyCode = currencyCode;
        this.date = date;
        this.exchangeRate = loadRate(currencyCode, date);
    }

    private static BigDecimal loadRate(String currencyCode, LocalDate date)
        throws IOException, InterruptedException {
        if ("CAD".equals(currencyCode)) return BigDecimal.ONE;

        String cacheKey = currencyCode + "|" + date;
        BigDecimal cached = RATE_CACHE.get(cacheKey);
        if (cached != null) return cached;

        String series = "FX" + currencyCode + "CAD";
        String url = "https://www.bankofcanada.ca/valet/observations/" + series
            + "/json?start_date=" + date.minusDays(7) + "&end_date=" + date;
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(10))
            .GET()
            .build();
        HttpResponse<String> response = HTTP_CLIENT.send(
            request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Bank of Canada request failed: HTTP " + response.statusCode());
        }

        JSONObject json = new JSONObject(response.body());
        JSONArray observations = json.optJSONArray("observations");
        if (observations == null || observations.length() == 0) {
            throw new IOException("No exchange-rate observation is available for " + date + ".");
        }

        BigDecimal rate = null;
        // Work backwards to tolerate an observation with a missing value.
        for (int i = observations.length() - 1; i >= 0; i--) {
            JSONObject observation = observations.getJSONObject(i);
            JSONObject seriesData = observation.optJSONObject(series);
            if (seriesData == null) continue;
            String value = seriesData.optString("v", "");
            if (value.isEmpty() || "null".equals(value)) continue;
            rate = new BigDecimal(value);
            break;
        }
        if (rate == null || rate.signum() <= 0) {
            throw new IOException("No valid exchange-rate observation is available for " + date + ".");
        }

        BigDecimal previous = RATE_CACHE.putIfAbsent(cacheKey, rate);
        return previous == null ? rate : previous;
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
}
