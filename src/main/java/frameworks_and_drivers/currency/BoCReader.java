package frameworks_and_drivers.currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BoCReader {
  private String source = "data/ExchangeRates.csv";
  private String[] allCurrencies;
  private ArrayList<LocalDate> allDates;
  private ArrayList<ArrayList<BigDecimal>> allRates;

  public BoCReader(String source) throws IOException {
    this.source = source;

    List<String> lines = Files.readAllLines(
        Path.of(source));

    String headers = lines.get(43).replace("\"", "");
    String[] allHeaders = headers.split(",");

    String[] allCurrencies = Arrays.copyOfRange(allHeaders, 1, allHeaders.length);

    for (int i = 0; i < allCurrencies.length; i++) {
      allCurrencies[i] = allCurrencies[i].substring(2, 5);
    }

    this.allCurrencies = allCurrencies;

    ArrayList<LocalDate> allDates = new ArrayList<>();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    int startRow = 44;

    for (int i = startRow; i < lines.size(); i++) {
      String[] allValues = lines.get(i).replace("\"", "").split(",", -1);
      LocalDate date = LocalDate.parse(allValues[0], formatter);
      allDates.add(date);
    }

    this.allDates = allDates;

    ArrayList<ArrayList<BigDecimal>> allRatesList = new ArrayList<>();

    this.allRates = allRatesList;
    for (int j = 1; j <= allCurrencies.length; j++) {
      ArrayList<BigDecimal> allCurrency = new ArrayList<>();
      allRatesList.add(allCurrency);
      for (int i = startRow; i < lines.size(); i++) {
        String[] allRates = lines.get(i).replace("\"", "").split(",", -1);
        if (allRates[j].isEmpty()) {
          if (i == startRow) {
            allCurrency.add(null);
          } else {
            BigDecimal rate = this.getRate(this.getAllCurrencies()[j - 1], this.getAllDates().get(i - startRow - 1));
            allCurrency.add(rate);}
        } else {
          BigDecimal rate = new BigDecimal(allRates[j]);
          allCurrency.add(rate);
        }
      }
    }
  }

  public String[] getAllCurrencies() {
    return allCurrencies;}

  public ArrayList<LocalDate> getAllDates() {
    return this.allDates;}

  public ArrayList<ArrayList<BigDecimal>> getAllRates() {
    return this.allRates;
  }

  public String getSource() {return this.source;}

  public BigDecimal getRate(String currency, LocalDate date) {
    int dateIndex = -1;
    for (int i = 0; i < this.getAllDates().size(); i++) {
      if (this.getAllDates().get(i).equals(date)) {
        dateIndex = i;
      } else {
        i = i + 0;
      }
    }

    int currencyIndex = -1;
    for (int i = 0; i < this.getAllCurrencies().length; i++) {
      if (this.getAllCurrencies()[i].equals(currency)) {
        currencyIndex = i;
      } else {
        i = i + 0;
      }
    }

    if (currencyIndex < 0 || dateIndex < 0) {
      return BigDecimal.ZERO;
    } else {
      ArrayList<BigDecimal> selectedCurrency = this.getAllRates().get(currencyIndex);
      BigDecimal rate = BigDecimal.ZERO;

    for (int i = 0; i < selectedCurrency.size(); i++) {
      if (i == dateIndex) {
        rate = selectedCurrency.get(i);
      } else {
        i = i + 0;
      }
    }
      return rate;
    }
  }

  public BigDecimal convertCurrency(String fromCurrency, String toCurrency, LocalDate date) {

    BigDecimal numerator =  BigDecimal.ONE;
    BigDecimal denominator =  BigDecimal.ONE;

    if (fromCurrency.equals("CAD")) {
    numerator = BigDecimal.ONE;
  } else {
    numerator = this.getRate(fromCurrency, date);
  }

    if (toCurrency.equals("CAD")) {
      denominator = BigDecimal.ONE;
  } else {
    denominator = this.getRate(toCurrency, date);
  }
    return numerator.divide(denominator, 10, RoundingMode.HALF_UP);
  }
}