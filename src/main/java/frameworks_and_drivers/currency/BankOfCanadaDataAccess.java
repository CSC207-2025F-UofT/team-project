package frameworks_and_drivers.currency;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigDecimal;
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

/**
 * Framework-level HTTP utility for Bank of Canada Valet exchange-rate data.
 *
 * This is deliberately not a use-case boundary. The use case depends on
 * ChangeCurrencyDataAccessInterface; JsonCurrencyDataAccess adapts this
 * external service to that boundary.
 */
public final class BankOfCanadaDataAccess {
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();

    private static final ConcurrentMap<String, BigDecimal> RATE_CACHE =
        new ConcurrentHashMap<>();

    private BankOfCanadaDataAccess() {
        // Utility class.
    }

    /**
     * Returns CAD per one unit of the requested currency for each available
     * Bank of Canada observation in the inclusive date range.
     */
    public static NavigableMap<LocalDate, BigDecimal> getCadPerUnitForRange(
            String currencyCode, LocalDate startDate, LocalDate endDate)
            throws IOException, InterruptedException {
        validateRequest(currencyCode, startDate, endDate);

        NavigableMap<LocalDate, BigDecimal> rates = new TreeMap<>();
        if ("CAD".equals(currencyCode)) {
            for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                rates.put(date, BigDecimal.ONE);
            }
            return rates;
        }

        String series = "FX" + currencyCode + "CAD";
        String url = "https://www.bankofcanada.ca/valet/observations/" + series
            + "/json?start_date=" + startDate + "&end_date=" + endDate;
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(15))
            .header("User-Agent", "FinanceTracker/1.0")
            .header("Accept", "application/json")
            .GET()
            .build();

        HttpResponse<String> response = HTTP_CLIENT.send(
            request, HttpResponse.BodyHandlers.ofString());
        System.out.println(response.body());
        if (response.statusCode() != 200) {
            throw new IOException(
                "Bank of Canada request failed: HTTP " + response.statusCode());
        }

        JSONObject json = new JSONObject(response.body());
        JSONArray observations = json.optJSONArray("observations");
        if (observations == null || observations.length() == 0) {
            throw new IOException("No exchange-rate observations were returned for "
                + currencyCode + ".");
        }

        for (int i = 0; i < observations.length(); i++) {
            JSONObject observation = observations.getJSONObject(i);
            String dateText = observation.optString("d", "");
            JSONObject seriesData = observation.optJSONObject(series);
            if (dateText.isEmpty() || seriesData == null) continue;

            String value = seriesData.optString("v", "");
            if (value.isEmpty() || "null".equals(value)) continue;

            LocalDate observationDate = LocalDate.parse(dateText);
            BigDecimal rate = new BigDecimal(value);
            if (rate.signum() <= 0) continue;

            String cacheKey = currencyCode + "|" + observationDate;
            BigDecimal cached = RATE_CACHE.putIfAbsent(cacheKey, rate);
            rates.put(observationDate, cached == null ? rate : cached);
        }

        if (rates.isEmpty()) {
            throw new IOException("No valid exchange-rate observations were returned for "
                + currencyCode + " between " + startDate + " and " + endDate + ".");
        }
        return rates;
    }

    private static void validateRequest(
            String currencyCode, LocalDate startDate, LocalDate endDate) {
        if (currencyCode == null || !currencyCode.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException(
                "Currency must be a three-letter ISO code.");
        }
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("A valid exchange-rate date range is required.");
        }
    }
}
