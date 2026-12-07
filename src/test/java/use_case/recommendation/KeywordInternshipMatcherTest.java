package use_case.recommendation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.JobPosting;
import entity.QualificationProfile;
import entity.User;
import entity.WorkArrangement;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import use_case.profile.ProfileData;

class KeywordInternshipMatcherTest {
  private final InternshipMatcher matcher = new KeywordInternshipMatcher();

  @ParameterizedTest
  @CsvSource({"React, React.js", "Vue, Vue.js", "Vue, VueJS"})
  void countsFrameworkAliasesOnceInEitherDirection(String name, String alias) {
    JobPosting posting =
        job("a", "1", "Intern", "", alias + " is required.", WorkArrangement.UNKNOWN);
    InternshipMatch match =
        matcher.rank(profile(alias, "", "", "ANY"), List.of(posting)).get(0);
    assertEquals(List.of(alias), match.getMatchedSkills());
    assertEquals(List.of(), match.getMissingSkills());
    assertEquals(1, match.getDetectedCatalogCount());
    assertEquals(100, match.getCoveragePercent());

    JobPosting other =
        job("a", "2", "Intern", "", name + " experience", WorkArrangement.UNKNOWN);
    assertEquals(1, matcher.rank(profile(alias, "", "", "ANY"), List.of(other)).size());
    QualificationProfile both = profile(name + ", " + alias, "", "", "ANY");
    assertEquals(List.of(name), matcher.rank(both, List.of(posting)).get(0).getMatchedSkills());
  }

  @Test
  void onlyCountsStandaloneJsAsJavaScript() {
    JobPosting node = job("a", "1", "Intern", "", "Node.js", WorkArrangement.UNKNOWN);
    JobPosting both = job("a", "2", "Intern", "", "React.js and JS", WorkArrangement.UNKNOWN);
    QualificationProfile profile = profile("JavaScript", "", "", "ANY");
    assertEquals(List.of(both), postings(matcher.rank(profile, List.of(node, both))));
  }

  @Test
  void mathematicalReasoningMatchesMathOnceInEitherDirection() {
    JobPosting posting =
        job("a", "1", "Intern", "", "Mathematical reasoning", WorkArrangement.UNKNOWN);
    InternshipMatch match =
        matcher.rank(profile("Math, Mathematics", "", "", "ANY"), List.of(posting)).get(0);
    assertEquals(List.of("Math"), match.getMatchedSkills());
    assertEquals(1, match.getCatalogMatches());
    assertTrue(match.getMissingSkills().isEmpty());
    JobPosting other = job("a", "2", "Intern", "", "Math", WorkArrangement.UNKNOWN);
    assertEquals(1, matcher.rank(profile("Mathematical", "", "", "ANY"), List.of(other)).size());
    JobPosting unrelated = job("a", "3", "Intern", "", "Aftermath", WorkArrangement.UNKNOWN);
    assertTrue(matcher.rank(profile("Math", "", "", "ANY"), List.of(unrelated)).isEmpty());
  }

  @Test
  void detectsBothLanguagesRegardlessOfWhichOneIsInTheProfile() {
    JobPosting posting = job("a", "1", "Intern", "",
        "Fluent Vietnamese and above Intermediate level English.", WorkArrangement.UNKNOWN);
    InternshipMatch english =
        matcher.rank(profile("English", "", "", "ANY"), List.of(posting)).get(0);
    InternshipMatch vietnamese =
        matcher.rank(profile("Vietnamese", "", "", "ANY"), List.of(posting)).get(0);
    assertEquals(List.of("Vietnamese"), english.getMissingSkills());
    assertEquals(List.of("English"), vietnamese.getMissingSkills());
    assertEquals(1, english.getCatalogMatches());
    assertEquals(1, vietnamese.getCatalogMatches());
  }

  @Test
  void countsAliasesOnceAndExplainsWhyTheMathProfileMatched() {
    JobPosting posting =
        job("a", "1", "Finance Intern", "", "Study Mathematics or Stats. Use financial modeling.",
            WorkArrangement.UNKNOWN);
    InternshipMatch match =
        matcher.rank(profile("math, Mathematics", "", "", "ANY"), List.of(posting)).get(0);
    assertEquals(List.of("math"), match.getMatchedSkills());
    assertEquals(List.of("Statistics", "Financial Modelling"), match.getMissingSkills());
    assertEquals(33, match.getCoveragePercent());
    assertTrue(match.getExcerpt().contains("Study Mathematics or Stats"));
  }

  @Test
  void showsTitleEvidenceAndIgnoresUnrelatedMentionsOfC() {
    JobPosting posting =
        job("a", "1", "Maths Intern", "", "Series C company. Class C licence.",
            WorkArrangement.UNKNOWN);
    InternshipMatch match =
        matcher.rank(profile("Mathematics", "", "", "ANY"), List.of(posting)).get(0);
    assertEquals("Maths Intern", match.getExcerpt());
    assertTrue(match.getMissingSkills().isEmpty());
    assertTrue(matcher.rank(profile("C", "", "", "ANY"), List.of(posting)).isEmpty());
  }

