package interface_adapter.grocery_list;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Formats an ingredient's measures as one string for the grocery list screen.
 * Shared by the grocery list presenters so a generated list and a loaded list
 * look the same.
 */
final class GroceryMeasureFormatter {

  private GroceryMeasureFormatter() {
  }

  /**
   * Joins measures with ", ", showing a measure that appears more than once
   * a single time with its count, such as "8 oz × 3" for a recipe planned
   * three times. Measures are free text from TheMealDB, so only identical
   * measures (ignoring surrounding spaces) are grouped, never added up.
   *
   * @param measures the measures, in the order they were added
   * @return the measures in order of first appearance, such as "8 oz × 3, 2 slices"
   */
  static String format(List<String> measures) {
    Map<String, Integer> counts = new LinkedHashMap<>();
    for (String measure : measures) {
      counts.merge(measure.trim(), 1, Integer::sum);
    }
    List<String> parts = new ArrayList<>();
    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
      int count = entry.getValue();
      parts.add(count == 1 ? entry.getKey() : entry.getKey() + " × " + count);
    }
    return String.join(", ", parts);
  }
}
