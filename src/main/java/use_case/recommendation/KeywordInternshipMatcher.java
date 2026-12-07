package use_case.recommendation;

import entity.JobPosting;
import entity.QualificationProfile;
import entity.WorkArrangement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import use_case.common.InternshipClassifier;

/**
 * Matches profile skills against internship titles and descriptions and ranks the results.
 */
public final class KeywordInternshipMatcher implements InternshipMatcher {
  private static final List<List<String>> ALIASES =
      List.of(
          List.of("Mathematics", "Math", "Maths", "Mathematical"),
          List.of("Problem Solving", "Problem-Solving"),
          List.of("Statistics", "Stats"),
          List.of("Financial Modelling", "Financial Modeling"),
          List.of("Data Visualization", "Data Visualisation"),
          List.of("JavaScript", "JS"),
          List.of("React", "React.js", "ReactJS"),
          List.of("Vue", "Vue.js", "VueJS"),
          List.of("Node.js", "NodeJS"),
          List.of("PostgreSQL", "Postgres"));

  // The catalog suggests gaps. Profile skills can also include custom terms.
  private static final Map<String, SkillTerm> CATALOG =
      catalog(
          List.of(
              ".NET", "AWS", "Angular", "Azure", "C", "C#", "C++", "CSS", "Docker", "Excel",
              "Figma", "Git", "HTML", "Java", "JavaScript", "Kotlin", "Kubernetes", "Linux",
              "Machine Learning", "MongoDB", "MySQL", "Node.js", "Pandas", "PostgreSQL", "Power BI",
              "Python", "React", "Rust", "SQL", "Scala", "Spring Boot", "Swift", "Tableau",
              "TensorFlow", "TypeScript", "Vue",
              "Mathematics", "Statistics", "Probability", "Linear Algebra", "Calculus",
              "Data Analysis", "Data Visualization", "Statistical Analysis", "Econometrics",
              "Financial Modelling", "Accounting", "Forecasting", "Risk Management",
              "Communication", "Teamwork", "Project Management", "Public Speaking",
              "PowerPoint", "Quantitative Analysis", "Regression", "Time Series",
              "Problem Solving", "Critical Thinking", "Leadership", "Collaboration",
              "Negotiation", "Market Research", "Budgeting", "Digital Marketing",
              "English", "Vietnamese", "French", "Spanish", "Portuguese", "German",
              "Italian", "Dutch", "Mandarin", "Cantonese", "Chinese", "Japanese", "Korean",
              "Arabic", "Hindi", "Urdu", "Punjabi", "Bengali", "Russian", "Thai",
              "Indonesian", "Polish", "Turkish", "Tagalog"));

  @Override
  public List<InternshipMatch> rank(QualificationProfile profile, List<JobPosting> postings) {
    Map<String, SkillTerm> skills = profileSkills(profile.getSkills());
    List<Pattern> roles = patterns(profile.getPreferredRoles());
    List<Pattern> locations = patterns(profile.getPreferredLocations());
    Map<String, InternshipMatch> matches = new LinkedHashMap<>();
    for (JobPosting job : postings) {
      if (!InternshipClassifier.isInternship(job.getTitle())
          || !allows(roles, job.getTitle())
          || !allows(locations, job.getLocation())
          || !allowsArrangement(profile, job.getWorkArrangement())) {
        continue;
      }
      if (!matches.containsKey(job.getStableId())) {
        InternshipMatch match = match(job, skills);
        if (match != null) {
          matches.put(job.getStableId(), match);
        }
      }
    }
    return InternshipMatch.ranked(matches.values());
  }

  private static InternshipMatch match(JobPosting job, Map<String, SkillTerm> skills) {
    List<String> matched = new ArrayList<>();
    int catalogMatches = 0;
    String excerpt = "";
    for (Map.Entry<String, SkillTerm> entry : skills.entrySet()) {
      SkillTerm skill = entry.getValue();
      String text = job.getTitle();
      Matcher hit = skill.pattern.matcher(text);
      if (!hit.find()) {
        text = job.getDescriptionText();
        if (!hit.reset(text).find()) {
          continue;
        }
      }
      if (matched.isEmpty()) {
        excerpt = excerpt(text, hit.start(), hit.end());
      }
      matched.add(skill.name);
      if (CATALOG.containsKey(entry.getKey())) {
        catalogMatches++;
      }
    }
    if (matched.isEmpty()) {
      return null;
    }

    List<String> missing = new ArrayList<>();
    CATALOG.forEach(
        (key, skill) -> {
          if (!skills.containsKey(key) && mentionsSkill(job, skill.pattern)) {
            missing.add(skill.name);
          }
        });
    return new InternshipMatch(job, matched, missing, excerpt, catalogMatches);
  }

