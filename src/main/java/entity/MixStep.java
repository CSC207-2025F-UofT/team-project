package entity;

import java.util.List;

/**
 * Mixing a tube with a pipette a number of times: 15 pumps in A5 so most of the solid
 * dissolves, 30 in A7 (after the NaOH) and in A9 (the second wash). Done once the tube has been
 * pumped that many times since something was last added to it, so mixing before adding the
 * NaOH or the water does not count.
 */
public class MixStep extends LabStep {
  private final ItemType targetType;
  private final int pumps;

  /**
   * Creates the part. It sits inside a {@link MultiPartStep}, which has the step's title, text
   * and tray, so the part has none of its own.
   *
   * @param targetType the kind of tube that is mixed, e.g. the conical tube
   * @param pumps how many pipette pumps, e.g. 30
   */
  public MixStep(ItemType targetType, int pumps) {
    super(0, "", "", "", List.of(), false);
    this.targetType = targetType;
    this.pumps = pumps;
  }

  public int getPumps() {
    return pumps;
  }

  @Override
  public boolean isComplete(Lab lab) {
    for (LabItem item : lab.getBench().getItems()) {
      if (item.getType() == targetType && ((Vessel) item).getMixture().getMixCount() >= pumps) {
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean expects(Action action) {
    // taking a new pipette out, moving things, and pumping the pipette in the tube
    return action.getKind() == ActionKind.SPAWN || action.getKind() == ActionKind.MOVE
        || action.getKind() == ActionKind.MIX;
  }
}