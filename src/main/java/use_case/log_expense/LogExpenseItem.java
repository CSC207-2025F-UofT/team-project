package use_case.log_expense;

/**
 * A saved expense as the Log Expense use case reports it to the presenter. It carries plain values
 * so the interface adapter layer does not depend on {@link entity.Expense}.
 */
public final class LogExpenseItem {

  private final String description;
  private final String payerUsername;
  private final double amount;
  private final String currency;
  private final double amountInHomeCurrency;
  private final String category;

  /**
   * Creates an expense item.
   *
   * @param description what the money was spent on
   * @param payerUsername the username of the member who paid
   * @param amount the amount paid, in {@code currency}
   * @param currency the ISO 4217 code the expense was paid in
   * @param amountInHomeCurrency the amount converted to the trip's home currency
   * @param category the display name of the expense's category
   */
  public LogExpenseItem(
      String description,
      String payerUsername,
      double amount,
      String currency,
      double amountInHomeCurrency,
      String category) {
    this.description = description;
    this.payerUsername = payerUsername;
    this.amount = amount;
    this.currency = currency;
    this.amountInHomeCurrency = amountInHomeCurrency;
    this.category = category;
  }

  /**
   * Returns what the money was spent on.
   *
   * @return the description
   */
  public String getDescription() {
    return description;
  }

  /**
   * Returns the username of the member who paid.
   *
   * @return the payer's username
   */
  public String getPayerUsername() {
    return payerUsername;
  }

  /**
   * Returns the amount paid, in {@link #getCurrency()}.
   *
   * @return the original amount
   */
  public double getAmount() {
    return amount;
  }

  /**
   * Returns the currency the expense was paid in.
   *
   * @return the ISO 4217 currency code
   */
  public String getCurrency() {
    return currency;
  }

  /**
   * Returns the amount converted to the trip's home currency.
   *
   * @return the home-currency amount
   */
  public double getAmountInHomeCurrency() {
    return amountInHomeCurrency;
  }

  /**
   * Returns the display name of the expense's category.
   *
   * @return the category name, such as "Food"
   */
  public String getCategory() {
    return category;
  }
}