  private static Map<String, SkillTerm> catalog(List<String> names) {
    Map<String, SkillTerm> catalog = new LinkedHashMap<>();
    for (String name : names) {
      String alternatives = variants(name).stream()
          // The .js suffix in React.js or Node.js is not a separate JavaScript mention.
          .map(alias -> alias.equals("JS") ? "(?<!\\.)JS" : phrase(alias))
          .collect(Collectors.joining("|"));
      // Avoid interpreting funding rounds or a driver's licence as programming skills.
      if (name.equals("C")) {
        alternatives = "(?<!series )(?<!class )" + alternatives;
      }
      catalog.put(name.toLowerCase(Locale.ROOT), new SkillTerm(name, bounded(alternatives)));
    }
    return catalog;
  }

  private static Map<String, SkillTerm> profileSkills(List<String> names) {
    Map<String, SkillTerm> skills = new LinkedHashMap<>();
    for (String name : names) {
      String key = variants(name).get(0).toLowerCase(Locale.ROOT);
      SkillTerm known = CATALOG.get(key);
      // Keep the student's first spelling while reusing the catalog's compiled pattern.
      skills.putIfAbsent(key, new SkillTerm(name, known == null ? term(name) : known.pattern));
    }
    return skills;
  }

  private static List<String> variants(String name) {
    for (List<String> group : ALIASES) {
      if (group.stream().anyMatch(name::equalsIgnoreCase)) {
        return group;
      }
    }
    return List.of(name);
  }

  private static final class SkillTerm {
    private final String name;
    private final Pattern pattern;

    private SkillTerm(String name, Pattern pattern) {
      this.name = name;
      this.pattern = pattern;
    }
  }

  private static String excerpt(String text, int matchStart, int matchEnd) {
    int start = Math.max(0, matchStart - 65);
    int end = Math.min(text.length(), matchEnd + 85);
    // Expand to spaces so punctuation stays attached to words such as Node.js and C++.
    while (start > 0 && !isSpace(text.charAt(start - 1)) && !isSpace(text.charAt(start))) {
      start--;
    }
    while (end < text.length() && !isSpace(text.charAt(end)) && !isSpace(text.charAt(end - 1))) {
      end++;
    }
    return (start > 0 ? "…" : "") + text.substring(start, end).strip()
        + (end < text.length() ? "…" : "");
  }

  private static boolean isSpace(char character) {
    return Character.isWhitespace(character) || Character.isSpaceChar(character);
  }

  private static Map<String, Pattern> skillPatterns(List<String> names) {
    Map<String, Pattern> skills = new LinkedHashMap<>();
    names.forEach(skill -> skills.put(skill, term(skill)));
    return skills;
  }

  private static List<String> detectedSkills(JobPosting job, Map<String, Pattern> skills) {
    return skills.entrySet().stream()
        .filter(entry -> mentionsSkill(job, entry.getValue()))
        .map(Map.Entry::getKey)
        .collect(Collectors.toCollection(ArrayList::new));
  }

  private static boolean allowsArrangement(QualificationProfile profile, WorkArrangement mode) {
    return mode == WorkArrangement.UNKNOWN
        || profile.getPreferredArrangement().orElse(mode) == mode;
  }

  private static boolean mentionsSkill(JobPosting posting, Pattern skill) {
    return skill.matcher(posting.getTitle()).find()
        || skill.matcher(posting.getDescriptionText()).find();
  }

  private static List<Pattern> patterns(List<String> terms) {
    return terms.stream().map(KeywordInternshipMatcher::term).collect(Collectors.toList());
  }

  private static boolean allows(List<Pattern> preferences, String text) {
    return preferences.isEmpty()
        || preferences.stream().anyMatch(pattern -> pattern.matcher(text).find());
  }

  private static Pattern term(String term) {
    return bounded(phrase(term));
  }

  private static String phrase(String term) {
    return Arrays.stream(term.split(" ")).map(Pattern::quote).collect(Collectors.joining("\\s+"));
  }

  private static Pattern bounded(String phrase) {
    // Include + and # in token boundaries so C, C# and C++ remain distinct skills.
    return Pattern.compile(
        "(?<![\\p{L}\\p{N}_+#])(?:" + phrase + ")(?![\\p{L}\\p{N}_+#])",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
  }
}
