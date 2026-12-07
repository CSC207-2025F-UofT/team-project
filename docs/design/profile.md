# Student profile and internship recommendations

Lingnan Meng leads profile creation (UC5), profile updates (UC6), personalized recommendations (UC7) and skill gap analysis (UC10). UC7 is the main MVP use case. UC10 adds a comparison for each recommendation.

[Project README](../../README.md) · [PlantUML sources](../../profile-uml/plantuml) · [PNG copies for slides](../../profile-uml/png)

## Try the offline demo

From the project root, use JDK 11 and Maven. The following commands use fictional postings and a separate temporary profile so you can try the example without changing your usual profile.

**macOS or Linux**

```bash
mvn verify
demo_dir=$(mktemp -d)
java -Dinternfinder.profile="$demo_dir/profile.json" -jar target/TeamProject-1.0-SNAPSHOT.jar --demo
```

**Windows PowerShell**

```powershell
mvn verify
$demoDir = Join-Path $env:TEMP ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $demoDir | Out-Null
$profilePath = Join-Path $demoDir 'profile.json'
java "-Dinternfinder.profile=$profilePath" -jar target/TeamProject-1.0-SNAPSHOT.jar --demo
```

**Try the skill comparison**

1. Open **Profile**, enter `Computer Science` and the skill `Python`, leave preferences unrestricted and select **Save profile**.
2. Choose **View recommendations**. Select **Data Science Co-op**. The posting mentions Python and SQL. Python matches and SQL appears under **Not listed in your profile**.
3. Choose **Edit profile**, add SQL alongside Python and select **Save changes**. Return to the posting. Both skills now match. The label still says **Limited info** because the posting contains only two catalog skills.
4. Try saving just SQL. Only **Data Science Co-op** matches. You can see this change without pressing **Refresh job postings**.

The usual profile path is `~/.intern-finder/profile.json`. To reopen the demo profile, repeat the Java command in the same terminal.

## Profile storage

The app stores one student per profile file. `User` provides a stable identity. `QualificationProfile` requires a program and at least one distinct skill. The graduation year is optional and must have four digits if supplied. Preferred roles, locations and work arrangement are optional.

Each window remembers the profile it loaded. When a student saves, the app checks the student ID and revision under the file lock and applies the fields that changed in that window to the latest saved profile. If both windows edit the program, the last successful save sets the program. If one edits the program and the other edits skills, both changes are saved. Other windows refresh automatically while their Profile tab is visible. If a window has unsaved edits, it displays a notice and keeps the draft. The student can save those edits or choose **Reload profile** to discard them and see the latest saved values.

## Clean Architecture

[ProfileApplication](../../src/main/java/app/ProfileApplication.java) connects the Swing views, controllers, interactors, presenters and data access implementations. UC5 and UC6 share a form. UC7 calculates the comparison for UC10 as it ranks postings. Selecting a row displays those existing details.

### Design choices

- **Strategy.** `InternshipMatcher` defines the ranking operation. `KeywordInternshipMatcher` implements the MVP rules. A different ranking rule can implement that interface and be selected in `ProfileApplication`. [Matching strategy](../../src/main/java/use_case/recommendation/KeywordInternshipMatcher.java)
- **Observer.** The profile and recommendation view models use `PropertyChangeSupport`. Each Swing view listens for the latest state. This lets the presenter publish results without knowing which Swing components display them. [Observable view model](../../src/main/java/interface_adapter/ObservableViewModel.java)
- **Dependency inversion.** Interactors depend on the inner `ProfileRepository` and `JobSource` interfaces. The outer adapters handle JSON files and Greenhouse HTTP. Only board requests go to Greenhouse. Profile data and ranking stay local. [Profile repository](../../src/main/java/use_case/profile/ProfileRepository.java) · [Shared job contract](shared-job-contract.md)

- **Decorator.** When shortlisting is enabled, `RecommendationPostingOutputDecorator` wraps the presenter. It keeps the original postings available for **Save to Shortlist** as the displayed rows change.

## Matching and ranking

Finder accepts a search query (UC4). Recommendations use the saved profile and the configured Greenhouse boards. The matcher checks internship titles, role and location preferences, and work arrangement. It retains postings whose arrangement is unknown. Program and graduation year do not affect ranking.

A posting needs at least one matching profile skill in its title or description. Matching ignores case, checks word boundaries and recognizes selected aliases. For example, Java skips JavaScript, while React and React.js count as the same skill. A posting appears once per stable ID.

[InternshipMatch](../../src/main/java/use_case/recommendation/InternshipMatch.java) uses two different measures.

- **Catalog coverage** counts how many detected catalog skills appear in the profile. The app shows a percentage for three or more detected skills and **Limited info** for one or two. It shows **Custom match only** when a custom profile keyword matches and the app detects no catalog skills in the posting.
- **Ranking** includes custom profile matches. With `m` distinct matched skills and `g` detected catalog skills absent from the profile, the score is `m / (m + g + 4)`. The matcher multiplies it by 0.8 when fewer than three catalog skills are detected. Ties favour more matches, then title, company and stable ID.

