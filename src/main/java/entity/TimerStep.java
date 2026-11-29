package entity;

import java.util.List;

/**
 * A wait in a step. A8, A9: the conical tube was just mixed, so the student waits 1 minute for
 * its layers to separate. B5: the solid on the Büchner funnel dries under vacuum for 10 minutes.
 * While there's something to wait for, the step asks for a wait, so the wait button shows.
 * Waiting itself is not an action, so this part expects none.
 */
public class TimerStep extends LabStep {
  private final ItemType targetType;
  private final double minutes;

  /**
   * Creates the part. It sits inside a {@link MultiPartStep}, which has the step's title, text
   * and tray, so the part has none of its own.
   *
   * @param targetType what the wait is for: a tube that settles, or the funnel that dries
   * @param minutes how long the wait is, in lab minutes
   */
  public TimerStep(ItemType targetType, double minutes) {
    super(0, "", "", "", List.of(), false);
    this.targetType = targetType;
    this.minutes = minutes;
  }

  public double getMinutes() {
    return minutes;
  }

  @Override
  public boolean isComplete(Lab lab) {
    Vessel target = target(lab);
    if (target == null) {
      return false;
    }
    if (target.getType() == ItemType.BUCHNER_FUNNEL) {
      return ((BuchnerFunnel) target).isDry();        // B5: dried under vacuum
    }
    return target.getMixture().isSettled();           // A8, A9: the layers separated
  }

  @Override
  public boolean expects(Action action) {
    return false;                     // waiting isn't recorded as an action
  }

  @Override
  public double waitMinutes(Lab lab) {
    if (isComplete(lab) || target(lab) == null) {
      return 0;
    }
    // B5: drying only happens with the vacuum on, so there's nothing to wait for until then
    if (targetType == ItemType.BUCHNER_FUNNEL && !vacuumOn(lab)) {
      return 0;
    }
    return minutes;
  }

  // Helper Functions
  // The first item of that kind on the bench, or null.
  private Vessel target(Lab lab) {
    for (LabItem item : lab.getBench().getItems()) {
      if (item.getType() == targetType) {
        return (Vessel) item;
      }
    }
    return null;
  }

  // Whether the vacuum tap is on (B5).
  private static boolean vacuumOn(Lab lab) {
    for (LabItem item : lab.getBench().getItems()) {
      if (item.getType() == ItemType.VACUUM_TAP && ((VacuumTap) item).isOn()) {
        return true;
      }
    }
    return false;
  }
}
