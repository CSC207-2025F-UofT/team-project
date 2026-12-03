package frameworks_and_drivers.currency;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CSVTest {

  public static void main(String[] args) throws IOException {

    List<String> lines = Files.readAllLines(
        Path.of("data/ExchangeRates.csv"));

    String headers =  lines.get(32);
    String[] allHeaders = headers.split(",");

    String[] allCurrencies = Arrays.copyOfRange(allHeaders, 1, allHeaders.length);

    for (int i = 0; i < allCurrencies.length; i++) {
      allCurrencies[i] = allCurrencies[i].substring(2, 5);
    }

    ArrayList<String> allDates = new ArrayList<>();
    int startRow = 33;

    for (int i = startRow; i < lines.size(); i++) {
        String[] allValues = lines.get(i).split(",", -1);
        allDates.add(allValues[0]);
    }

    ArrayList<String> totalCurrencies = new ArrayList<>();
    for (String currency: allCurrencies) {
      int j = 1;
      ArrayList<String> allCurrency = new ArrayList<>();
      for (int i = startRow; i < lines.size(); i++) {
        String[] allRates = lines.get(i).split(",", -1);

        allCurrency.add(allRates[allCurrencies.indexOf(currency)]);
    }}

    System.out.println(allDates);

  }}