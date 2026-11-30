package use_case.check_compatibility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import entity.AdopterPreferences;
import entity.Pet;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;
import entity.Temperament;

class QuietHomeRuleTest {
    private final QuietHomeRule rule = new QuietHomeRule();

    private Pet pet(Temperament... tags) {
        return new Pet("1", "Shadow", Species.CAT, "Black cat", 6, PetSex.MALE, List.of(tags), "", false,
                true, true, BigDecimal.TEN, "", PetStatus.AVAILABLE);
    }

    private AdopterPreferences prefs(boolean hasQuietHome) {
        return new AdopterPreferences(false, false, false, false, false, null, hasQuietHome);
    }

    @Test
    void aCatThatIsNotShyIsNotApplicable() {
        assertEquals(RuleResult.Status.NOT_APPLICABLE,
                rule.evaluate(pet(Temperament.PLAYFUL), prefs(false)).getStatus());
    }

    @Test
    void aShyCatAndAQuietHomeIsAMatch() {
        final RuleResult result = rule.evaluate(pet(Temperament.SHY), prefs(true));

        assertEquals(RuleResult.Status.MATCH, result.getStatus());
        assertEquals("Quiet home", result.getTrait());
    }

    @Test
    void aShyCatAndANoisyHomeIsAConflictWithAReason() {
        final RuleResult result = rule.evaluate(pet(Temperament.SHY), prefs(false));

        assertEquals(RuleResult.Status.CONFLICT, result.getStatus());
        assertTrue(result.getExplanation().contains("needs a quiet home"));
    }

    @Test
    void preferencesMadeWithoutTheAnswerCountAsQuiet() {
        final AdopterPreferences old = new AdopterPreferences(false, false, false, false, false, null);

        assertEquals(RuleResult.Status.MATCH, rule.evaluate(pet(Temperament.SHY), old).getStatus());
    }
}