  @Test
  void excerptsKeepWholeWordsAndOnlyMarkOmittedText() {
    // Both character limits fall inside words, including a hyphenated term.
    String context =
        "Successfully " + "study ".repeat(10) + "Math " + "practice ".repeat(9)
            + "problem-solving,";
    String longer = "Earlier requirements " + context + " teamwork and communication.";
    assertEquals("…" + context + "…", mathExcerpt(longer));
    assertEquals(context, mathExcerpt(context));
  }

  @Test
  void excerptStopsAtSpacesExactlyOnTheWindowEdges() {
    String context = "a".repeat(63) + " Math " + "b".repeat(83);
    assertEquals("…" + context + "…", mathExcerpt("before " + context + " after"));
  }

  @Test
  void excerptRecognizesNonbreakingSpacesBetweenWords() {
    String context = "a".repeat(64) + " Math " + "b".repeat(84);
    assertEquals("…" + context + "…", mathExcerpt("before\u00a0" + context + "\u00a0after"));
  }

  @Test
  void tiedMatchesUseCompanyThenStableIdRegardlessOfArrivalOrder() {
    JobPosting first = job("a", "1", "Intern", "", "Java", WorkArrangement.UNKNOWN);
    JobPosting second = job("a", "2", "Intern", "", "Java", WorkArrangement.UNKNOWN);
    JobPosting other = new JobPosting.Builder("greenhouse", "other", "3")
        .title("Intern").company("Zzz Labs").descriptionText("Java")
        .applicationUrl("https://example.org/3").build();
    QualificationProfile student = profile("Java", "", "", "ANY");
    assertEquals(List.of(first, second, other),
        postings(matcher.rank(student, List.of(other, second, first))));
  }

  private String mathExcerpt(String description) {
    JobPosting posting = job("a", "1", "Intern", "", description, WorkArrangement.UNKNOWN);
    return matcher.rank(profile("Math", "", "", "ANY"), List.of(posting)).get(0).getExcerpt();
  }

  @Test
  void ranksByCoverageAndCountWhileKeepingRawCoverage() {
    QualificationProfile profile = profile("Java, Python, SQL, Git, AWS", "", "", "ANY");
    JobPosting single = job("a", "1", "A Intern", "", "Java", WorkArrangement.UNKNOWN);
    JobPosting broad =
        job("a", "2", "Z Intern", "", "Java Python SQL Git AWS Docker", WorkArrangement.UNKNOWN);
    JobPosting partial =
        job("a", "3", "B Intern", "", "Java Python SQL Docker", WorkArrangement.UNKNOWN);
    JobPosting weaker =
        job("a", "4", "Data Intern", "", "Java Python SQL Docker C++ CSS", WorkArrangement.UNKNOWN);
    List<InternshipMatch> matches = matcher.rank(profile, List.of(single, weaker, partial, broad));

    assertEquals(List.of(broad, partial, weaker, single), postings(matches));
    assertEquals(83, matches.get(0).getCoveragePercent());
    assertEquals(75, matches.get(1).getCoveragePercent());
    assertEquals(50, matches.get(2).getCoveragePercent());
    assertEquals(100, matches.get(3).getCoveragePercent());
  }

  @Test
  void downweightsLimitedInformationWithoutBuryingStrongMatches() {
    QualificationProfile profile = profile("Java, SQL, Python", "", "", "ANY");
    JobPosting limited = job("a", "1", "A Intern", "", "Java SQL", WorkArrangement.UNKNOWN);
    JobPosting stronger =
        job("a", "2", "Z Intern", "", "Java SQL Python Git AWS", WorkArrangement.UNKNOWN);
    JobPosting manyGaps =
        job("a", "3", "B Intern", "", "Java SQL Python Git AWS Docker CSS HTML Excel Linux C Rust",
            WorkArrangement.UNKNOWN);

    JobPosting twoOfThree =
        job("a", "4", "Data Intern", "", "Java SQL Git", WorkArrangement.UNKNOWN);
    List<InternshipMatch> ranked =
        matcher.rank(profile, List.of(limited, manyGaps, stronger, twoOfThree));

    assertEquals(List.of(stronger, twoOfThree, limited, manyGaps), postings(ranked));
    assertEquals(67, ranked.get(1).getCoveragePercent());
    assertEquals(100, ranked.get(2).getCoveragePercent());
  }

  @Test
  void ranksDistinctSkillsWithStableTiesAndKeepsBoardScopedIdentity() {
    QualificationProfile profile = profile("Java, python, JAVA", "", "", "ANY");
    JobPosting one = job("a", "1", "Web Intern", "Ottawa", "Java Java", WorkArrangement.HYBRID);
    JobPosting two = job("b", "1", "Web Intern", "", "python and JAVA", WorkArrangement.UNKNOWN);
    JobPosting alpha = job("a", "9", "Cloud Co-op", "", "python", WorkArrangement.REMOTE);
    JobPosting other =
        job("a", "3", "Internal Tools Engineer", "", "Java python", WorkArrangement.REMOTE);
    List<JobPosting> input = List.of(one, other, two, alpha, one);

    List<InternshipMatch> result = matcher.rank(profile, input);

    assertEquals(List.of(two, alpha, one), postings(result));
    assertEquals(List.of("Java", "python"), result.get(0).getMatchedSkills());
    assertEquals(List.of("Java"), result.get(2).getMatchedSkills());
    assertEquals(List.of(one, other, two, alpha, one), input);
  }

