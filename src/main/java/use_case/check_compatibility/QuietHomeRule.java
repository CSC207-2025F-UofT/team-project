package use_case.check_compatibility;

import entity.AdopterPreferences;
import entity.Pet;
import entity.Temperament;

/**
 * Checks a shy cat against whether the adopter's home is quiet. A cat that is not listed as shy does not need a
 * quiet home.
 */
public class QuietHomeRule implements CompatibilityRule {
    private static final String TRAIT = "Quiet home";

    @Override
    public RuleResult evaluate(Pet pet, AdopterPreferences preferences) {
        if (!pet.getTemperamentTags().contains(Temperament.SHY)) {
            return new RuleResult(TRAIT, RuleResult.Status.NOT_APPLICABLE,
                    pet.getName() + " is not listed as shy, so a quiet home is not needed.");
        }
        if (preferences.hasQuietHome()) {
            return new RuleResult(TRAIT, RuleResult.Status.MATCH,
                    pet.getName() + " is shy, and your home is quiet.");
        }
        return new RuleResult(TRAIT, RuleResult.Status.CONFLICT,
                pet.getName() + " is shy and needs a quiet home: you said your home is not quiet.");
    }
}
