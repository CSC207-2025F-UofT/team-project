package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class CommissionPolicyTest {

  private static final Money PRICE = Money.of("190.00");

  // ---- ZeroCommission ----

  @Test
  void zeroCommission_anyTrade_chargesNothing() {
    CommissionPolicy policy = new ZeroCommission();

    assertEquals(Money.ZERO, policy.commissionFor(1, PRICE));
    assertEquals(Money.ZERO, policy.commissionFor(1_000_000, Money.of("5000.00")));
  }

  // ---- FlatFeeCommission ----

  @Test
  void flatFee_default_isFourNinetyFive() {
    assertEquals(Money.of("4.95"), new FlatFeeCommission().commissionFor(10, PRICE));
  }

  @Test
  void flatFee_anySize_chargesTheSameFee() {
    CommissionPolicy policy = new FlatFeeCommission();

    assertEquals(Money.of("4.95"), policy.commissionFor(1, Money.of("0.01")));
    assertEquals(Money.of("4.95"), policy.commissionFor(1_000_000, Money.of("5000.00")));
  }

  @Test
  void flatFee_customFee_chargesIt() {
    assertEquals(Money.of("1.00"),
        new FlatFeeCommission(Money.of("1.00")).commissionFor(10, PRICE));
  }

  @Test
  void flatFee_negativeOrNullFee_throws() {
    assertThrows(IllegalArgumentException.class,
        () -> new FlatFeeCommission(Money.of("-0.01")));
    assertThrows(IllegalArgumentException.class, () -> new FlatFeeCommission(null));
  }

  // ---- Both policies refuse the same bad trades ----

  @Test
  void anyPolicy_quantityNotAboveZero_throws() {
    for (CommissionPolicy policy : policies()) {
      assertThrows(IllegalArgumentException.class, () -> policy.commissionFor(0, PRICE));
      assertThrows(IllegalArgumentException.class, () -> policy.commissionFor(-1, PRICE));
    }
  }

  @Test
  void anyPolicy_nullOrNegativePrice_throws() {
    for (CommissionPolicy policy : policies()) {
      assertThrows(IllegalArgumentException.class, () -> policy.commissionFor(1, null));
      assertThrows(IllegalArgumentException.class,
          () -> policy.commissionFor(1, Money.of("-1.00")));
    }
  }

  @Test
  void anyPolicy_fee_isNeverNegative() {
    for (CommissionPolicy policy : policies()) {
      assertEquals(false, policy.commissionFor(1, Money.ZERO).isNegative());
    }
  }

  private static List<CommissionPolicy> policies() {
    return List.of(new ZeroCommission(), new FlatFeeCommission());
  }
}
