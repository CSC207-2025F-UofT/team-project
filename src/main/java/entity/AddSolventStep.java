package entity;

import java.util.List;

/**
 * Adding a set amount of a solvent (water or ether) to a container: e.g. B4's 2-3 drops of
 * cold ether (0.10-0.15 mL), which run through the funnel into the filtration flask. Done once
 * a container of that kind holds an amount in that range (any one: A3 has two cylinders, one
 * for water and one for ether). A3, A5 and A9 reuse it with their own amounts.
 */
public class AddSolventStep extends LabStep {
  // Allows for rounding in poured volumes (3 drops = 0.15000000000000002 mL).
  private static final double TOLERANCE = 1e-9;

  private final ItemType targetType;
  private final Substance solvent;
  private final Range ml;

  /**
   * Creates the part. It sits inside a {@link MultiPartStep}, which has the step's title, text
   * and tray, so the part has none of its own.
   *
   * @param targetType the kind of container the solvent ends up in
   * @param solvent water or ether
   * @param ml how much of it, in mL
   */
  public AddSolventStep(ItemType targetType, Substance solvent, Range ml) {
    super(0, "", "", "", List.of(), false);
    this.targetType = targetType;
    this.solvent = solvent;
    this.ml = ml;
  }

  @Override
  public boolean isComplete(Lab lab) {
    for (LabItem item : lab.getBench().getItems()) {
      if (item.getType() == targetType) {
        double amount = layerVolume(((Vessel) item).getMixture());
        if (amount >= ml.getLo() - TOLERANCE && amount <= ml.getHi() + TOLERANCE) {
          return true;
        }
      }
    }
    return false;
  }

  @Override
  public boolean expects(Action action) {
    // pouring it in from a pipette or cylinder (drawing it up first is the other part's)
    return action.getKind() == ActionKind.SPAWN || action.getKind() == ActionKind.MOVE
        || action.getKind() == ActionKind.MOVE_LIQUID;
  }

  @Override
  public Range amountRange() {
    return ml;
  }

  @Override
  public Substance amountSubstance() {
    return solvent;
  }

  // Helper Function
  // How much of the solvent's layer is in a mixture: water is the aqueous layer, ether the
  // organic one.
  private double layerVolume(Mixture mixture) {
    Phase phase = Phase.AQUEOUS;
    if (solvent == Substances.ETHER) {
      phase = Phase.ORGANIC;
    }
    double total = 0;
    for (Layer layer : mixture.getLayers()) {
      if (layer.getPhase() == phase) {
        total += layer.getVolume();
      }
    }
    return total;
  }
}
