package use_case.history;

import entity.WasteStats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WasteStatsTest {

  @Test
  void testWasteRate() {
    WasteStats stats = new WasteStats("Apple", 4, 1, 3);

    assertEquals(0.75, stats.wasteRate(), 0.0001);
  }

  @Test
  void testZeroPurchases() {
    WasteStats stats = new WasteStats("Apple", 0, 0, 0);

    assertEquals(0.0, stats.wasteRate(), 0.0001);
  }

  @Test
  void testFrequentlyWasted() {
    WasteStats stats = new WasteStats("Apple", 3, 1, 2);

    assertTrue(stats.isFrequentlyWasted());
  }

  @Test
  void testNotEnoughPurchases() {
    WasteStats stats = new WasteStats("Apple", 2, 0, 2);

    assertFalse(stats.isFrequentlyWasted());
  }

  @Test
  void testWasteRateExactlyHalf() {
    WasteStats stats = new WasteStats("Apple", 4, 2, 2);

    assertFalse(stats.isFrequentlyWasted());
  }

  @Test
  void testNoWaste() {
    WasteStats stats = new WasteStats("Apple", 5, 5, 0);

    assertFalse(stats.isFrequentlyWasted());
  }
}
