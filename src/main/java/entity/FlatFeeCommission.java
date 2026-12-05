package entity;

/** Charges the same fee for every trade, whatever its size: $4.95 by default. */
public final class FlatFeeCommission implements CommissionPolicy {

  /** The usual flat fee: $4.95. */
  public static final Money DEFAULT_FEE = Money.of("4.95");

  private final Money fee;

  /** Creates the policy with the usual $4.95 fee. */
  public FlatFeeCommission() {
    this(DEFAULT_FEE);
  }

  /**
   * Creates the policy with a given fee.
   *
   * @param fee the fee for every trade; zero or more
   * @throws IllegalArgumentException if {@code fee} is null or negative
   */
  public FlatFeeCommission(Money fee) {
    if (fee == null || fee.isNegative()) {
      throw new IllegalArgumentException("Fee must be zero or more: " + fee);
    }
    this.fee = fee;
  }

  @Override
  public Money commissionFor(long quantity, Money price) {
    CommissionPolicy.checkTrade(quantity, price);
    return fee;
  }
}
