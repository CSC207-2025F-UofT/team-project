package entity;

/** Charges nothing: every trade is free. */
public final class ZeroCommission implements CommissionPolicy {

  @Override
  public Money commissionFor(long quantity, Money price) {
    CommissionPolicy.checkTrade(quantity, price);
    return Money.ZERO;
  }
}
