package frameworks_and_drivers.currency;

import org.json.JSONObject;
import use_case.change_currency.BankOfCanadaDataAccessInterface;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;

/** Outer-layer HTTP client for Bank of Canada Valet foreign-exchange observations. */
public final class BankOfCanadaDataAccess implements BankOfCanadaDataAccessInterface {
    private final HttpClient httpClient;
    private String currencyCode;
    private LocalDate date;
    private BigDecimal exchangeRate;

    public BankOfCanadaDataAccess(String CurrencyCode, LocalDate date) throws IOException, InterruptedException {
        this.httpClient = HttpClient.newHttpClient();
        this.currencyCode = CurrencyCode;
        this.date = date;

        if (currencyCode.equals("CAD")) {
          this.exchangeRate = new BigDecimal(1);
          return;
        }

        String series = "FX" + this.currencyCode + "CAD";
        String url = "https://www.bankofcanada.ca/valet/observations/" + series
          + "/json?start_date=" + this.date + "&end_date=" + this.date;
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
          throw new IOException("Bank of Canada request failed: HTTP " + response.statusCode());
        }

        JSONObject json = new JSONObject(response.body());
        if (json.getJSONArray("observations").length() == 0) {
          throw new IOException("No exchange-rate observation is available for " + date + ".");
      }
        String value = json.getJSONArray("observations").getJSONObject(0)
           .getJSONObject(series).get("v").toString();

        this.exchangeRate = new BigDecimal(value);
    }

    @Override
    public BigDecimal getCadPerUnit(String CurrencyCode, LocalDate date) throws IOException, InterruptedException {
      BankOfCanadaDataAccess thisData = new BankOfCanadaDataAccess(CurrencyCode, date);
      return thisData.exchangeRate;}

    @Override
    public String getCurrencyCode(String CurrencyCode, LocalDate date) throws IOException, InterruptedException {
      BankOfCanadaDataAccess thisData = new BankOfCanadaDataAccess(CurrencyCode, date);
      return thisData.currencyCode;}

    @Override
    public LocalDate getDate(String CurrencyCode, LocalDate date) throws IOException, InterruptedException {
      BankOfCanadaDataAccess thisData = new BankOfCanadaDataAccess(CurrencyCode, date);
      return thisData.date;}

    @Override
    public BigDecimal exchangeCurrency(BankOfCanadaDataAccess fromCurrency, BankOfCanadaDataAccess toCurrency) throws IOException, InterruptedException {
      return fromCurrency.getCadPerUnit(fromCurrency.currencyCode, fromCurrency.date).divide( toCurrency.getCadPerUnit(toCurrency.currencyCode, toCurrency.date))
         ;}
  }
