# AccessGraph

**Accessibility-aware TTC route planning — CSC207, University of Toronto, Fall 2026**

AccessGraph is a planned Java desktop application that helps TTC passengers find routes that meet their mobility needs. It models transit connections as a graph, excludes connections that violate a passenger's accessibility requirements, and recalculates routes when a disruption makes a connection unavailable.

**Team:** Hayk Danghyan, Dean Wu, Hongbo Wang, and Adrian Lau — Group 17.

## Run the map demo

Build with Java 11 or newer and Maven 3.6.3 or newer. Run the app on a graphical desktop with internet access for the map.

```sh
mvn clean package
java -jar target/accessgraph.jar
```

1. Sign in with username `demo` and password `accessgraph`. These public credentials are for the local demo account.
2. The map opens over downtown Toronto and asks your computer's own location service where you are. If location is turned on for desktop apps in your system settings, your position appears at street-level zoom within a few seconds. If it is turned off, the map says so, and **Location settings** opens the right page of the system settings. You can explore the map either way.
3. Drag to pan. Scroll over the map to zoom smoothly around the pointer, double-click to zoom in one level, or use **+** and **−**. A scale appears while the zoom changes and shows how far things are. With keyboard focus on the map, use the arrow keys to pan. The arrow button at the right edge (**My location**) recenters on a fresh fix, or asks the system for one.
4. Drag across the compass, or drag the map with the right mouse button, to turn the map; names and markers stay upright. Click the compass, or press Enter on it, to put north back at the top. The left and right arrow keys turn the map a step at a time while the compass has the keyboard focus.
5. Choose **Stop sharing** to hide your live position. **Sign out** returns to the login page and ends the location session.
6. Type in **Search stations** to find a station by name, or click a station's dot on the map. Its card says how the TTC lists its accessibility and when that was checked. **Route from here** and **Route to here** put the station into the route planner.
7. In **Plan route**, choose **Transit**, **Walk** or **Drive** and select **Find route**. The journey is drawn on the map, and the map moves to show all of it. Transit journeys follow your accessibility profile. Walking and driving routes follow the streets and are not checked for stairs, curbs or slopes.
8. The button at the top of the journey panel puts the panel away into a narrow strip of symbols, which gives the map the room. The strip has a symbol for bringing the panel back, one for station search, and one for each section.
9. The map-mode button at the right edge chooses between the standard map and one with the subway lines drawn over it. It also sets the appearance: **Automatic** follows the light or dark appearance chosen in your system settings, at startup and whenever the window comes back to the front, and **Light** and **Dark** hold one whatever the system says.

The journey panel floating over the map holds route planning, disruptions, saved trips and the accessibility profile, which the course specification below describes.

### Map and location data

