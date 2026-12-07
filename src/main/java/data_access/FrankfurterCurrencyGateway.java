package data_access;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.json.JSONObject;
import use_case.currency_conversion.CurrencyConversionGateway;

public class FrankfurterCurrencyGateway
        implements CurrencyConversionGateway {

    private final String rateUrl;

    public FrankfurterCurrencyGateway() {
        this("https://api.frankfurter.dev/v2/rate");
    }

    FrankfurterCurrencyGateway(String rateUrl) {
        this.rateUrl = rateUrl;
    }

    @Override
    public double getExchangeRate(
            String fromCurrency,
            String toCurrency){
        String url = rateUrl + "/" + fromCurrency + "/" + toCurrency;
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "API returned status" + response.statusCode()
                );
            }

            JSONObject json = new JSONObject(response.body());

            return json.getDouble("rate");
        }catch (IOException e) {
            throw new RuntimeException(
                    "Failed to connect to Frankfurter API", e
            );
        }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    "API request interrupted", e
            );
        }

    }
}
