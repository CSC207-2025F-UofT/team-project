package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests the settling wait (A8, A9): the timer bar shows while the mixed tube is cloudy.
 */
class TimerStepTest {
  private final TimerStep step = new TimerStep(ItemType.CONICAL_TUBE, 1);
  private final Lab lab = new Lab(List.of(step), new Bench(),
      new UnknownSample('A', ApiType.ASPIRIN));
  private final Vessel conical =
      new Vessel("conical", ItemType.CONICAL_TUBE, new Vec2(0, 0), 15, 6);

  TimerStepTest() {
    lab.getBench().addItem(conical, new Vec2(0, 0));
    conical.getMixture().add(Substances.WATER, 2);
    conical.getMixture().add(Substances.ETHER, 4);
  }

  @Test
  void aJustMixedTubeAsksForAWait() {
    conical.getMixture().mix(Mixture.FULL_MIX);           // A7: cloudy
    assertEquals(1, step.waitMinutes(lab));               // the timer bar shows 1 minute
    assertFalse(step.isComplete(lab));
  }

  @Test
  void onceSettledThereIsNothingToWaitFor() {
    conical.getMixture().mix(Mixture.FULL_MIX);
    conical.getMixture().advance(1);                      // the timer finished
    assertEquals(0, step.waitMinutes(lab));
    assertTrue(step.isComplete(lab));
  }

  @Test
  void noTubeMeansNoWait() {
    Lab empty = new Lab(List.of(step), new Bench(), new UnknownSample('A', ApiType.ASPIRIN));
    assertEquals(0, step.waitMinutes(empty));
    assertFalse(step.isComplete(empty));
  }

  @Test
  void waitingIsNotAnAction() {
    assertFalse(step.expects(new Action(ActionKind.MOVE_LIQUID, "conical", "pipette", 2, null,
        "")));
  }

  // ----- B5: the funnel dries under vacuum -----

  /** B5's bench: the funnel with the solid on the clamped flask, and the vacuum tap (off). */
  private static Lab drying(BuchnerFunnel funnel, VacuumTap tap) {
    TimerStep dry = new TimerStep(ItemType.BUCHNER_FUNNEL, 10);
    Lab lab = new Lab(List.of(dry), new Bench(), new UnknownSample('A', ApiType.ASPIRIN));
    ClampStand stand = new ClampStand("clamp_stand-1", new Vec2(0, 0));
    FiltrationFlask flask = new FiltrationFlask("flask-1", new Vec2(0, 0), 250, 150);
    lab.getBench().addItem(stand, new Vec2(0, 0));
    lab.getBench().addItem(flask, new Vec2(0, 0));
    lab.getBench().addItem(funnel, new Vec2(0, 0));
    lab.getBench().addItem(tap, new Vec2(0, 0));
    stand.clamp(flask);
    flask.placeFunnel(funnel.getId());
    funnel.addPaper();
    funnel.getMixture().add(Substances.ASPIRIN, 0.150);       // B3's solid
    return lab;
  }

  @Test
  void withTheVacuumOffThereIsNothingToWaitFor() {
    BuchnerFunnel funnel = new BuchnerFunnel("funnel-1", new Vec2(0, 0), 10, 60);
    Lab lab = drying(funnel, new VacuumTap("vacuum_tap-1", new Vec2(0, 0)));
    assertEquals(0, lab.currentStep().waitMinutes(lab));
    assertFalse(lab.currentStep().isComplete(lab));
  }

  @Test
  void withTheVacuumOnTheWaitIsTenMinutes() {
    BuchnerFunnel funnel = new BuchnerFunnel("funnel-1", new Vec2(0, 0), 10, 60);
    VacuumTap tap = new VacuumTap("vacuum_tap-1", new Vec2(0, 0));
    Lab lab = drying(funnel, tap);
    tap.setOn(true);
    assertEquals(10, lab.currentStep().waitMinutes(lab));
  }

  @Test
  void tenMinutesUnderVacuumDriesTheSolid() {
    BuchnerFunnel funnel = new BuchnerFunnel("funnel-1", new Vec2(0, 0), 10, 60);
    VacuumTap tap = new VacuumTap("vacuum_tap-1", new Vec2(0, 0));
    Lab lab = drying(funnel, tap);
    tap.setOn(true);
    lab.advanceTime(10);                                   // the Wait use case
    assertTrue(funnel.isDry());
    assertTrue(lab.currentStep().isComplete(lab));
    assertEquals(0, lab.currentStep().waitMinutes(lab));
  }

  @Test
  void waitingWithTheVacuumOffDoesNotDryIt() {
    BuchnerFunnel funnel = new BuchnerFunnel("funnel-1", new Vec2(0, 0), 10, 60);
    Lab lab = drying(funnel, new VacuumTap("vacuum_tap-1", new Vec2(0, 0)));
    lab.advanceTime(10);
    assertFalse(funnel.isDry());
  }
}
