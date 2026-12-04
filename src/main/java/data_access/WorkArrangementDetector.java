package data_access;

import entity.WorkArrangement;
import java.util.EnumSet;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads work arrangements from job listings that lack a dedicated arrangement field. */
final class WorkArrangementDetector {
  private static final String LABEL =
      "\\b(remote(?:ly)?|work from home|hybrid|on[ -]?site|in[ -]person|in[ -]office)\\b";
  // Check alternatives in their own context so interview options cannot override the role.
  private static final Pattern MODE = Pattern.compile(LABEL + "(?: *(?:or|/) *" + LABEL + ")?");
  private static final Pattern UNRELATED =
      Pattern.compile("^ (?:sensing|desktop|access|interviews?|parking|cloud)\\b");
  private static final Pattern INTERVIEW_FORMAT =
      Pattern.compile(
          "\\binterviews?(?: process)?(?: is| are| (?:will|may|can) be)?"
              + "(?: held| conducted)? *[:-]? *(?:fully |100% )?$");
  private static final Pattern NEGATED =
      Pattern.compile(
          "\\b(?:not|no|never|non|cannot|can't|isn't|don't|doesn't)[ -]+"
              + "(?:(?:be )?(?:allowed|permitted|able|authorized) to )?"
              + "(?:(?:offer|support|allow|permit) )?(?:work(?:ing)? )?"
              + "(?:a |an |fully |100% )*$");
  private static final Pattern UNAVAILABLE =
      Pattern.compile(
          "^(?: work(?:ing)?)?(?: (?:schedules?|arrangements?|options?|models?))?"
              + " (?:is|are) not (?:available|offered|supported|allowed|permitted)\\b");
  private static final Pattern BEFORE_MODE =
      Pattern.compile(
          "\\b(?:work (?:mode|model|arrangement|location|schedule)|location|workplace type"
              + "|(?:role|position|internship|job) (?:is|will be)|work|working|fully|100%)"
              + " *[:-]? *(?:a |an )?(?:fully |100% |strictly )?$");
  private static final Pattern AFTER_MODE =
      Pattern.compile(
          "^ (?:role|position|internship|job|schedules?|arrangements?"
              + "|work(?:ing)? (?:schedules?|arrangements?|models?|setups?|environments?))\\b");

  private WorkArrangementDetector() {}

  /** Prefer title and location labels. Leave conflicting or unclear listings unspecified. */
  static WorkArrangement detect(String title, String location, String description) {
    EnumSet<WorkArrangement> modes = EnumSet.noneOf(WorkArrangement.class);
    collect(title, false, modes);
    collect(location, false, modes);
    if (modes.isEmpty()) {
      collect(description, true, modes);
    }
    return modes.size() == 1 ? modes.iterator().next() : WorkArrangement.UNKNOWN;
  }

  private static void collect(String text, boolean description, EnumSet<WorkArrangement> modes) {
    String normalized =
        text.toLowerCase(Locale.ROOT).replace("’", "'")
            .replaceAll("[‐‑–—]", "-").replaceAll("\\s+", " ").strip();
    Matcher match = MODE.matcher(normalized);
    while (match.find()) {
      String before = normalized.substring(0, match.start());
      String after = normalized.substring(match.end());
      if (UNRELATED.matcher(after).find() || INTERVIEW_FORMAT.matcher(before).find()
          || NEGATED.matcher(before).find()
          || UNAVAILABLE.matcher(after).find()) {
        continue;
      }
      // A description can mention unrelated benefits, interviews or other teams.
      if (description
          && !normalized.equals(match.group())
          && !BEFORE_MODE.matcher(before).find()
          && !AFTER_MODE.matcher(after).find()) {
        continue;
      }
      String label = match.group(1);
      if (match.group(2) != null) {
        modes.add(WorkArrangement.UNKNOWN);
      } else if (label.equals("hybrid")) {
        modes.add(WorkArrangement.HYBRID);
      } else if (label.startsWith("remote") || label.equals("work from home")) {
        modes.add(WorkArrangement.REMOTE);
      } else {
        modes.add(WorkArrangement.ONSITE);
      }
    }
  }
}
