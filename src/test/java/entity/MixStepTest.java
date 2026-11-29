package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests mixing a tube with a pipette (A7: 30 pumps in the conical tube).
 */
class MixStepTest {
  private final MixStep step = new MixStep(ItemType.CONICAL_TUBE, 30);
  private final Lab lab = new Lab(List.of(step), new Bench(),
      new UnknownSample('A', ApiType.ASPIRIN));
  private final Vessel conical =
      new Vessel("conical_tube-1", ItemType.CONICAL_TUBE, new Vec2(0, 0), 15, 6);

  MixStepTest() {
    lab.getBench().addItem(conical, new Vec2(0, 0));
    conical.getMixture().add(Substances.WATER, 2);
  }

  @Test
  void notMixedIsIncomplete() {
    assertFalse(step.isComplete(lab));
  }

  @Test
  void twentyNineMixesIsIncomplete() {
    conical.getMixture().mix(29);
    assertFalse(step.isComplete(lab));
  }

  @Test
  void mixesAddUp() {
    conical.getMixture().mix(15);
    conical.getMixture().mix(15);
    assertTrue(step.isComplete(lab));
  }

  @Test
  void addingSomethingNeedsANewMix() {
    conical.getMixture().mix(30);
    conical.getMixture().add(Substances.NAOH, StockBottle.DROP_ML);
    assertFalse(step.isComplete(lab));
  }

  @Test
  void anotherKindOfTubeDoesNotCount() {
    Vessel testTube = new Vessel("test_tube-1", ItemType.TEST_TUBE, new Vec2(0, 0), 15, 8);
    lab.getBench().addItem(testTube, new Vec2(0, 0));
    testTube.getMixture().add(Substances.WATER, 2);
    testTube.getMixture().mix(30);
    assertFalse(step.isComplete(lab));
  }

  @Test
  void mixingBelongsToTheStep() {
    assertTrue(step.expects(new Action(ActionKind.MIX, "pipette-1", "conical_tube-1", 30, null,
        "")));
    assertFalse(step.expects(new Action(ActionKind.ADD, "naoh_bottle-1", "conical_tube-1",
        0.5, null, "")));
    assertEquals(30, step.getPumps());
  }
}