# HikeID - Walking Route Planner

A CSC207 team project: a desktop app for pedestrians, written in Java Swing on an OpenStreetMap map. Click the map to drop waypoints and drag them to adjust the route. The app draws the walking path between waypoints, estimates the walking time and names each stop. Routes can be saved to MongoDB, where similar routes, similar walkers and popular routes are worked out for recommendations. The code follows Clean Architecture.

![Project architecture](plantuml/project/project-overall.png)

## User stories

| User story | Responsible | Status |
|---|---|---|
| As a walker, I want to plan a route on the map and see how long it will take to walk. | Atilla | Waypoints, walking path, time estimate, place names, saving |
| As a walker, I want to see popular routes near me, and routes and walkers similar to mine. | Daniel | Recommendation algorithms and seed tool |
| As a walker, I want to sign up, keep my past routes and times, add friends and compare on leaderboards. | James | In progress (`feature/database-signin`) |

## APIs

| API | Used for | Code |
|---|---|---|
| OpenStreetMap tiles, through JMapViewer 2.24 | Displaying the map | `views/RouteMap.java` |
| [BRouter](https://brouter.de) (public server, no key) | Walking path between waypoints and its time | `data_access/BRouterRoutingDataAccessObject.java` |
| [Nominatim](https://nominatim.openstreetmap.org) (no key) | Place name for each waypoint | `data_access/NominatimPlaceNameDataAccessObject.java` |
| MongoDB Atlas (Java sync driver 5.9.1) | Saved routes, users, recommendations | `data_access/MongoRouteDataAccessObject.java`, `data_access/SeedData.java` |

## Running from a fresh checkout

1. Install JDK 17 or newer and Maven 3.9 or newer. The app needs internet access for the map, BRouter, Nominatim and MongoDB.
2. Clone the repository and open a terminal in its folder.
3. Set the `MONGO_URI` environment variable to the MongoDB connection string (ask the team for it; never commit it). It is the only database setting: the app and `SeedData` both read it, and the app will not start without it.

   ```bash
   export MONGO_URI="mongodb+srv://<user>:<password>@<cluster>/"     # macOS / Linux
   ```
   ```powershell
   $env:MONGO_URI = "mongodb+srv://<user>:<password>@<cluster>/"     # Windows PowerShell
   ```

4. Start the app:

   ```bash
   mvn compile exec:java -Dexec.mainClass=app.Main
   ```
   In PowerShell, quote the property: `mvn compile exec:java "-Dexec.mainClass=app.Main"`. In IntelliJ, open the folder as a Maven project, add `MONGO_URI` to the run configuration's environment variables, and run `app.Main`. The app opens on the log-in screen.

5. Optional: fill the database with fake users and routes and print their recommendations. This needs `MONGO_URI`. Fake documents are marked `seed=true`, so running it again only replaces fake data.

   ```bash
   mvn compile exec:java -Dexec.mainClass=data_access.SeedData
   ```

## Building a runnable JAR

The Maven Shade plugin in `pom.xml` bundles the app and all its dependencies into one JAR with `Main-Class: app.Main`.

1. Build it (JDK 17+ and Maven 3.9+):

   ```bash
   mvn clean package              # runs the tests first
   mvn clean package -DskipTests  # skips the tests
   ```

   This writes `target/HikeID.jar`.

2. Run it. This needs only JDK 17+ (no Maven) and `MONGO_URI` set as in step 3 above:

   ```bash
   java -jar target/HikeID.jar
   ```

3. Optional: run the seed tool from the same JAR:

   ```bash
   java -cp target/HikeID.jar data_access.SeedData
   ```

The connection string is never put in the JAR; it is always read from `MONGO_URI` when the app starts.

## Tests and style

```bash
mvn test                  # JUnit 5 tests
mvn checkstyle:check      # style rules from checkstyle.xml; fails on any violation
mvn checkstyle:checkstyle # same check as an HTML report in target/reports/checkstyle.html
```

## Diagrams

Both diagram sets are in `plantuml/`. Run these commands from the repository root.

### Slide diagrams: `plantuml/project/`, `drawmap/`, `accounts/` and `recommendations/` (TikZ / LaTeX)

These diagrams are made with **TikZ (LaTeX)**, not PlantUML, for exact control over layout and arrows. There are eight diagrams:

| Diagram | Shows |
|---|---|
| `project/project-overall` | Whole project: every feature on the Clean Architecture layers |
| `drawmap/drawmap-overall` | Route planning: Clean Architecture overview |
| `drawmap/drawmap-flow` | Route planning: request-to-response flow |
| `drawmap/drawmap-class` | Route planning: every class, grouped by role |
| `accounts/accounts-flow` | Accounts and friends: request-to-response flow |
| `accounts/accounts-class` | Accounts and friends: every class, grouped by role |
| `recommendations/recommendations-flow` | Routes screen and recommendations: request-to-response flow |
| `recommendations/recommendations-class` | Routes screen and recommendations: every class, grouped by role |

Each diagram shows dependency inversion with two kinds of arrow:
- a solid arrow means "depends on" or "calls";
- a dashed arrow with an open triangle means "implements".

Controllers call input boundaries, which interactors implement. Interactors call output boundaries and data access interfaces, which presenters and data access objects implement. So every arrow that crosses a layer border points inwards. The account screens have no interface adapters: their views call the interactors directly and show what they return. The recommendation algorithms compare routes through `RouteSimilarityStrategy`, which `FrechetRouteSimilarity` implements (the Strategy pattern). The colours follow the course's CAVE layer colours and are shared through `cave-style.tex`.

You need two tools:
- a LaTeX distribution: TeX Live or MiKTeX, with the `standalone`, `tikz`, `lmodern` and `hyphenat` packages;
- `pdftoppm` from Poppler: MiKTeX includes it, use `apt install poppler-utils` on Linux or `brew install poppler` on macOS.

```bash
cd plantuml/project
pdflatex project-overall.tex && pdftoppm -singlefile -png -r 250 project-overall.pdf project-overall
cd ../drawmap
for f in drawmap-overall drawmap-flow drawmap-class; do pdflatex $f.tex && pdftoppm -singlefile -png -r 250 $f.pdf $f; done
cd ../accounts
for f in accounts-flow accounts-class; do pdflatex $f.tex && pdftoppm -singlefile -png -r 250 $f.pdf $f; done
cd ../recommendations
for f in recommendations-flow recommendations-class; do pdflatex $f.tex && pdftoppm -singlefile -png -r 250 $f.pdf $f; done
```
```powershell
cd plantuml/project
pdflatex project-overall.tex; pdftoppm -singlefile -png -r 250 project-overall.pdf project-overall
cd ../drawmap
foreach ($f in "drawmap-overall", "drawmap-flow", "drawmap-class") { pdflatex "$f.tex"; pdftoppm -singlefile -png -r 250 "$f.pdf" $f }
cd ../accounts
foreach ($f in "accounts-flow", "accounts-class") { pdflatex "$f.tex"; pdftoppm -singlefile -png -r 250 "$f.pdf" $f }
cd ../recommendations
foreach ($f in "recommendations-flow", "recommendations-class") { pdflatex "$f.tex"; pdftoppm -singlefile -png -r 250 "$f.pdf" $f }
```

Each command writes a PNG next to its `.tex` file. A Beamer deck can also include the PDFs directly.

### Detailed UML: `plantuml/old/` (PlantUML)

These are detailed class and sequence diagrams for each route-planning use case, plus `architecture_overview`, which shows every package of the project on its layer. They are written in PlantUML. They share `style.iuml`, which uses PlantUML's built-in Smetana layout, so Graphviz is not needed. Download `plantuml.jar` from [plantuml.com](https://plantuml.com/download), then run:

```bash
java -jar plantuml.jar -tpng "plantuml/old/*.puml"
```

The PNGs are written next to the `.puml` files. A PlantUML plugin for VS Code or IntelliJ can preview and export them too.