  @Test
  void appliesAnyRoleAndAnyLocationButRequiresEachSpecifiedPreferenceCategory() {
    QualificationProfile profile =
        profile("sql", "Data Science, Backend", "Toronto, Ottawa", "REMOTE");
    JobPosting unknown =
        job("a", "1", "Backend Intern", "Ottawa, ON", "SQL", WorkArrangement.UNKNOWN);
    JobPosting remote =
        job("a", "2", "Data Science Co-op", "Toronto", "sql", WorkArrangement.REMOTE);
    JobPosting wrongMode =
        job("a", "3", "Backend Intern", "Toronto", "sql", WorkArrangement.HYBRID);
    JobPosting wrongRole =
        job("a", "4", "Marketing Intern", "Ottawa", "sql", WorkArrangement.REMOTE);
    JobPosting wrongCity = job("a", "5", "Data Science Intern", "", "sql", WorkArrangement.UNKNOWN);
    JobPosting noSkill = job("a", "6", "Backend Intern", "Ottawa", "Go", WorkArrangement.REMOTE);
    assertEquals(
        List.of(unknown, remote),
        postings(
            matcher.rank(
                profile, List.of(wrongMode, wrongRole, wrongCity, noSkill, remote, unknown))));
  }

  @Test
  void acceptsEachAdvertisedArrangementAndExcludesUnlistedArrangements() {
    JobPosting posting =
        new JobPosting.Builder("greenhouse", "example", "1")
            .title("Java Intern")
            .company("Example")
            .workArrangements(Set.of(WorkArrangement.REMOTE, WorkArrangement.HYBRID))
            .applicationUrl("https://example.org/apply/1")
            .build();
    List<JobPosting> jobs = List.of(posting);
    for (String preference : List.of("REMOTE", "HYBRID", "ANY")) {
      assertEquals(jobs, postings(matcher.rank(profile("Java", "", "", preference), jobs)),
          preference);
    }
    assertTrue(matcher.rank(profile("Java", "", "", "ONSITE"), jobs).isEmpty());
  }

  @Test
  void treatsPunctuationAndMultipleWordSkillsLiterallyAndCountsTitleSkills() {
    QualificationProfile profile = profile("C, c++, C#, Java, data science, .NET", "", "", "any");
    JobPosting job =
        job(
            "a",
            "1",
            "C++ Co-op",
            "",
            "JavaScript with C# and DATA   SCIENCE on .NET",
            WorkArrangement.UNKNOWN);
    assertEquals(
        List.of("c++", "C#", "data science", ".NET"),
        matcher.rank(profile, List.of(job)).get(0).getMatchedSkills());
    assertTrue(
        matcher
            .rank(
                profile,
                List.of(job("a", "2", "Web Intern", "", "JavaScript", WorkArrangement.REMOTE)))
            .isEmpty());
  }

  @Test
  void comparesDistinctPostingSkillsAgainstProfileIncludingCustomSkills() {
    JobPosting posting =
        job("a", "1", "C++ Intern", "", "Juggling, SQL, sql, JavaScript", WorkArrangement.REMOTE);
    InternshipMatch result =
        matcher.rank(profile("sql, Juggling, Java", "", "", "ANY"), List.of(posting)).get(0);
    assertEquals(List.of("C++", "JavaScript"), result.getMissingSkills());
    assertEquals(List.of("sql", "Juggling"), result.getMatchedSkills());
    assertEquals(33, result.getCoveragePercent());
    InternshipMatch withoutCustom =
        matcher.rank(profile("SQL", "", "", "ANY"), List.of(posting)).get(0);
    assertEquals(withoutCustom.getCoveragePercent(), result.getCoveragePercent());

    InternshipMatch updated =
        matcher.rank(profile("SQL, Juggling, C++, JavaScript", "", "", "ANY"), List.of(posting))
            .get(0);
    assertTrue(updated.getMissingSkills().isEmpty());
    assertEquals(100, updated.getCoveragePercent());
    assertEquals(0, new InternshipMatch(posting, List.of()).getCoveragePercent());
  }

  private static List<JobPosting> postings(List<InternshipMatch> matches) {
    return matches.stream().map(InternshipMatch::getPosting).collect(Collectors.toList());
  }

  private static QualificationProfile profile(
      String skills, String roles, String locations, String mode) {
    return new ProfileData("CS", "", skills, roles, locations, mode).toProfile(new User());
  }

  private static JobPosting job(
      String board,
      String id,
      String title,
      String location,
      String description,
      WorkArrangement mode) {
    return new JobPosting.Builder("greenhouse", board, id)
        .title(title)
        .company("Example")
        .location(location)
        .descriptionText(description)
        .workArrangement(mode)
        .applicationUrl("https://example.org/apply/" + id)
        .build();
  }
}
