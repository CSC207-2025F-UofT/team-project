package use_case.check_compatibility;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import entity.AdopterPreferences;
import entity.Pet;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;

class KittenRuleTest {
    private final KittenRule rule = new KittenRule();

    private Pet pet(int age) {
        return new Pet("1", "Kit", Species.CAT, "Tabby", age, PetSex.FEMALE, List.of(), "", false,
                true, true, BigDecimal.TEN, "", PetStatus.AVAILABLE);
    }

    private AdopterPreferences prefs(boolean canHandleKitten) {
        return new AdopterPreferences(false, false, false, canHandleKitten, false, null);
    }

    @Test
    void anAdultCatIsNotApplicable() {
        assertEquals(RuleResult.Status.NOT_APPLICABLE, rule.evaluate(pet(1), prefs(false)).getStatus());
    }

    @Test
    void aKittenAndAdopterCanHandleItIsAMatch() {
        final RuleResult result = rule.evaluate(pet(0), prefs(true));

        assertEquals(RuleResult.Status.MATCH, result.getStatus());
        assertEquals("Kitten care", result.getTrait());
    }

    @Test
    void aKittenAndAdopterCannotHandleItIsAConflict() {
        assertEquals(RuleResult.Status.CONFLICT, rule.evaluate(pet(0), prefs(false)).getStatus());
    }

    private static entity.Pet rescueCat() {
        return new entity.Pet("rescuegroups:9", "Fern", entity.Species.CAT, "Tabby", 0, entity.PetSex.FEMALE,
                java.util.List.of(), "", false, false, false, null, "", entity.PetStatus.AVAILABLE,
                entity.PetProfileDetails.UNLISTED,
                new entity.ExternalPetListing("Sample Rescue", "", "", "Adult", false, null, null, null));
    }

    @org.junit.jupiter.api.Test
    void anUnlistedRescueAgeIsNotCalledAKitten() {
        final RuleResult result = new KittenRule().evaluate(rescueCat(),
                new entity.AdopterPreferences(false, false, false, false, false, entity.Species.CAT, true));

        org.junit.jupiter.api.Assertions.assertEquals(RuleResult.Status.NOT_APPLICABLE, result.getStatus());
        org.junit.jupiter.api.Assertions.assertTrue(result.getExplanation().contains("not listed"));
    }
}
