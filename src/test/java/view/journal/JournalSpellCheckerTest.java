package view.journal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.languagetool.rules.RuleMatch;

class JournalSpellCheckerTest {
    @Test
    void suggestsCorrectionsAtTheRightOffsetsAcrossLines() throws IOException {
        String reflection = "I saw a colourful mural.\nI made a speling mistake.";
        List<RuleMatch> matches = new JournalSpellChecker().check(reflection);

        assertEquals(1, matches.size());
        RuleMatch match = matches.get(0);
        assertEquals("speling", reflection.substring(match.getFromPos(), match.getToPos()));
        assertTrue(match.getSuggestedReplacements().contains("spelling"));
    }
}
