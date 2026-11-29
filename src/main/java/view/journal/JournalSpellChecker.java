package view.journal;

import java.io.IOException;
import java.util.List;
import org.languagetool.JLanguageTool;
import org.languagetool.language.CanadianEnglish;
import org.languagetool.rules.Rule;
import org.languagetool.rules.RuleMatch;
import org.languagetool.rules.patterns.AbstractPatternRule;

/** Checks reflection spelling locally using the bundled English dictionary. */
final class JournalSpellChecker {
    private JLanguageTool languageTool;

    synchronized List<RuleMatch> check(String reflection) throws IOException {
        if (languageTool == null) {
            JLanguageTool checker = new JLanguageTool(new CanadianEnglish() {
                @Override
                protected List<AbstractPatternRule> getPatternRules() {
                    // The dictionary works without loading the XML grammar rules.
                    return List.of();
                }
            });
            for (Rule rule : checker.getAllRules()) {
                if (!rule.isDictionaryBasedSpellingRule()) {
                    checker.disableRule(rule.getId());
                }
            }
            languageTool = checker;
        }
        return languageTool.check(reflection);
    }
}