For example, try `Analyze data` as your only profile skill in the offline demo. The phrase matches **Data Science Co-op**. The posting also mentions Python and SQL, so the app displays **0 of 2 · Limited info**.

For ranking, three matches and two gaps score 0.33. Two matches and no gaps with only two detected skills score 0.27. This lets a posting with more evidence rank higher. Neither value measures the chance of getting hired.

## Diagrams

Select any diagram to open the full image. Each source link opens the editable PlantUML file.

### Create profile classes

The create interactor validates the form through the profile model and saves the first profile through the repository.

[![Create profile classes](../../profile-uml/svg/03_createprofile_classes.svg)](../../profile-uml/svg/03_createprofile_classes.svg)

[PlantUML source](../../profile-uml/plantuml/03_createprofile_classes.puml)

### Create profile sequence

A successful first save returns the profile and its revision. Validation or storage errors leave the form available for correction.

[![Create profile sequence](../../profile-uml/svg/09_create_core.svg)](../../profile-uml/svg/09_create_core.svg)

[PlantUML source](../../profile-uml/plantuml/09_create_core.puml)

### Update profile classes

The update interactor uses the loaded snapshot as the baseline for edits.

[![Update profile classes](../../profile-uml/svg/04_updateprofile_classes.svg)](../../profile-uml/svg/04_updateprofile_classes.svg)

[PlantUML source](../../profile-uml/plantuml/04_updateprofile_classes.puml)

### Load profile sequence

Loading distinguishes a missing profile from a stored profile that could not be read.

[![Load profile sequence](../../profile-uml/svg/10_update_load.svg)](../../profile-uml/svg/10_update_load.svg)

[PlantUML source](../../profile-uml/plantuml/10_update_load.puml)

### Update profile sequence

The repository applies the edited fields to the latest profile while holding the file lock.

[![Update profile sequence](../../profile-uml/svg/11_update_save.svg)](../../profile-uml/svg/11_update_save.svg)

[PlantUML source](../../profile-uml/plantuml/11_update_save.puml)

### Recommendation classes

UC7 and UC10 share the matcher, result objects and presentation code. The diagram shows the main dependencies.

[![Recommendation classes](../../profile-uml/svg/05_recommendation_classes.svg)](../../profile-uml/svg/05_recommendation_classes.svg)

[PlantUML source](../../profile-uml/plantuml/05_recommendation_classes.puml)

### Recommendation sequence

The first search shows ranked previews as boards respond. Saving a profile reuses available postings. An explicit refresh requests fresh postings while keeping the previous list visible. If only some boards respond, the app shows partial results with a warning.

[![Recommendation sequence](../../profile-uml/svg/12_recommendation_core.svg)](../../profile-uml/svg/12_recommendation_core.svg)

[PlantUML source](../../profile-uml/plantuml/12_recommendation_core.puml)

### Skill gap sequence

The matcher prepares the comparison during ranking. Selecting a row shows its matching keywords, possible gaps and an excerpt when available. A gap means a skill was absent from the saved profile. The posting may mention optional skills or use wording the catalog misses.

[![Skill gap sequence](../../profile-uml/svg/10_skill_gap.svg)](../../profile-uml/svg/10_skill_gap.svg)

[PlantUML source](../../profile-uml/plantuml/10_skill_gap.puml)

## Regenerate the diagrams

1. Edit the corresponding `.puml` file in [plantuml](../../profile-uml/plantuml). Keep the filename so existing links continue to work.
2. From the repository root, run the commands below in Terminal. The first command downloads PlantUML 1.2025.10 to your home folder. You only need it once.

```bash
curl -fL https://repo.maven.apache.org/maven2/net/sourceforge/plantuml/plantuml/1.2025.10/plantuml-1.2025.10.jar -o "$HOME/plantuml.jar"
java -Djava.awt.headless=true -jar "$HOME/plantuml.jar" -failfast2 -charset UTF-8 -tsvg -o ../svg profile-uml/plantuml/*.puml
java -Djava.awt.headless=true -jar "$HOME/plantuml.jar" -failfast2 -charset UTF-8 -tpng -o ../png profile-uml/plantuml/*.puml
```

3. Open the SVG in the design page preview and check that labels and arrows are readable. Commit the source and both image formats together. To update just one diagram, replace the wildcard in both commands with its filename.

## Tests

[UC7 interactor tests](../../src/test/java/use_case/recommendation/RecommendationInteractorTest.java) · [Ranking tests](../../src/test/java/use_case/recommendation/KeywordInternshipMatcherTest.java) · [Persistence tests](../../src/test/java/data_access/FileProfileDataAccessTest.java) · [Swing workflow tests](../../src/test/java/view/ProfileWorkflowTest.java)
