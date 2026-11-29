package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests pouring a solvent until a container holds the right amount (B4: 2-3 drops of ether
 * that run through into the filtration flask).
 */
class AddSolventStepTest {
  private final AddSolventStep step = new AddSolventStep(ItemType.FILTRATION_FLASK,
      Substances.ETHER, new Range(0.10, 0.15));
  private final Lab lab = new Lab(List.of(step), new Bench(),
      new UnknownSample('A', ApiType.ASPIRIN));
  private final FiltrationFlask flask = new FiltrationFlask("flask-1", new Vec2(0, 0), 250, 150);

  AddSolventStepTest() {
    lab.getBench().addItem(flask, new Vec2(0, 0));
    flask.getMixture().add(Substances.WATER, 5);           // B3's filtrate: water doesn't count
  }

  /** Drops of ether, one at a time. */
  private void drops(int count) {
    for (int i = 0; i < count; i++) {
      flask.getMixture().add(Substances.ETHER, StockBottle.DROP_ML);
    }
  }

  @Test
  void noEtherIsIncomplete() {
    assertFalse(step.isComplete(lab));
  }

  @Test
  void oneDropIsIncomplete() {
    drops(1);
    assertFalse(step.isComplete(lab));
  }

  @Test
  void twoDropsAreComplete() {
    drops(2);
    assertTrue(step.isComplete(lab));
  }

  @Test
  void threeDropsAreComplete() {
    drops(3);
    assertTrue(step.isComplete(lab));
  }

  @Test
  void fourDropsAreTooMany() {
    drops(4);
    assertFalse(step.isComplete(lab));
  }

  @Test
  void waterIsMeasuredAsTheAqueousLayer() {
    AddSolventStep water = new AddSolventStep(ItemType.FILTRATION_FLASK, Substances.WATER,
        new Range(4, 6));
    assertTrue(water.isComplete(lab));                     // the 5 mL of filtrate
  }

  @Test
  void theRangeIsTheEther() {
    assertEquals(0.15, step.amountRange().getHi(), 1e-9);
    assertEquals(Substances.ETHER, step.amountSubstance());
  }

  @Test
  void droppingItInBelongsToTheStepButDrawingItUpDoesNot() {
    assertTrue(step.expects(new Action(ActionKind.MOVE_LIQUID, "pipette-1", "funnel-1", 0.15,
        null, "")));
    assertFalse(step.expects(new Action(ActionKind.ADD, "ether_bottle-1", "pipette-1", 1,
        null, "")));
  }

  @Test
  void anyContainerOfThatKindCounts() {
    AddSolventStep water = new AddSolventStep(ItemType.GRADUATED_CYLINDER, Substances.WATER,
        new Range(5, 7));
    Lab cylinders = new Lab(List.of(water), new Bench(), new UnknownSample('A', ApiType.ASPIRIN));
    Vessel etherCylinder =
        new Vessel("cylinder-1", ItemType.GRADUATED_CYLINDER, new Vec2(0, 0), 10, 25);
    Vessel waterCylinder =
        new Vessel("cylinder-2", ItemType.GRADUATED_CYLINDER, new Vec2(0, 0), 10, 25);
    cylinders.getBench().addItem(etherCylinder, new Vec2(0, 0));
    cylinders.getBench().addItem(waterCylinder, new Vec2(0, 0));
    etherCylinder.getMixture().add(Substances.ETHER, 6);   // A3: the first cylinder is ether
    waterCylinder.getMixture().add(Substances.WATER, 6);
    assertTrue(water.isComplete(cylinders));              // the second one has the water
  }
}