The app draws its own map from OpenStreetMap data, which [OpenFreeMap](https://openfreemap.org/) serves as vector tiles in the OpenMapTiles layout. It asks only for the squares of data that cover the current view and keeps them in `~/.accessgraph/map` for up to two weeks, since the data set is rebuilt weekly. While the map is zooming it asks for the view it will stop on, not for the levels it passes through. The requests identify the displayed area.

The map is drawn quietly on purpose: land, water, green space and roads in soft colours, with names for districts and streets and a short list of landmark kinds such as hospitals, rail stations, parks, museums and campuses. Shops, cafés and other everyday places in the data are left out, so the stations drawn on top are what stands out. Start the app with `-Daccessgraph.map=osm` to show the standard [OpenStreetMap tile pictures](https://operations.osmfoundation.org/policies/tiles/) instead; those are cached in `~/.accessgraph/tiles` and drawn with their colours toned down.

Your position comes from the operating system's own location service: the Windows location service on Windows and Location Services on macOS. No browser is involved. Java has no location interface, so a small helper script that ships inside the app is run by a tool the system already has (Windows PowerShell, or `osascript`) and reports each fix to the app. The system decides whether apps may know the position, and the app cannot override that setting. Exact device coordinates stay in memory, are never written to disk and are never sent anywhere; the app draws the position marker locally. A location fix expires after 60 seconds, and the helper stops when you choose **Stop sharing**, sign out or close the app. The Windows helper is verified on Windows 11. The macOS helper follows the same line-by-line protocol but has not yet been run on a Mac.

Walking and driving routes between two stations come from the [FOSSGIS routing service](https://routing.openstreetmap.de/about.html), which runs the OSRM engine over OpenStreetMap data. A request carries the coordinates of the two stations and nothing about the device. The app sends one only when you ask for a walking or driving route, and never more than one a second, as the service's policy asks.

The window's light or dark appearance is read from the system settings. Start the app with `-Daccessgraph.appearance=light` or `-Daccessgraph.appearance=dark` to choose one yourself.

The desktop app needs no API key or billing account.

### Station accessibility evidence and coverage

The bundled snapshot was checked on **November 9, 2026** and contains **109 station locations: 103 affirmative listings, 4 limited listings, and 2 unknown/conflicting listings**. Coordinates and station identifiers come from [TTC's merged GTFS dataset](https://open.toronto.ca/dataset/merged-gtfs-ttc-routes-and-schedules/), feed `S1000544` (November 1–December 19, 2026). This is a snapshot, not live station status.

Accessibility comes from each station's official TTC page, whose URL and check date are retained in every catalogue row. The downloaded GTFS marks **all 114 parent station records** with `wheelchair_boarding=1`, including known incomplete/limited stations, so that field is not used as accessibility evidence. Only a TTC “Accessible” station feature or affirmative overview qualifies. Conflicting details remain unknown: College and Lawrence currently have an accessible badge alongside an overview saying “No”, so neither is shown on the demo map. Islington, King, Museum, and Old Mill have limited listings. These conservative classifications describe the source records, not an independent accessibility audit.

Station pages are paired to GTFS parents through their boarding stop codes. Five unmatched retired Line 3 locations (Ellesmere, Lawrence East, McCowan, Midland, and Scarborough Centre) are omitted. The TTC GTFS coordinates identify station locations. The TTC station details pages provide entrance information where available. Elevator outages, partial platform access, construction, and other disability-specific requirements can change whether a journey is usable. Check official TTC station details and elevator alerts for current information.

To regenerate the snapshot, use Python **3.9+** (standard library only), then rebuild:

```sh
python3 scripts/update_station_catalogue.py
python3 scripts/update_station_stops.py
python3 -m unittest discover -s scripts -p 'test_*.py'
mvn clean package
```

`update_station_stops.py` writes `ttc-station-stops.tsv`, the GTFS boarding stops of every catalogued station. TTC realtime alerts name platforms by stop id, and this table matches them to stations. It reads the GTFS archive only and accepts the same `--gtfs-zip` argument.

The updater downloads the official GTFS archive (currently about 68 MB), the TTC station directory, and matching station pages. Failed downloads or an unexpectedly small catalogue abort before replacing the shipped data. Optional `--gtfs-zip`, `--directory-html`, and `--cache-dir` arguments support repeatable local inspection; cached pages retain their original check dates. Resource files are in `src/main/resources/data/`. Coordinate data is attributed to the City of Toronto / TTC under the [Open Government Licence – Toronto](https://open.toronto.ca/open-data-license/).

### Code organization

| Package | Responsibility |
| --- | --- |
| `entity` | TTC station records, timestamped device positions, and street routes. |
| `use_case.sign_in` | Sign-in rules and the authentication boundary. |
| `use_case.station_map` | Map-session rules, viewport geometry, and the location boundary. |
| `use_case.find_station` | Station search by name and the details shown on a station card. |
| `use_case.street_route` | Walking and driving routes between two stations, and the routing-service boundary. |
| `interface_adapter` | Controllers, presenters and view models, and the ports for map data, opening links, and the system appearance. |
| `data_access` | Demo account, map data and its cache, the system location helper, the street-routing service, the system appearance, and the station reader. |
| `view` | Swing sign-in and map screens. The map view draws the map from raw data, lays names over it, and handles gestures. |
| `app` | Dependency injection and desktop startup. |

The use cases know neither Swing nor the providers. `AppFactory` injects the concrete adapters, and the Swing map view keeps decoded tiles in memory and loads missing tiles off the event dispatch thread. The local demo authenticator can be replaced behind the same boundary when account management is in scope.

## Project specification

### Purpose and intended users

The application is intended for TTC passengers who need step-free or wheelchair-accessible journeys, or who want to limit transfers and walking. A route should be recommended only when the available data supports its compatibility with the selected requirements.

The first version will cover a manageable, explicitly documented subset of the TTC network. It will focus on station-to-station travel and relevant entrance, platform, and transfer connections where supporting data is available.

### Core behaviour

- Let passengers select an origin, destination, and accessibility profile through a Swing interface.
- Represent travel and transfer connections using a weighted graph with nonnegative estimated travel times.
- Use Dijkstra's algorithm to find a feasible route, tracking any additional state needed to enforce constraints such as a transfer limit.
- Treat accessibility restrictions as hard constraints: a connection requiring stairs must be excluded when stairs are disallowed.
- Distinguish confirmed accessibility from unknown accessibility. Do not silently treat missing information as accessible.
- Display the route's station sequence, estimated duration, transfer count, and relevant accessibility explanations.
- Apply supported disruptions to the affected connections, then recalculate the selected journey.
- Save accessibility preferences and frequent journeys locally so they survive an application restart.

Travel times may initially be estimates rather than live arrival predictions. Results must identify their data source and whether live, cached, or simulated conditions are being used. The application is a course prototype; it does not provide verified end-to-end navigation guarantees.

## User stories and acceptance criteria

Each teammate will lead at least one complete use case across its application layers. Owners are **to be agreed by the team**; the order below does not assign work to particular members.

### 1. Accessible route planning

> As a TTC passenger, I want to find a route between two stations that meets my accessibility requirements so that I can avoid barriers I cannot navigate.

**Owner:** Adrian Lau. MVP implemented: choose two stations in the panel beside the map and select **Find route** (step-free profile, at most 2 transfers, Lines 1, 2 and 4).

Acceptance criteria:

- A passenger can select two supported stations and search using their current accessibility profile.
- Every returned route satisfies the supported hard constraints and uses only available connections.
- Results show the station sequence, estimated duration, transfer count, and accessibility information.
- Invalid selections, unsupported stations, and searches with no feasible route produce clear messages.

### 2. Accessibility profile management

> As a passenger with mobility restrictions, I want to save my accessibility preferences so that future searches automatically consider my needs.

**Owner:** Hayk Danghyan. In **Plan route**, the active settings appear above **Find route**. Select **Edit profile** to set wheelchair access, stairs, escalators, and a transfer limit. **Save profile** stores the settings in `~/.accessgraph/profile.properties` and refreshes the last route and any loaded trip comparison. A failed save keeps the edits available for retry and searches continue using the previous profile.

On first use or when the saved file cannot be read, the Profile tab opens with step-free routing and a limit of two transfers. The bundled data identifies confirmed accessible stations for boarding, changing lines, and exiting. Escalator preferences are stored, but station-level data cannot verify specific escalator paths.

Acceptance criteria:

- A passenger can configure wheelchair-accessibility requirements, whether stairs and escalators are permitted, and a maximum transfer count.
- The profile is saved locally and restored after restarting the application.
- Subsequent searches use the saved preferences unless the passenger changes them.
- Missing or invalid saved data is reported clearly and does not crash the application; the passenger can confirm a new profile before searching.

### 3. Disruption-aware rerouting

> As a TTC passenger, I want my route to be recalculated when a required connection becomes inaccessible so that I can find a feasible alternative.

**Owner:** Dean Wu. MVP implemented: after finding a route, open the **Disruptions** tab beside the map, choose a line, a connection and a type, and select **Simulate disruption**. **Restore selected** makes the connection available again. Simulated disruptions last until the application closes. **Load live TTC alerts** fetches the TTC's current subway alerts and closes the connections that have no service right now; **Clear** goes back to simulated conditions only. The tab says whether live alerts are part of the conditions and when they were loaded, and each active disruption is marked as live or simulated.

Acceptance criteria:

- A passenger can simulate an outage or closure on a supported connection and restore it afterwards.
- The routing graph reflects the disruption, and recalculation excludes the unavailable connection.
- The application explains why the previous route became invalid and displays a replacement or reports that none exists.
- Live disruption retrieval will be added if feed access and connection mapping are validated. Simulation remains available for a repeatable offline demonstration.

### 4. Saved trips and route comparison

> As a frequent TTC passenger, I want to save common journeys and compare their routes under different conditions so that I can quickly choose a suitable journey.

**Owner:** Hongbo Wang.

Acceptance criteria:

- A passenger can name, save, load, and delete an origin–destination pair.
- Saved trips remain available after restarting the application.
- Loading a trip runs a new search using the current accessibility profile and network conditions rather than assuming an old route remains valid.
- When a disruption changes a route, the passenger can compare the previous and recalculated station sequences, estimated durations, and transfer counts. The previous route is clearly labelled if it is no longer feasible.

## Data sources and external API plan

The following sources support either the station map or planned routing integrations:

| Source | Intended use | Validation needed |
| --- | --- | --- |
| [Toronto Open Data: TTC GTFS](https://open.toronto.ca/dataset/merged-gtfs-ttc-routes-and-schedules/) | Station-map coordinates and identifiers; later, travel connections. | Inspected feed `S1000544`; parent accessibility flags are unsuitable on their own. Routing graph still to implement. |
| [OpenFreeMap vector tiles](https://openfreemap.org/) | Keyless map data, drawn by the app in its own style with locally rendered station pins. Credit shown on the map: OpenFreeMap © OpenMapTiles Data from OpenStreetMap. | Live Toronto map verified November 30, 2026. Local fixtures cover the data format, compression, cache reuse, revalidation, and drawing. |
| [OpenStreetMap raster tiles](https://operations.osmfoundation.org/policies/tiles/) | Alternative basemap, chosen with `-Daccessgraph.map=osm`. | Live TTC overview verified. Local fixtures cover cache reuse, revalidation, and marker rendering. |
| [FOSSGIS routing service](https://routing.openstreetmap.de/about.html) | Walking and driving routes between two stations, for comparison with the transit journey. | Validated November 30, 2026: no key is needed, and the policy asks for an identified client, at most one request a second, credit to OpenStreetMap and a link for reporting map errors, all of which the app follows. Routes are not checked for step-free access. |
| Official TTC station pages | Station-level wheelchair-accessibility evidence and source links. | Dated snapshot checked November 9, 2026; two contradictory records remain unknown. No live elevator assessment. |
| [Toronto Open Data: TTC GTFS-Realtime](https://open.toronto.ca/dataset/ttc-gtfs-realtime-gtfs-rt) | Live subway no-service alerts for rerouting, read from `https://gtfsrt.ttc.ca/alerts/subway?format=text`. | Validated November 20, 2026: no key is needed, the text format is read from Java, and alert stop ids map to catalogue stations through GTFS `parent_station`. Only `NO_SERVICE` alerts inside their active period close connections. Elevator and escalator alerts are not applied. |
| [TTC elevators and escalators](https://www.ttc.ca/accessibility/Easier-access-on-the-TTC/Elevators-and-Escalators) | Reference for accessibility information and elevator locations or status. | Determine what information can be reliably incorporated and attributed. |
| [GTFS accessibility documentation](https://gtfs.org/getting-started/features/accessibility/) | Interpret accessibility-related fields. | Check which documented fields the selected TTC data actually supplies. |

The MVP must include at least one verified, working external API integration. Downloaded static files and offline HTTP fixtures alone do not complete that requirement. Launch the demo online and confirm the Toronto map renders from the live tile service. The TTC realtime alert feed is a second live integration: select **Load live TTC alerts** in the Disruptions tab. That request is sent only when the passenger asks for it and carries no journey or location information.

An elevator outage must affect only the connections supported by the data, rather than automatically disabling an entire station. Ambiguous alerts must be identified as such. Deterministic fixtures and clearly labelled simulated conditions will support testing and demonstrations when a live feed is unavailable.

## Technical design

- **Platform:** Java 11 and Swing, built with Maven.
- **Architecture:** Clean Architecture and SOLID principles, with constructor-based dependency injection.
- **Domain:** Stations and network nodes, transit connections, routes, accessibility profiles, disruptions, and saved trips.
- **Use cases:** Interactors with input/output boundaries; controllers, presenters, and view models connect them to Swing.
- **Data access:** Gateway interfaces separate network retrieval and persistence from application logic. Concrete adapters depend on those interfaces.
- **Persistence:** Local JSON files are the initial proposal for profiles and saved trips; the implementation and library choice remain to be agreed.
- **Testing:** JUnit tests for routing, constraints, interactors, disruption updates, and persistence behaviour. Domain logic must be testable without Swing or live network requests.

Routing and use-case logic must not depend on Swing, API response formats, or storage libraries. The exact classes and package structure will be refined during implementation.

## Scope

### Minimum viable product

- A functional Swing route planner for a documented subset of the TTC network.
- Constraint-aware graph routing and clear handling of unavailable routes.
- Persistent profiles and saved journeys.
- Connection-level disruption simulation, rerouting, and before/after comparison.
- One verified, working external API integration.
- Four complete use cases with meaningful contributions from all four teammates.
- Unit tests, design documentation, and a repeatable demonstration.

### Possible extensions

Full-network coverage, live elevator outage integration if not feasible for the MVP, multiple alternative paths for the same conditions, schedule-aware arrival predictions, precise walking distances, a schematic network visualization, and disruption impact analysis.

### Out of scope for the initial version

Web or mobile clients, user accounts, payments, a complex backend, machine learning, and turn-by-turn street navigation. Walking and driving routes are shown as an overview only: a line on the map with its distance and time.

## Collaboration

Work will proceed through issues, feature branches, implementation and tests, pull requests, code review, and merges. Each teammate should lead a complete use case and contribute meaningful code, while reviewing and integrating work with the rest of the team. Shared expectations are recorded in [TeamContract.md](TeamContract.md).

## Verification

```sh
mvn test
python3 -m unittest discover -s scripts -p 'test_*.py'
```

The Java tests cover sign-in, the Toronto fallback, map gestures, the drawn map and its names, station search, journeys on the map, walking and driving routes, the light and dark appearances, location updates, and location being denied. Network services are replaced by loopback fixtures and the system location helper by a stand-in process. The system's own location prompt and settings depend on the device.

## Course references

- [CSC207 project overview](https://q.utoronto.ca/courses/444184/pages/project-overview)
- [CSC207 project expectations](https://q.utoronto.ca/courses/444184/pages/project-expectations)
- [Developing project user stories](https://q.utoronto.ca/courses/444184/pages/developing-project-user-stories)

This specification should be updated as the team confirms ownership, validates data sources, and completes functionality.
