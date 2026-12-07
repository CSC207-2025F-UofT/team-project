package data_visualizer_app.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CategoryLabelTest {
  @Test
  void wholeNumbersHaveNoDecimalPart() {
    assertEquals("2", CategoryLabel.of(2.0));
    assertEquals("-1", CategoryLabel.of(-1.0));
  }

  @Test
  void otherNumbersKeepTheirDecimals() {
    assertEquals("2.5", CategoryLabel.of(2.5));
  }
}
