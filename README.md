# penTex

Write maths by hand. penTex reads the ink with the team's own handwriting-recognition network, then calculates it, graphs it, and collects the results into a PDF. It is a Java Swing desktop application built for CSC207 (Software Design), Fall 2026.

> **Name note.** The project was renamed from *Math Lab* to *penTex* on 2026-11-18 (commit `26ab3f7`). The window title (`Math Lab`), the user-data folder (`~/.mathlab`) and the `LISCENCE` file still use the old name.

**Design at a glance** (details in [Clean Architecture, SOLID and Design Patterns](#clean-architecture-solid-and-design-patterns)):
- **Clean Architecture.** Each feature is split into entities, use-case interactors with input and output boundaries, controllers, presenters with view models, and gateways. Concrete classes are wired in one composition root (`app`). An import scan confirms that no entity or use-case package depends on Swing, the views, the adapters or the data-access code.
- **SOLID.** Interactors depend only on interfaces they own. New behaviour is added by new classes rather than edits: the integral route was placed in front of the evaluator, canvas tools are pluggable, and undo steps are commands. One small boundary per popup check.
- **Design patterns.** Observer, Strategy, Factory, Builder, Adapter and Facade, plus Command, Memento, Visitor, Decorator and Interpreter. Each one is tied to specific classes below.

---

## Team Information

**Project name:** penTex · **Team:** CSC207 Group 27

### Team Members

| Member | Git author names used in this repository |
|---|---|
| Yuanmo (Frank) Zha | `Frank`, `Frankie`, `Ymo Zag`, `Frank Zha` (GitHub `ZzzymFr`, repository owner) |
| Haoxiang Zhao | `Haoxiang Zhao`, `Mjff778` |
| Haoyu (RAY) Wang | `RAY`, `Mengwanzhouoffical` |
| Bojun (Eric) Yang | `Eric-Yang-33213`, `Phantom` |

These four match the signature list in [TeamContract.md](TeamContract.md). [Team Contributions](#team-contributions) explains how each Git identity was matched to a member.

---

## Project Description

### Domain

**Education — mathematics.**

penTex is a single-window desktop app for students who would rather write maths than type it. The window is one large canvas. A student writes a formula with a mouse, stylus or tablet. When they pause, the handwriting is read as LaTeX and a small popup offers only the actions that make sense for that formula:

- **Calculate**: evaluates, solves or differentiates the formula and writes the typeset answer beside the ink.
- **Graph**: opens a live graph card for curves, surfaces or implicit equations.
- **Phase Portrait**: draws the slope field or phase plane of a supported differential equation.
- **Recognize**: keeps the formula in History without calculating it (for a definition such as $`f(x)=x^2`$, it defines the function).

Calculations and graphs are saved to a local **History** panel. Canvas content and History items can be dragged into the built-in **PDF** editor. The editor typesets text and formulas with a bundled pdfTeX and exports PDF files. Canvases and PDF documents can be saved and reopened.

**Specification (noun/verb analysis).** A *student* draws *strokes* made of *ink points* on a *canvas*. Strokes are grouped into *formulas*, and each formula is *recognized* as a LaTeX string. A formula is *parsed* into an expression tree and *calculated* in a *context*: it is evaluated to a *value*, solved as an equation or inequality in one unknown, differentiated, or stored as a *user-defined function*. A standalone *integral* is sent to an external service for its antiderivative. The *answer* is placed next to the formula. A formula can also be *graphed* as a *plot* in a *viewport*, or, if it is a *differential equation*, drawn as a *phase plot*. Results become *history entries* that persist between sessions. History entries and canvas selections become *materials* that the student places on the pages of a *PDF document* and exports. A whole canvas can be saved under a name as a *canvas state*.

### What the calculator handles

The calculator is a local LaTeX parser and evaluator (`entity`, `entity.node`, `entity.value`). It covers:

- arithmetic, fractions, powers, roots, trig, inverse trig and hyperbolic functions, logs and `exp`
- $`\pm`$ (each sign combination is evaluated, up to 4 $`\pm`$ signs)
- user-defined functions (`f(x)=…`)
- derivatives: numeric at a point, and symbolic $`\frac{d}{dx}`$
- limits, sums and products
- equations and inequalities in one unknown
- vectors, sets, and logic (∧, ∨, ¬, ⇒, ∀, ∃)

Standalone integrals ($`\int f(x)\,dx`$ or $`\int_a^b f(x)\,dx`$ with finite bounds) use the Newton API (see [API Usage](#api-usage)).

---

## User Stories

These stories and their leads come from the team's specification, last revised in the README at commit `1e66923` (2026-11-20). The **Status** lines are this audit's check of the current code.

### User Story 1 — Handwriting recognition (lead: Yuanmo Zha)
As a student, I want to write mathematical expressions on a digital drawing canvas, or upload a photo of handwritten mathematics, and have the system recognize them, so that I can enter maths naturally without typing notation.
**Status:** canvas input is implemented. **Photo upload is not implemented**: no UI entry point exists.

### User Story 2 — Mathematical calculation (lead: Haoxiang Zhao)
As a student, I want to request calculations for my handwritten mathematical expressions, so that I can obtain solutions and answers to my problems.
**Status:** implemented for the grammar above. Integrals go through the Newton API.

### User Story 3 — Result display on canvas (lead: Haoxiang Zhao)
As a student, I want calculated results displayed on the canvas near the original expressions, so that I can review answers in the context of my handwritten work.
**Status:** implemented.

### User Story 4 — Function graphing (lead: Haoyu Wang)
As a student, I want to enter a function such as $`y = x^2 + 1`$ and see its graph, so that I can understand how the function behaves.
**Status:** implemented with local Java rendering. Explicit curves, $`z = f(x,y)`$ surfaces, implicit 2-D and 3-D equations, and phase portraits of ODEs are supported. The early plans for Desmos and the earlier QuickChart renderer are no longer in the code.

### User Story 5 — Export to LaTeX PDF (lead: Bojun (Eric) Yang)
As a student, I want to convert my expressions into properly formatted LaTeX and export them as a PDF, so that I can include clean mathematics in my notes or assignments.
**Status:** implemented. Formulas in the editor are typeset by a bundled pdfTeX (JLaTeXMath is the fallback), and export uses Apache PDFBox.

### User Story 6 — Calculation history and local persistence (lead: Bojun (Eric) Yang)
As a student, I want my recognized expressions, answers and graphs saved locally in a History panel, so that I can reuse earlier work in future sessions and drag it into my PDF documents.
**Status:** implemented. History, named canvases and editable PDF documents are stored under `~/.mathlab`. User-defined functions are kept **in memory only** and are lost when the app closes.

---

## Use Cases

Each use case follows the course template. The actor is always the student, and the precondition common to all of them is that the penTex window is open.

### Use Case 1 — Recognize a handwritten formula (US1, MVP)

**Precondition:** the model loaded at startup (`src/main/java/model/checkpoints/model_ops.pt`).

**Main flow**
1. The student writes a formula, e.g. `2+3=`, and lifts the pen.
2. After 500 ms without input (`AnswerCanvasPage.POPUP_DELAY_MILLIS`), the page groups the nearby strokes into a formula and renders them to an image at a fixed scale.
3. On a background thread, `AnswerWorker` calls `CaptureReader.read` → `SharedCanvas.recognizeFormula` → `FormulaRecognizer.recognize`. The production implementation `VitalMiniFormulaRecognizer` preprocesses the image (`FormulaImagePreprocessor`, `CropScale`) and runs `vital_mini.generate(image, 3)` (beam search, width 3).
4. Back on the Swing thread, the popup shows the typeset LaTeX and the actions that the check use cases allow (Calculate, Graph, Phase Portrait, Recognize).

**Alternative flows**
- *Lasso or rectangle selection:* the selected ink is recognized instead of the automatic group, and the popup shows all four action slots.
- *Lost trailing "=":* if the ink ends in an equals sign the model did not read, `CaptureReader` reads the ink again without it and puts the "=" back.
- *Edited formula:* if the ink changes while recognition runs, the stale result is dropped (formula revision check).
- *Nothing readable:* no popup is shown, or a notice explains the problem.

**Design note:** recognition has no use-case interactor. The view calls the `FormulaRecognizer` port, which lives in `interface_adapter.recognize`, directly.

### Use Case 2 — Calculate a formula (US2, MVP)

**Precondition:** a recognized formula for which `CalculateCheckInteractor` allows Calculate.

**Main flow**
1. The student clicks **Calculate**.
2. `AnswerWorker` calls `EvaluateController.execute(latex)`. That reaches `IntegralRouter.execute`, which passes non-integrals on to `EvaluateInteractor.execute`.
3. The interactor tokenizes the formula (`MathLexer`) and parses it into a `Node` tree (`MathParser`), using the functions in `FunctionDataAccessInterface`. Then:
   - with no unknowns, it evaluates the tree in a `Context` once per $`\pm`$ combination;
   - with one unknown in an equation or inequality, `ConditionAnswerer` finds the solutions or intervals;
   - with $`\frac{d}{dx}`$ and a free variable, `SymbolicDerivative` writes out the derivative.
4. `EvaluatePresenter` formats the output data into `MathLabViewModel`, and Use Case 3 displays it.

**Alternative flows**
- *Definition* ($`f(x)=x^2`$): `FunctionDefiner` validates it and saves a `UserFunction` through `InMemoryFunctionDataAccessObject`. Later formulas such as $`f(3)=`$ can use it in the same session.
- *Standalone integral*: `IntegralRouter` sends it to `IntegrateInteractor` instead. The Newton API returns the antiderivative $`F`$; for finite bounds, `DefiniteIntegral.value` computes $`F(b) - F(a)`$ locally. `IntegratePresenter` publishes to the same view model.
- *Invalid input* (empty, nothing left of "=", several unknowns, …): an "invalid" result with a specific reason.
- *Cannot calculate* (too large, too much work, more than 4 $`\pm`$ signs, offline integral service, …): an "uncalculable" result with a reason.

### Use Case 3 — Show the result on the canvas (US3, MVP)

**Precondition:** Use Case 2 produced a result for a formula still on the canvas.

**Main flow**
1. `AnswerWorker` observes the `RESULT` property of `MathLabViewModel` and hands the outcome to the Swing thread.
2. `AnswerCanvasPage.deliver` checks that the formula is unchanged and calls `DrawingCanvas.showTypesetAnswer`.
3. `AnswerPlacer.placeTypeset` sizes the answer to the handwriting and positions it: after the "=" for `2+3=`, below the formula for equations and inequalities, otherwise to the right. `TexAnswer` typesets it with JLaTeXMath, using the bundled Kalam font for Latin letters.
4. The answer is attached to the formula (`CanvasAnswer`) and moves with it. The formula and its result are published to History and the PDF library.

**Alternative flows**
- *Answer below would overlap other ink:* it is placed to the right instead.
- *Formula changed since calculating:* the stale answer is discarded.
- *Error result:* an error card explains why, and the formula is still published to History and the PDF library without an answer.
- *Erasing or editing the formula's ink* invalidates its old answer.

### Use Case 4 — Graph a function (US4, MVP)

**Precondition:** a recognized formula for which `GraphCheckInteractor.canGraph` is true.

**Main flow**
1. The student clicks **Graph**.
2. A new `GraphSession` is created for this card (`GraphModule.newGraphSession`), and `GraphController.execute` calls `GraphFunctionInteractor.execute`.
3. The interactor validates the ranges and tries, in order: a curve $`y=f(x)`$, a surface $`z=f(x,y)`$, an implicit `x y z` equation, then an implicit `x y` equation. It builds a `CurvePlot`, `SurfacePlot`, `ImplicitPlot` (surface nets) or `ImplicitCurvePlot` (contour tracing), saves it in the session, and publishes it through `GraphPresenter`.
4. A live `GraphCard` appears on the canvas. The student can pan, zoom, rotate a 3-D view, trace the curve under the cursor, type axis ranges or look up coordinates (`ExploreGraphInteractor`).

**Alternative flows**
- *Add a layer:* dragging another compatible formula onto a card adds it. Curves combine with curves and surfaces with surfaces. Mixing 2-D with 3-D, or overlaying implicit equations, is rejected with a message.
- *Invalid range or nothing to draw:* the card shows the reason.
- *Several cards:* each card has its own session, so many graphs stay live at once.

### Use Case 4b — Draw a phase portrait (US4)

**Precondition:** the recognized formula is a supported ODE: $`y' = f(x,y)`$ (slope field), $`y'' = f(y,y')`$, or a two-equation system $`x' = f(x,y)`$, $`y' = g(x,y)`$ (phase plane).

**Main flow**
1. The student clicks **Phase Portrait**.
2. `PhaseController` calls `PhasePortraitInteractor.execute`. It parses the equation (`DifferentialEquationParser`), builds a `PhasePlot` with an arrow field and equilibria, and publishes it through `PhasePresenter`.
3. Hovering traces a solution through the cursor (RK4, `SolutionTracer`), and clicking pins it (`ExplorePhaseInteractor`, at most 8 pinned solutions).

**Alternative flows**
- *Unsupported equation, bad range, or a field undefined everywhere in the window:* an error message is shown.
- *Reset* clears the pinned solutions.

### Use Case 5 — Build and export a PDF (US5, MVP)

**Precondition:** the **PDF** panel is open.

**Main flow**
1. The student adds materials to an A4 page by dragging them from the canvas, from History or from the Library, or writes body text directly.
2. `PdfEditorController` applies edits to the `PdfDocument` through `DocumentEditor`: placing, moving and resizing items, layering pictures relative to text, adding pages, and undo/redo. Body text supports LaTeX-style structures (sections, lists, theorem-like blocks), tables, figures and columns. Inline and display formulas are typeset by the bundled pdfTeX (`PdfTexTypesetter`).
3. **Preview** calls `PdfExportInteractor.preview`, which renders pages at 90 DPI through `PdfBoxOutputAdapter`.
4. **Export PDF** opens a file chooser, and `PdfExportInteractor.export` writes the file with `PdfExporter` (Apache PDFBox + `pdfbox-graphics2d`).

**Alternative flows**
- *Auto layout:* appends the current Library items below the existing content, adding pages as needed.
- *Edit a formula material:* the formula is recalculated with the same evaluator as Use Case 2 (`HistoryFormulaCalculator`), and `FormulaRevisionCoordinator` updates the Library, the pages and History together.
- *Save / Open PDF document:* the editable document is saved as `~/.mathlab/pdf-documents/*.mlpdf` (`PdfWorkspace`, `FilePdfDocumentRepository`). A recovery draft is autosaved.
- *No bundled pdfTeX for this OS:* formulas are drawn with JLaTeXMath. JLaTeXMath also covers a formula until its pdfTeX version is ready.
- *Export cancelled or I/O error:* the editor stays open, and an error is reported if one occurred.

### Use Case 6 — Browse and reuse History (US6, added after the MVP)

**Main flow**
1. Confirmed calculations, recognized formulas, graphs and captured ink are recorded by `HistoryInteractor` through `MathLabCollector`. `FileHistoryRepository` writes them to `~/.mathlab/history`, deduplicated by content.
2. The student opens **History**. `HistoryBoardPresenter.refresh` lists the entries newest first in `HistoryViewModel`.
3. The student drags an entry onto the canvas or into the PDF editor (`BoardWindow.droppedAt`).

**Alternative flows**
- *Delete one entry*, or *Clear All* after confirmation.
- *Same formula calculated again:* the existing entry is refreshed instead of duplicated, and a formula-only entry is upgraded to a calculation.

### Use Case 7 — Save and reopen a canvas (US6, added after the MVP)

**Main flow**
1. The student chooses **Save** (or the platform save shortcut). The first save asks for a name.
2. `CanvasWorkspaceDialogs` takes a `CanvasState` snapshot (strokes, formulas, answers, placed pictures and graphs, viewport), and `CanvasWorkspace.save` writes it through `FileCanvasRepository` to `~/.mathlab/canvases/<id>.mlcanvas`.
3. **Open** lists the saved canvases and restores the chosen one. At startup, the most recently modified canvas is restored automatically.

**Alternative flows**
- *Save As* creates a separate canvas. *New*, *rename* and *delete* (with confirmation) are also offered.
- *Unsaved changes* when opening another canvas or closing the window: the student is asked to save, discard or cancel.
- *Blank name:* rejected.

---

## Minimal Viable Product (MVP)

Leads as recorded by the team (README at `1e66923`):

| Team Member | MVP Use Case |
|-------------|--------------|
| Yuanmo (Frank) Zha | Use Case 1: Recognize a handwritten formula |
| Haoxiang Zhao | Use Case 2: Calculate a formula; Use Case 3: Show the result on the canvas |
| Haoyu (RAY) Wang | Use Case 4: Graph a function; Use Case 4b: Phase portrait |
| Bojun (Eric) Yang | Use Case 5: Build and export a PDF |

Added after the MVP (both implemented, led by Bojun (Eric) Yang): Use Case 6 (History) and Use Case 7 (save/open canvas).

How the Git history lines up with the course's definition of "lead" (interactor, controller, presenter and UI of the use case):

| Use case | Interactor / Controller / Presenter / UI | Main authors in Git |
|---|---|---|
| UC1 | No interactor. `FormulaRecognizer` port, `VitalMiniFormulaRecognizer` adapter, `model.*` inference | Model and inference: Frank. Adapter and pause trigger: Haoxiang. Port, first shared canvas and image capture: RAY. |
| UC2 | `EvaluateInteractor`, `EvaluateController`, `EvaluatePresenter`, popup checks | Haoxiang. Integral route (`IntegralRouter`, `IntegrateInteractor`, `IntegratePresenter`): RAY. |
| UC3 | `EvaluatePresenter`, `view.answer.*` | Haoxiang |
| UC4 / UC4b | `GraphFunctionInteractor`, `GraphController`, `GraphPresenter`, `GraphCard`; phase equivalents | RAY. The implicit `x y z` surfaces were committed under Haoxiang's identity; see the note under Team Contributions. |
| UC5 | `DocumentEditor`, `PdfExportInteractor`, `PdfEditorController`, `DocEditorPanel` | Eric. pdfTeX typesetting, structures, tables and columns: Frank (2026-12-01). |
| UC6 / UC7 | `HistoryInteractor`, `HistoryBoardPresenter`, `CanvasWorkspace`, `FileCanvasRepository` | Eric |

---

## Team Contributions

This section is based on `git log`, `git log --numstat`, file-creation history and a corrected `git blame` at commit `ed1120d` (2026-12-01). Line counts only show who last wrote the surviving lines. They do not measure effort, and design discussion, review and model training leave no author line.

### Identity mapping

- **Frank:** `Frank`, `Frankie` and `Ymo Zag` share one author email. `Frank Zha` is the GitHub account `ZzzymFr`, which owns the repository. The team's own README lists him as "Yuanmo (Frank) Zha".
- **Eric:** `Eric-Yang-33213` and `Phantom` share one university email.
- **RAY:** `RAY` and `Mengwanzhouoffical` are stated to be the same person in commit `df3947b`. The graph-lead assignment to Haoyu Wang matches their graphing commits, and the PRs merged from the `haoyuwang` branch contain only `RAY` commits.
- **Haoxiang:** `Mjff778` is Haoxiang Zhao's GitHub account. This was confirmed by Haoxiang; Git authorship alone does not show it.
- `Jonathan Calver` (3 commits) is the course template: the Maven skeleton and the contract template.

### Contribution matrix

| Contributor | Main components | Specific contributions | Evidence (commits) |
|---|---|---|---|
| **Yuanmo (Frank) Zha** | `src/neutral network/` (Python), `model.*`, `data_access.CropScale`, PDF TeX rendering | Wrote the handwriting model (`vital_mini`: CNN, two visual encoders, five decoders), its training and dataset pipeline (MathWriting, UniMER, HME100K) and the TorchScript export, and committed the trained checkpoints and training logs. Wrote the Java inference on DJL/PyTorch with beam search and KV-cached decoding, and the fitted crop-scale preprocessing (`CropScale`). Added startup logging. On 2026-12-01, added pdfTeX-based typesetting to the PDF editor (`PdfTexTypesetter`, `TexDocumentCodec`, structures, tables, figures, columns) and bundled `tex-engine/`. Merged many PRs. | `a64ef1e` `d3ad61d` `2c69e02` `deaa417` `bc8effc` `8e96695` |
| **Haoxiang Zhao** | `entity` (parser, nodes, values, calculus, symbolic), `use_case.evaluate`, `interface_adapter.evaluate`, `view.answer`, canvas recognition trigger | Created the first drawing canvas. Built the calculator: lexer, recursive-descent parser into a `Node` tree, `Context` with work budget, equation and inequality solving, limits, series, vectors, sets, logic, and symbolic differentiation with Visitor-based traversal. Wrote `EvaluateInteractor`, `EvaluatePresenter` and `FunctionDefiner`, plus the popup check use cases (Calculate, Definition, Question). Wrote answer placement and typesetting on the canvas (`FormulaBook`, `AnswerPlacer`, `TexAnswer`), pause-triggered recognition and the `VitalMiniFormulaRecognizer` adapter, and LaTeX persistence in saved canvases. | `bd6d2cc` `dccf3e8` `11ca340` `59d81f2` `1c1e167` `1162a0f` `0deca2c` `fbd3110` `01ca061` `d496556` `344d2df` |
| **Haoyu (RAY) Wang** | `use_case.graph_function`, `explore_graph`, `phase_portrait`, `explore_phase`, `use_case.integrate`, `data_access.newton`, `entity.graph`, `entity.phase`, `view.graph` | Built graphing from formula parsing to live Java2D/3-D cards with independent sessions, pan/zoom/trace, range controls, multi-function layers, implicit 2-D contours and coordinate lookups. Built phase portraits (ODE parser, arrow field, equilibria, RK4 traces). Built standalone integrals via the Newton API. Wrote the first shared canvas, stacked window, `FormulaRecognizer` port and image capture. On 2026-11-27, restructured the code for Clean Architecture/SOLID: split `DrawingCanvas` into `view.drawing`, added Command/Memento undo (`use_case.command`, `interface_adapter.canvas`), and split app wiring into `CalculationModule`/`GraphModule`. | `6c41590` `662ba4b` `b1d9cdf` `84b38d5` `051c7cb` `5fb495d` `09de531` `b884bc1` `2eb2042` `23167c6` `a2b4137` |
| **Bojun (Eric) Yang** | `pdf_editor` (domain, use case, adapter, data access, view), `history`, `workspace`, `view.board`, `view.glass` | Built the PDF studio: document model, editor, auto layout, PDFBox export and preview, flowing body text, selection/region capture into the Library, and PDFBox integration tests. Integrated the one-board window (canvas + History + PDF panels). Built persistent History and named canvas save/open, editable PDF document persistence, and graph integration across Canvas, History and PDF. Reworked the UI to the "Liquid Glass" look with animated panel transitions (2026-11-24 to 11-29), building on glass components RAY had started. | `fa558bc` `eb19cfe` `241d78d` `0bce770` `7424528` `19159fa` `ccb3c31` `374597f` `c983cc4` `0fdf369` |

### Size of surviving code (corrected blame, Java only)

| Contributor | `src/main/java` lines | `src/test/java` lines | Non-merge commits |
|---|---:|---:|---:|
| Haoyu (RAY) Wang | 20,228 (30.4%) | 6,138 (19.6%) | 43 |
| Bojun (Eric) Yang | 19,764 (29.7%) | 10,810 (34.5%) | 61 |
| Haoxiang Zhao | 18,849 (28.3%) | 11,095 (35.4%) | 251 |
| Yuanmo (Frank) Zha | 7,750 (11.6%) | 3,307 (10.5%) | 44 |

Frank also wrote all 6,051 surviving lines of the Python training code (34 files) and committed the model checkpoints.

How these numbers were produced, and what they hide:
- **Snapshot commit removed.** Frank's commit `5104c35` re-added about 35k lines that teammates had already written. Plain `git blame` credits those lines to Frank, so the blame was run with `-S` and `5104c35` dropped as a parent of merge `6b20e1d`, plus `-w -M -C` (ignore whitespace, detect moved and copied lines).
- **Reverted pair skipped.** RAY's refactor was committed, reverted and reapplied (`10eea42`, `c5fa9e7`, `a2b4137`). The commit-level line totals skip the first two.
- **Reorganized code.** Large integration and refactor commits (`241d78d` by Eric with 3,717 surviving lines, `a2b4137` by RAY with 4,233) reorganize existing code. Some of their lines started as other members' code that blame cannot follow.
- **3-D implicit surfaces.** Nine commits from 2026-11-19 to 2026-11-23 (`1ce48b5` … `8698e2d`) add implicit `x y z` surfaces (`ImplicitSurfaceReader`, `SurfaceNets`, `SurfaceMesh`, `AutoBox`, `ImplicitPlot` and hooks). They were made under Haoxiang's Git identity, but the team reports this as Haoyu (RAY) Wang's work. Moving them (667 main and 358 test lines) would give Haoxiang 18,182 / 10,737 and RAY 20,895 / 6,496.
- **Commit counts reflect style.** Haoxiang's 251 commits are mostly small, single-purpose changes. The counts include the `Mjff778` account.

---

## Entities

Core domain objects (no Swing or file dependencies). Fields are the actual instance variables in the code.

**`Stroke` / `InkPoint`** (`entity`): handwriting
- `Stroke`: `points: List<InkPoint>`; `addPoint(InkPoint)`, `getPoints()`, `isEmpty()`
- `InkPoint`: `x: int`, `y: int`, `timeMillis: long`; getters

**`Node`** (`entity.node`): abstract expression tree produced by `MathParser`
- Subclasses (15): `NumberNode`, `VariableNode`, `BinaryNode` (`op`, `left`, `right`), `UnaryNode`, `CallNode`, `FunctionNode`, `DerivativeNode`, `LimitNode`, `SeriesNode` (`isProduct`, `variable`, `lower`, `upper`, `body`), `RelationNode` (`operands`, `operators`), `QuantifierNode`, `PlusMinusNode`, `SetLiteralNode`, `VectorNode`, `LiteralNode`
- `evaluate(Context): Value`, `accept(NodeVisitor<R>)`, `collectFreeVariables(Set<String>)`, `isCondition()`, `containsDerivative()`, `canBeInfinite(Context)`, `isApproximate(Context)`

**`Value`** (`entity.value`): result of evaluation
- `NumberValue` (`value: double`), `VectorValue` (`components: List<Double>`), `BooleanValue` (`value: boolean`), `FiniteSetValue` (`elements: List<Double>`), `NumberSetValue` (`kind`, `dimension`)
- `accept(ValueVisitor<R>)`

**`Context`** (`entity`): evaluation environment
- `functions: Map<String, UserFunction>`, `variables`, `signMask: int` (which $`\pm`$ branch), `depth: int`, `budget` (max 3,000,000 steps), `derivative: PointDerivative`
- `withVariable(name, value)`, `withSigns(mask)`, `forFunctionBody()`, `getVariable(name)`, `getFunction(name)`, `spendStep()`

**`UserFunction`** (`entity`): a definition such as $`f(x)=x^2`$
- `name: String`, `parameters: List<String>`, `body: Node`, `bodyText: String`; getters

**`Integral`** (`entity.integral`)
- `integrand: List<String>`, `variable: String`, `lower`, `upper: List<String>`; `isDefinite()`, getters

**`Viewport` and `Plot`** (`entity.graph`): what a graph shows
- `Viewport`: `xMin`, `xMax`, `yMin`, `yMax: double`; `panned(dx, dy)`, `zoomed(cx, cy, factor)`, `width()`, `height()`, `containsX/Y`
- `Plot` interface, implemented by `CurvePlot` (`functions: List<MathFunction>`, `viewport`, `home`, cached `curves` and `keyPoints`; `trace(x, y, snapX)`, `lookingAt(Viewport)`, `accept(PlotVisitor<T>)`), `SurfacePlot`, `ImplicitPlot` and `ImplicitCurvePlot`
- `MathFunction`: `latex: String`, `rule: DoubleUnaryOperator`; `evaluate(x)`

**`DifferentialEquation` / `PhasePlot`** (`entity.phase`)
- `DifferentialEquation`: `latex`, `kind` (`SLOPE_FIELD` or `PHASE_PLANE`), `horizontalName`, `verticalName`, `dh`, `dv: DoubleBinaryOperator`; `dh(h, v)`, `dv(h, v)`
- `PhasePlot`: `equation`, `viewport`, `home`, `seeds` (pinned solutions), cached `arrows`, `equilibria` and `solutions`; `withSolutionToggled(...)`, `withoutSolutions()`, `lookup(LookupQuery)`, `trace(...)`

**`HistoryEntry`** (`history.domain`, immutable record)
- `id`, `kind` (`FORMULA`, `CALCULATION`, `GRAPH` or `INK`), `title`, `formula`, `result`, `png`, `imageWidth`, `imageHeight`, `createdAt: Instant`, `graphDefinition`
- `contentKey()` (deduplication), `revisitedAt(Instant)`. The constructor validates kinds, sizes and the PNG signature.

**`CanvasState` / `SavedCanvas`** (`workspace.domain`, records)
- `CanvasState`: `ink: List<Ink>` (points, colour, width), `formulas: List<Formula>` (stroke indices, answer, LaTeX, position), `assets: List<Asset>` (pictures and graph snapshots), `zoom`, `offsetX`, `offsetY`
- `SavedCanvas`: `id`, `name`, `modifiedAt`, `state`

**`PdfDocument` / `PdfMaterial`** (`pdf_editor.domain`)
- `PdfDocument`: `pages: List<List<Placement>>`, `bodies: List<List<NoteSpan>>` (styled body text per A4 page); `addPage()`, `removePage(i)`, `add(page, Placement)`, `remove(page, id)`, `find(page, id)`, `replace(page, Placement)`, `copy()`
- `PdfMaterial`: `id`, `title`, `formula`, `result`, `imagePng`, `imageWidth`, `imageHeight`, `graphDefinition`; `revised(formula, result)`, `withGraphSnapshot(...)`, `isGraph()`, `isInteractiveGraph()`

---

## API Usage

**API Name:** Newton API: a free micro-service for symbolic maths, no API key needed.

**Documentation:** https://github.com/aunyks/newton-api (the README documents the older `newton.now.sh` host; the app calls the same `/api/v2/integrate` route on `newton.vercel.app`)

**How it is used in the program:**
- Only standalone integrals use it. `IntegralRouter` sends formulas matching `IntegralParser.isIntegral` to `IntegrateInteractor`. All other calculations are local.
- `NewtonAntiderivativeGateway` (implements the `AntiderivativeGateway` port) converts the integrand to Newton syntax (`NewtonQueryWriter`). Newton always integrates in `x`, so the variable is swapped in and back out. The gateway then sends `GET https://newton.vercel.app/api/v2/integrate/<url-encoded expression>` through `JdkNewtonHttp` (Java `HttpClient`, 5 s connect and 15 s request timeout), reads the JSON `result` field, and converts it back to LaTeX (`NewtonResultReader`).
- For definite integrals, only the antiderivative comes from Newton. Bounds are checked first, and $`F(b) - F(a)`$ is computed locally by the team's own evaluator (`DefiniteIntegral`).
- Failures are mapped to user-facing reasons (`IntegralFailure`: offline, no answer, improper bounds, undefined).

**Successfully called:** yes, by this audit on 2026-12-06. `curl https://newton.vercel.app/api/v2/integrate/x%5E2` returned HTTP 200, and its `result` field was `1/3 x^3`. The project's Java gateway, run against the compiled classes, returned `\frac{1}{3} x^{3}` for `\int x^{2}dx` and `-\cos(t)` for `\int\sin(t)dt`, that is, $`\int x^{2}\,dx = \frac{1}{3}x^{3}`$ and $`\int \sin t\,dt = -\cos t`$ (the presenter appends $`+\,C`$ for display). The unit tests (`NewtonAntiderivativeGatewayTest`, `IntegrateInteractorTest`) use a fake HTTP client and do not call the network.

**Other external services and libraries**
- **Graphs need no web API.** They are computed and drawn locally.
- **[DJL](https://docs.djl.ai/) + PyTorch engine** (`ai.djl:api`, `ai.djl.pytorch:pytorch-engine` 0.39.0) runs the TorchScript model. The pom has no bundled native library, so DJL downloads the PyTorch native runtime into `~/.djl.ai` on first launch. On the audit machine this cache holds PyTorch 2.7.1 (CPU, macOS arm64). `InferenceDevice` uses CUDA if available, then Apple MPS, then the CPU.
- **[Apache PDFBox](https://pdfbox.apache.org/) 2.0.30** and **[pdfbox-graphics2d](https://github.com/rototor/pdfbox-graphics2d) 0.47** for PDF export and preview.
- **[JLaTeXMath](https://github.com/opencollab/jlatexmath) 1.0.7** for typeset answers on the canvas, and as the fallback for PDF formulas.
- **pdfTeX** (TeX Live subset in `tex-engine/`, macOS and Windows binaries) is run as a separate process to typeset PDF formulas.
- **Hugging Face Hub** is used only by the offline Python script `src/neutral network/data.py` to download training datasets. The app never calls it.

---

## Clean Architecture, SOLID and Design Patterns

### Layers

| Layer | Packages | What lives there |
|---|---|---|
| Entities | `entity.*`, `history.domain`, `workspace.domain`, `pdf_editor.domain` | The calculator (`MathLexer`, `MathParser`, `Node`, `Value`, `Context`), `Integral`, plots (`Plot`, `Viewport`), phase portraits (`DifferentialEquation`, `PhasePlot`), and records such as `HistoryEntry`, `CanvasState` and `PdfDocument`. No I/O, no Swing. |
| Use cases | `use_case.*`, `history.use_case`, `workspace.use_case`, `pdf_editor.use_case` | Interactors with their `*InputBoundary` / `*OutputBoundary` / `*InputData` / `*OutputData` types, and the gateway and data-access **interfaces** they need. |
| Interface adapters | `interface_adapter.*`, `history.adapter`, `pdf_editor.adapter` | Controllers, presenters, view models (`MathLabViewModel`, `GraphViewModel`, `PhaseViewModel`, `HistoryViewModel`), canvas commands, and the `UiThread` and `FormulaRecognizer` ports. |
| Frameworks and drivers | `view.*`, `pdf_editor.view`, `pdf_editor.rendering`, `data_access.*`, `history.data_access`, `workspace.data_access`, `pdf_editor.data_access`, `model.*` | Swing, DJL/PyTorch, the Newton HTTP client, files, PDFBox and pdfTeX. |
| Composition root | `app` | `Main`, `StackedAppBuilder`, `CalculationModule`, `GraphModule`, `PdfStudioLauncher`: the only place that creates concrete classes and connects them. |

### How each use case crosses the boundaries

| Use case | Controller | Input boundary → interactor | Output boundary → presenter → view model | Data-access / gateway interface → implementation |
|---|---|---|---|---|
| Calculate (UC2) | `EvaluateController` | `EvaluateInputBoundary` → `IntegralRouter` → `EvaluateInteractor` | `EvaluateOutputBoundary` → `EvaluatePresenter` → `MathLabViewModel` | `FunctionDataAccessInterface` → `InMemoryFunctionDataAccessObject` |
| Integrate (UC2) | same controller | `IntegrateInputBoundary` → `IntegrateInteractor` | `IntegrateOutputBoundary` → `IntegratePresenter` → `MathLabViewModel` | `AntiderivativeGateway` → `NewtonAntiderivativeGateway` (`NewtonHttp` → `JdkNewtonHttp`) |
| Graph (UC4) | `GraphController`, `GraphExploreController` | `GraphFunctionInputBoundary` → `GraphFunctionInteractor`; `ExploreGraphInputBoundary` → `ExploreGraphInteractor` | `GraphFunctionOutputBoundary` → `GraphPresenter` → `GraphViewModel` | `GraphSessionDataAccessInterface` → `InMemoryGraphSessionDataAccessObject` |
| Phase portrait (UC4b) | `PhaseController`, `PhaseExploreController` | `PhasePortraitInputBoundary` → `PhasePortraitInteractor`; `ExplorePhaseInputBoundary` → `ExplorePhaseInteractor` | `PhasePortraitOutputBoundary` → `PhasePresenter` → `PhaseViewModel` | `PhaseSessionDataAccessInterface` → `InMemoryPhaseSessionDataAccessObject` |
| Popup checks | `CalculateCheckController`, `DefinitionCheckController`, `QuestionCheckController`, `GraphCheckController`, `PhaseCheckController` | one `*CheckInputBoundary` → `*CheckInteractor` each | return a `boolean` directly (no presenter) | — |
| History (UC6) | (board callbacks) | `HistoryInteractor` | `HistoryBoardPresenter` → `HistoryViewModel` | `HistoryRepository` → `FileHistoryRepository` |
| Save canvas (UC7) | `CanvasWorkspaceDialogs` | `CanvasWorkspaceBoundary` → `CanvasWorkspace` | — | `CanvasRepository` → `FileCanvasRepository` |
| PDF (UC5) | `PdfEditorController` | `DocumentEditor`, `AutoLayoutInteractor`, `PdfExportInteractor`, `PdfWorkspace` | — | `PdfExportGateway` + `PdfPreviewGateway` → `PdfBoxOutputAdapter`; `PdfDocumentRepository` → `FilePdfDocumentRepository` |

### Checking the dependency rule

Dependencies point inward only. This command lists every inner-layer file that imports an outer layer, and on `ed1120d` it prints nothing:

```bash
grep -rlE '^import (view|interface_adapter|data_access|app|javax\.swing|java\.awt)\.|^import (pdf_editor\.(view|rendering|adapter|data_access)|history\.(adapter|data_access)|workspace\.data_access)\.' src/main/java/entity src/main/java/use_case src/main/java/history/domain src/main/java/history/use_case src/main/java/workspace/domain src/main/java/workspace/use_case src/main/java/pdf_editor/domain src/main/java/pdf_editor/use_case
```

The interface-adapter packages (`interface_adapter`, `history.adapter`, `pdf_editor.adapter`) do not import `view` or `javax.swing` either. They reach the screen through ports: the `UiThread` interface is implemented by `view.SwingUiThread`, and `CanvasInkSource` is implemented by `DrawingCanvas`.

Because interactors only see interfaces, the tests replace the outer layers with test doubles:
- `EvaluateInteractorTest` uses a `FakePresenter`.
- `IntegrateInteractorTest` uses a lambda gateway and a `Spy` presenter, so no network call is made.
- `HistoryInteractorTest` uses a `Fake` repository.
- `NewtonAntiderivativeGatewayTest` uses a fake `NewtonHttp`.
- `VitalMiniFormulaRecognizerTest` injects a model reader instead of loading the weights.

### SOLID in the code

| Principle | Where it shows |
|---|---|
| **S**ingle responsibility | `EvaluateInteractor` only classifies the input. Definitions go to `FunctionDefiner`, conditions to `ConditionAnswerer`, and output mapping to `OutputDataMapper`. `InkModel` is plain ink data (its javadoc cites SRP). The 11-27 refactor split `DrawingCanvas` (2,610 → 1,437 lines) into `view.drawing` classes such as `CanvasDocument`, `CanvasPainter`, `CanvasInput`, `CanvasViewport`, `PenTool`, `EraserTool` and `SelectionTool`. `StackedAppBuilder` only connects parts; wiring details live in `CalculationModule`, `GraphModule`, `WindowShortcuts` and `WindowLifecycle`. |
| **O**pen/closed | Integrals were added by putting `IntegralRouter` in front of the evaluator and `IntegralCalculateCheck` in front of the Calculate check, without editing `EvaluateInteractor` or `CalculateCheckInteractor`. A new drawing tool is a new `CanvasTool`. A new undoable action is a new `Command`, with `CommandHistory` unchanged. A new operation over expression trees is a new `NodeVisitor`, for example `SymbolicDerivative`'s converter or `RationalityCheck`. |
| **L**iskov substitution | `IntegralRouter` and `EvaluateInteractor` both implement `EvaluateInputBoundary`, so `EvaluateController` cannot tell which one it holds. `NoiseFreeOutput` stands in for any `EvaluateOutputBoundary`. `CurvePlot`, `SurfacePlot`, `ImplicitPlot` and `ImplicitCurvePlot` are all handled as `Plot`. |
| **I**nterface segregation | Each popup check has its own one-method boundary (`CalculateCheckInputBoundary.canCalculate`, `GraphCheckInputBoundary`, …). `PdfExportInteractor` depends on separate `PdfExportGateway` and `PdfPreviewGateway` interfaces, even though one adapter implements both. `NewtonHttp` has a single `get(URI)`. |
| **D**ependency inversion | Interactors own the interfaces they depend on (`FunctionDataAccessInterface`, `AntiderivativeGateway`, `HistoryRepository`, `CanvasRepository`, `PdfDocumentRepository`), and the outer layers implement them. The canvas depends on the `FormulaRecognizer` port, and `Main` injects `VitalMiniFormulaRecognizer`. Presenters and collectors use the `UiThread` port instead of Swing. `PdfStudioLauncher` receives all its collaborators through its constructor. |

### Design patterns

Patterns from the course:

| Pattern | Classes | What it does here |
|---|---|---|
| **Observer** | `MathLabViewModel`, `GraphViewModel`, `PhaseViewModel`, `HistoryViewModel` (`PropertyChangeSupport`); `HistoryInteractor.onChange`; `DrawingCanvas` ink, graph and formula listeners | Presenters update view models, and `AnswerWorker`, `GraphCard` and `HistoryPanel` redraw when notified. Canvas edits notify the save-state indicator and PDF studio. |
| **Strategy** | `CanvasTool` → `PenTool`, `EraserTool`, `SelectionTool`; `TexTypesetter` → `PdfTexTypesetter` or `TexTypesetter.NONE` | The canvas forwards each mouse gesture to the active tool (the interface's javadoc names the pattern). `InlineFormula.useTex` swaps PDF formula typesetting between pdfTeX and JLaTeXMath. |
| **Factory** | `GraphModule.newGraphSession`, `GraphModule.phaseSessions` (`Supplier<GraphSession>` / `Supplier<PhaseSession>`); `PdfStudioLauncher.create`; `IntegrateOutputData.indefinite` / `definite` | Each graph or phase card gets a freshly built controller → interactor → presenter → view-model set, so cards never share state. |
| **Builder** | `StackedAppBuilder` | `new StackedAppBuilder().setFormulaRecognizer(...).build()` assembles the whole window. |
| **Adapter** | `VitalMiniFormulaRecognizer`, `NewtonAntiderivativeGateway` + `JdkNewtonHttp`, `PdfBoxOutputAdapter`, `SwingUiThread`, `DrawingCanvasSnapshotAdapter` | Each wraps a library or framework (DJL model, Newton REST API, PDFBox, the Swing event thread, the canvas) behind an interface the inner layers own. |
| **Facade** | `PdfStudioLauncher` (implements `Us4InputBoundary`), `SharedCanvas` | `PdfStudioLauncher` is the board's single entry point to the PDF studio (material store, collector, editor controller, History). `SharedCanvas` gives pages a small capture / recognize / show-answer / show-graph API over `DrawingCanvas`. |

Further patterns:

| Pattern | Classes | What it does here |
|---|---|---|
| **Command** | `use_case.command.Command`, `CommandHistory` (invoker, 100 steps); `DrawStrokeCommand`, `EraseCommand`, `ClearCanvasCommand`, `SelectionEditCommand`, `PictureEditCommand`, `ZoomCommand`, `ResetViewCommand` | Every canvas change is a command, which gives undo/redo. |
| **Memento** | `CanvasMemento`, `CanvasMementoOriginator` (implemented inside `DrawingCanvas`) | Edit commands keep an opaque snapshot of the canvas content to restore on undo. |
| **Visitor** | `NodeVisitor` (`SymbolicDerivative` converter, `RationalityCheck`, `WrittenElements`, `NoiseScale`), `ValueVisitor` (`ValueRounder`, `ApproximateDigits`, `NoiseFilter`, `OutputDataMapper`), `PlotVisitor` (`PlotLookup`, `PlotPublisher`) | Operations on expression trees, values and plots are added without changing those class hierarchies. |
| **Decorator** | `NoiseFreeOutput` (wraps an `EvaluateOutputBoundary`), `IntegralCalculateCheck` (wraps a `CalculateCheckInputBoundary`), `IntegralRouter` (wraps an `EvaluateInputBoundary`) | Each implements the same interface as the object it wraps and adds one behaviour: noise filtering, integral detection, or integral routing. |
| **Interpreter / Composite** | `Node` and its 15 subclasses, `Context` | The parsed expression is a tree of nodes. Each node evaluates itself in a `Context` (variables, user functions, $`\pm`$ branch, step budget). |

### Known deviations

- Handwriting recognition (UC1) has no interactor: the view calls the `FormulaRecognizer` port directly.
- The popup checks return a `boolean` straight to the view instead of going through a presenter.
- Some adapters hold UI state. For example, `PdfEditorController` keeps the page selection.
- Several Swing classes are still large: `DrawingCanvas` (1,437 lines), `BoardWindow` (958) and `AnswerCanvasPage` (859).

---

## Design Diagrams

Diagrams are written in Mermaid so that GitHub renders them. The course recommends PlantUML, but no PlantUML sources exist in this repository. Each diagram shows only the classes involved in one use case.

### Architecture overview

```mermaid
flowchart TB
    App["app.Main → StackedAppBuilder<br/>(composition root: CalculationModule, GraphModule, PdfStudioLauncher)"]
    subgraph FD["Frameworks and drivers"]
        View["view.* — Swing UI<br/>BoardWindow, DrawingCanvas, AnswerCanvasPage,<br/>GraphCard, HistoryPanel, DocEditorPanel"]
        DA["data access<br/>VitalMiniFormulaRecognizer, NewtonAntiderivativeGateway,<br/>InMemory*DataAccessObject, FileHistoryRepository,<br/>FileCanvasRepository, PdfBoxOutputAdapter, PdfTexTypesetter"]
        Model["model.* — vital_mini on DJL / PyTorch"]
    end
    subgraph IA["Interface adapters"]
        Ctl["Controllers<br/>EvaluateController, GraphController,<br/>PhaseController, PdfEditorController"]
        Pres["Presenters → ViewModels<br/>EvaluatePresenter, IntegratePresenter, GraphPresenter,<br/>PhasePresenter, HistoryBoardPresenter"]
    end
    subgraph UCL["Use cases"]
        UC["EvaluateInteractor, IntegralRouter, IntegrateInteractor,<br/>GraphFunctionInteractor, ExploreGraphInteractor,<br/>PhasePortraitInteractor, HistoryInteractor,<br/>CanvasWorkspace, DocumentEditor, PdfExportInteractor"]
    end
    subgraph ENT["Entities"]
        E["MathParser, Node, Value, Context, UserFunction, Integral,<br/>Plot, PhasePlot, HistoryEntry, CanvasState, PdfDocument"]
    end
    App --> View
    App --> DA
    View --> Ctl --> UC --> E
    UC -->|output boundary| Pres --> View
    DA -.->|implements gateway / port| UC
    DA --> Model
```

### UML class diagram — Calculate (Use Cases 2, 2-integral and 3)

```mermaid
classDiagram
    direction LR
    class EvaluateInputBoundary
    <<interface>> EvaluateInputBoundary
    class IntegrateInputBoundary
    <<interface>> IntegrateInputBoundary
    class FunctionDataAccessInterface
    <<interface>> FunctionDataAccessInterface
    class EvaluateOutputBoundary
    <<interface>> EvaluateOutputBoundary
    class IntegrateOutputBoundary
    <<interface>> IntegrateOutputBoundary
    class AntiderivativeGateway
    <<interface>> AntiderivativeGateway
    class NewtonHttp
    <<interface>> NewtonHttp
    class Node
    <<abstract>> Node

    EvaluateController : +execute(String expression)
    EvaluateInputBoundary : +execute(EvaluateInputData)
    IntegralRouter : +execute(EvaluateInputData)
    EvaluateInteractor : +execute(EvaluateInputData)
    IntegrateInputBoundary : +execute(IntegrateInputData)
    IntegrateInteractor : +execute(IntegrateInputData)
    FunctionDataAccessInterface : +saveFunction(UserFunction)
    FunctionDataAccessInterface : +getAllFunctions()
    EvaluateOutputBoundary : +prepareValuesView(values)
    EvaluateOutputBoundary : +prepareSolutionsView(variable, solutions)
    EvaluateOutputBoundary : +prepareInvalidView(why)
    EvaluateOutputBoundary : +prepareUncalculableView(why)
    IntegrateOutputBoundary : +prepareSuccessView(data)
    IntegrateOutputBoundary : +prepareFailView(failure)
    AntiderivativeGateway : +find(Integral) Antiderivative
    NewtonHttp : +get(URI) Response
    MathLabViewModel : +firePropertyChanged(String)
    MathParser : +parse() Node
    Node : +evaluate(Context) Value

    AnswerWorker --> EvaluateController
    AnswerWorker ..> MathLabViewModel : observes
    EvaluateController --> EvaluateInputBoundary
    IntegralRouter ..|> EvaluateInputBoundary
    EvaluateInteractor ..|> EvaluateInputBoundary
    IntegralRouter --> IntegrateInputBoundary : integrals
    IntegralRouter --> EvaluateInputBoundary : everything else
    IntegrateInteractor ..|> IntegrateInputBoundary
    EvaluateInteractor --> FunctionDataAccessInterface
    InMemoryFunctionDataAccessObject ..|> FunctionDataAccessInterface
    EvaluateInteractor --> EvaluateOutputBoundary
    EvaluatePresenter ..|> EvaluateOutputBoundary
    EvaluateInteractor ..> MathParser
    MathParser ..> Node
    IntegrateInteractor --> AntiderivativeGateway
    IntegrateInteractor --> IntegrateOutputBoundary
    IntegratePresenter ..|> IntegrateOutputBoundary
    NewtonAntiderivativeGateway ..|> AntiderivativeGateway
    NewtonAntiderivativeGateway --> NewtonHttp
    JdkNewtonHttp ..|> NewtonHttp
    EvaluatePresenter --> MathLabViewModel
    IntegratePresenter --> MathLabViewModel
```

### UML class diagram — Graph (Use Case 4)

```mermaid
classDiagram
    direction LR
    class GraphFunctionInputBoundary
    <<interface>> GraphFunctionInputBoundary
    class ExploreGraphInputBoundary
    <<interface>> ExploreGraphInputBoundary
    class GraphSessionDataAccessInterface
    <<interface>> GraphSessionDataAccessInterface
    class GraphFunctionOutputBoundary
    <<interface>> GraphFunctionOutputBoundary
    class Plot
    <<interface>> Plot

    GraphController : +execute(String latex)
    GraphFunctionInteractor : +execute(GraphFunctionInputData)
    GraphSessionDataAccessInterface : +save(Plot)
    GraphSessionDataAccessInterface : +current() Plot
    GraphFunctionOutputBoundary : +prepareFailView(String)
    Plot : +accept(PlotVisitor)

    GraphSession --> GraphController
    GraphSession --> GraphExploreController
    GraphSession --> GraphViewModel
    GraphController --> GraphFunctionInputBoundary
    GraphFunctionInteractor ..|> GraphFunctionInputBoundary
    GraphExploreController --> ExploreGraphInputBoundary
    ExploreGraphInteractor ..|> ExploreGraphInputBoundary
    GraphFunctionInteractor --> LatexFunctionParser
    GraphFunctionInteractor --> GraphSessionDataAccessInterface
    ExploreGraphInteractor --> GraphSessionDataAccessInterface
    InMemoryGraphSessionDataAccessObject ..|> GraphSessionDataAccessInterface
    GraphFunctionInteractor --> GraphFunctionOutputBoundary
    ExploreGraphInteractor --> GraphFunctionOutputBoundary
    GraphPresenter ..|> GraphFunctionOutputBoundary
    GraphPresenter --> GraphViewModel
    GraphCard ..> GraphViewModel : observes
    GraphFunctionInteractor ..> Plot : builds
    CurvePlot ..|> Plot
    SurfacePlot ..|> Plot
    ImplicitPlot ..|> Plot
    ImplicitCurvePlot ..|> Plot
```

### UML class diagram — PDF, History and saved canvases (Use Cases 5–7)

```mermaid
classDiagram
    direction LR
    class PdfExportGateway
    <<interface>> PdfExportGateway
    class PdfPreviewGateway
    <<interface>> PdfPreviewGateway
    class TexTypesetter
    <<interface>> TexTypesetter
    class HistoryRepository
    <<interface>> HistoryRepository
    class CanvasRepository
    <<interface>> CanvasRepository

    PdfEditorController : +place(material, x, y, w, h)
    PdfEditorController : +autoLayout()
    PdfEditorController : +preview()
    PdfEditorController : +export(Path)
    PdfEditorController : +undo()
    PdfEditorController : +redo()
    PdfExportInteractor : +export(PdfDocument, Path)
    PdfExportInteractor : +preview(PdfDocument)
    HistoryInteractor : +recordCalculation(latex, result)
    HistoryInteractor : +recordGraph(source, png, w, h)
    HistoryInteractor : +list()
    HistoryRepository : +saveIfAbsent(HistoryEntry)
    HistoryRepository : +findAll()
    HistoryRepository : +deleteById(String)
    HistoryBoardPresenter : +refresh()
    HistoryBoardPresenter : +delete(String)
    HistoryBoardPresenter : +clearAll()
    CanvasWorkspace : +save(CanvasState, name, saveAs)
    CanvasWorkspace : +open(String)

    PdfEditorController --> DocumentEditor
    PdfEditorController --> AutoLayoutInteractor
    PdfEditorController --> PdfExportInteractor
    DocumentEditor --> PdfDocument
    PdfExportInteractor --> PdfExportGateway
    PdfExportInteractor --> PdfPreviewGateway
    PdfBoxOutputAdapter ..|> PdfExportGateway
    PdfBoxOutputAdapter ..|> PdfPreviewGateway
    PdfBoxOutputAdapter --> PdfExporter
    PdfTexTypesetter ..|> TexTypesetter
    MathLabCollector --> HistoryInteractor
    HistoryInteractor --> HistoryRepository
    FileHistoryRepository ..|> HistoryRepository
    HistoryBoardPresenter --> HistoryInteractor
    HistoryBoardPresenter --> HistoryViewModel
    CanvasWorkspace --> CanvasRepository
    FileCanvasRepository ..|> CanvasRepository
```

### Sequence diagram — write `2+3=`, recognize, calculate, show the answer (Use Cases 1–3)

```mermaid
sequenceDiagram
    actor S as Student
    participant P as AnswerCanvasPage
    participant W as AnswerWorker
    participant R as VitalMiniFormulaRecognizer
    participant M as vital_mini (DJL)
    participant C as EvaluateController
    participant RT as IntegralRouter
    participant I as EvaluateInteractor
    participant PR as EvaluatePresenter
    participant VM as MathLabViewModel
    participant D as DrawingCanvas

    S->>P: writes "2+3=" and pauses
    P->>P: 500 ms timer → group strokes, render image
    P->>W: recognize(reader, done)
    W->>R: recognize(image) via CaptureReader / SharedCanvas
    R->>M: generate(preparedImage, 3)
    M-->>R: "2+3="
    R-->>W: LaTeX
    W-->>P: recognized (Swing thread)
    P-->>S: popup with Calculate
    S->>P: clicks Calculate
    P->>W: calculate(latex, done)
    W->>C: execute("2+3=")
    C->>RT: execute(EvaluateInputData)
    RT->>I: execute(...) (not an integral)
    I->>I: MathLexer.tokenize → MathParser.parse → Node.evaluate(Context)
    I->>PR: prepareValuesView([5])
    PR->>VM: firePropertyChanged(RESULT)
    VM-->>W: propertyChange
    W-->>P: deliver(outcome) on Swing thread
    P->>D: showTypesetAnswer(id, revision, kind, text, latex)
    D-->>S: "5" drawn after the "="
```

### Sequence diagram — definite integral through the Newton API (Use Case 2, integral path)

```mermaid
sequenceDiagram
    participant C as EvaluateController
    participant RT as IntegralRouter
    participant II as IntegrateInteractor
    participant G as NewtonAntiderivativeGateway
    participant H as JdkNewtonHttp
    participant N as newton.vercel.app
    participant DI as DefiniteIntegral
    participant IP as IntegratePresenter

    C->>RT: execute("\int_0^1 x^2 dx=")
    RT->>RT: IntegralParser.isIntegral → true
    RT->>II: execute(IntegrateInputData)
    II->>II: IntegralParser.parse, checkBounds
    II->>G: find(integral)
    G->>H: get(https://newton.vercel.app/api/v2/integrate/<integrand>)
    H->>N: HTTPS GET
    N-->>H: 200, JSON field result = "1/3 x^3"
    H-->>G: Response
    G-->>II: Antiderivative(\frac{1}{3} x^{3})
    II->>DI: value(integral, F)
    DI-->>II: F(1) - F(0) = 0.333...
    II->>IP: prepareSuccessView(IntegrateOutputData.definite(...))
```

---

## How to Run

### Requirements

- **JDK 17 or newer.** The pom compiles with `--release 17`. Verified with OpenJDK 26.0.2.
- **Apache Maven 3.** Verified with 3.9.16.
- **Internet on first launch.** DJL downloads the PyTorch native runtime into `~/.djl.ai`. Later launches work offline, except for integrals.
- **macOS or Windows.** pdfTeX binaries are bundled for these two (`tex-engine/macos`, `tex-engine/windows`). On other systems, the code falls back to JLaTeXMath for PDF formulas; this was not tested.
- **About 0.5 GB of disk for the clone.** The model checkpoints (`src/main/java/model/checkpoints`, ~98 MB) and the TeX tree (`tex-engine/`, ~64 MB) are committed as ordinary Git files, not Git LFS.

### Run the application

Run from the **repository root**: the model, tokeniser and crop-scale files are loaded by paths relative to the working directory.

```bash
git clone https://github.com/ZzzymFr/penTex.git
```

```bash
cd penTex
```

```bash
mvn compile exec:java
```

`exec-maven-plugin` is configured with `mainClass` `app.Main`. To start the app from an IDE instead, run `app.Main` with the working directory set to the repository root.

Verified on 2026-12-06 (macOS, OpenJDK 26): the window opened, the log reported `Model init complete` and `TeX formula engine ready` about 5 s after launch, and there were no startup errors. The UI was not exercised beyond startup.

### Run the tests

```bash
mvn test
```

Result on 2026-12-06 (macOS, OpenJDK 26, Maven 3.9.16): **1,880 tests run, 1,879 passed, 1 failed**, 0 errors, 0 skipped, so Maven reports `BUILD FAILURE`. The failing test is `pdf_editor.view.TablesFiguresColumnsEditingTest.multicolsBalanceTheSameWhileEditing` at zoom 0.5 (`expected: <327.0> but was: <497.0>`). It fails on every run. It belongs to the pdfTeX/columns work added on 2026-12-01.

Many tests build Swing components, so run them in a normal desktop session. In a session without access to the window server, the suite stalls at the first GUI test. The model parity checks (`src/test/java/model/*ParityCheck.java`, `src/test/java/ModelOpsParityCheck.java`) are standalone `main` programs, not JUnit tests. No JUnit test runs the real model weights.

### Where the app stores data

| What | Location |
|---|---|
| History | `~/.mathlab/history/` |
| Saved canvases | `~/.mathlab/canvases/*.mlcanvas` |
| Editable PDF documents and recovery draft | `~/.mathlab/pdf-documents/*.mlpdf`, `last-session.recovery` |
| pdfTeX formula cache | macOS `~/Library/Caches/MathLab/tex`; Windows `%LOCALAPPDATA%\MathLab\tex`; others `<tmp>/mathlab-tex` |
| Application logs | `logs/<timestamp>.log` in the working directory (git-ignored) |

### Optional configuration

These are read by `PdfTexTypesetter`:
- `MATHLAB_TEX_ENGINE` (environment variable) or `-Dmathlab.texEngine=<dir>` points at a different `tex-engine` folder. By default, a `tex-engine` folder in or above the working directory is used.
- `-Dmathlab.texWork=<dir>` overrides the formula cache folder.

### Retraining the model (optional, Python)

The app ships with trained weights, so this is only needed to change the model. The Python pipeline is in `src/neutral network/`. Its notes are in Chinese: [DATASETS.md](src/neutral%20network/DATASETS.md) and [TRAIN_DECODER.md](src/neutral%20network/TRAIN_DECODER.md). Dependencies: `requirement.txt` (PyTorch with CUDA 12.8) or `src/neutral network/requirement-mac.txt` on macOS. The documented steps are `data.py` (download and mix the datasets), `train.py`, and `export_torchscript_ops.py` (export the TorchScript file that Java loads). This audit did not run them.

---

## Notes

### Repository layout

| Path | Contents |
|---|---|
| `src/main/java/app` | `Main` and the composition root (`StackedAppBuilder`, `CalculationModule`, `GraphModule`, `PdfStudioLauncher`) |
| `src/main/java/entity` | Calculator, graph and phase entities (no I/O, no Swing) |
| `src/main/java/use_case` | Interactors and boundaries for evaluate, integrate, graph, phase, checks, and canvas commands |
| `src/main/java/interface_adapter` | Controllers, presenters, view models, canvas Command/Memento classes |
| `src/main/java/data_access` | Recognizer adapter, image preprocessing, in-memory DAOs, Newton gateway |
| `src/main/java/history`, `workspace`, `pdf_editor` | Feature modules, each split into `domain` / `use_case` / `adapter` / `data_access` (plus `view` and `rendering` for the PDF editor) |
| `src/main/java/view` | Swing UI: board, canvas, answers, graphs, glass components |
| `src/main/java/model` | DJL inference for the handwriting model; `checkpoints/` holds the weights |
| `src/neutral network` | Python training, data preparation, export and tests |
| `tex-engine` | Bundled pdfTeX binaries and a minimal `texmf` tree |
| `docs` | Team audit documents (2026-11-25). They predate the 11-27 refactor and the 12-01 pdfTeX work, so some class names in them are out of date. |

Architecture, SOLID and design patterns are covered in [their own section](#clean-architecture-solid-and-design-patterns).

### Known limitations

- Photo upload (US1) is not implemented.
- User-defined functions are lost when the app closes.
- Integrals require network access to newton.vercel.app. Everything else runs offline after the first launch.
- Recognition accuracy has not been measured as part of this README.
- `tex-engine/macos/pdftex` is committed without the executable bit. `PdfTexTypesetter` sets it at runtime, so after the first launch `git status` shows a mode change on that file.
- One unit test currently fails (see [Run the tests](#run-the-tests)).
- No CI is configured. `.github/modernize/` contains editor-tool hooks, not a workflow.

### License

MIT (see [`LISCENCE`](LISCENCE)).
