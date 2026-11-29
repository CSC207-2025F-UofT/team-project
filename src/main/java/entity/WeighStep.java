package entity;

import java.util.List;

/**
 * Weighing something on the scale and writing the result into the lab's record: the unknown
 * scooped into the tube on the tared scale in A4, and the empty watch glass in B5 (so B6 can
 * work out the % recovery). Done once the scale reads a mass in the range; that reading is
 * what gets recorded. B6 can reuse it with FINAL.
 */
public class WeighStep extends LabStep {
  private final RecordField field;
  private final Range grams;

  /**
   * Creates the part. It sits inside a {@link MultiPartStep}, which has the step's title, text
   * and tray, so the part has none of its own.
   *
   * @param field which result the reading is, e.g. WATCH_GLASS
   * @param grams the readings that count, e.g. 19.5-20.5 g for the empty watch glass
   */
  public WeighStep(RecordField field, Range grams) {
    super(0, "", "", "", List.of(), false);
    this.field = field;
    this.grams = grams;
  }

  @Override
  public boolean isComplete(Lab lab) {
    for (LabItem item : lab.getBench().getItems()) {
      if (item.getType() == ItemType.SCALE && ((Scale) item).getPlacedId() != null) {
        double reading = ((Scale) item).reading(lab.getBench());
        if (grams.contains(reading)) {
          record(lab.getRecord(), reading);     // the step writes its result when it's done
          return true;
        }
      }
    }
    return false;
  }

  @Override
  public boolean expects(Action action) {
    // taking things out, moving them onto the scale, using an item (Tare, the vacuum tap) and
    // scooping the unknown into the tube (A4)
    return action.getKind() == ActionKind.SPAWN || action.getKind() == ActionKind.MOVE
        || action.getKind() == ActionKind.USE || action.getKind() == ActionKind.MOVE_LIQUID;
  }

  // Helper Function
  // Writes the reading into the field this step is for.
  private void record(LabRecord record, double reading) {
    switch (field) {
      case START:
        record.setStartMassG(reading);
        break;
      case WATCH_GLASS:
        record.setWatchGlassMassG(reading);
        break;
      default:
        record.setFinalMassG(reading);
        break;
    }
  }
}
