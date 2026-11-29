package data_access;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.languagetool.JLanguageTool;
import org.languagetool.language.CanadianEnglish;
import org.languagetool.rules.Rule;
import org.languagetool.rules.RuleMatch;
import org.languagetool.rules.patterns.AbstractPatternRule;
import use_case.journal.JournalSpellingGateway;
import use_case.journal.SpellingSuggestion;

/** Checks reflection spelling locally using the bundled English dictionary. */
public final class LanguageToolJournalSpellingGateway implements JournalSpellingGateway {
  private JLanguageTool languageTool;

  @Override
    public synchronized List<SpellingSuggestion> check(String reflection) throws IOException {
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
    List<SpellingSuggestion> suggestions = new ArrayList<>();
    for (RuleMatch match : languageTool.check(reflection)) {
      suggestions.add(new SpellingSuggestion(
                    match.getFromPos(), match.getToPos(), match.getSuggestedReplacements()));
    }
    return suggestions;
  }
}
