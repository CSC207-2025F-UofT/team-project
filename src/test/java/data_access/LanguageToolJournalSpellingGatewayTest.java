package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.journal.SpellingSuggestion;

class LanguageToolJournalSpellingGatewayTest {
    @Test
    void suggestsCorrectionsAtTheRightOffsetsAcrossLines() throws IOException {
        String reflection = "I saw a colourful mural.\nI made a speling mistake.";
        List<SpellingSuggestion> matches = new LanguageToolJournalSpellingGateway().check(reflection);

        assertEquals(1, matches.size());
        SpellingSuggestion match = matches.get(0);
        assertEquals("speling", reflection.substring(match.getStart(), match.getEnd()));
        assertTrue(match.getReplacements().contains("spelling"));
    }
}
