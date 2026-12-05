# Focus and Luna integration

FocusTimerService accepts a FocusSessionCompletedListener with a repository. A new session is added to the in-memory history and saved before the listener receives it. Existing constructors still work without a listener. Loading history, pause, resume and reset do not send completion events.

The standalone FocusLunaDemo connects the listener to the same CompanionController used by the Luna panel. The controller queues the ID for the companion service, which persists the reward and ID together and ignores duplicates. The standalone demo uses the default room. The shared `LoFiCompanionApp.connectFocus` now wires the same listener to the shared Luna controller.

Run with Java 11:

    mvn compile
    java -cp target/classes app.FocusLunaDemo

This is a deliberately accelerated demo. It uses 50 ms per timer tick, so the preselected one-minute session takes approximately three seconds. Press Start in the circular HUD and check that Luna's displayed progress increases by one. The HUD shows completion status and the Sessions button opens the history. Set duration opens a small dialog. The demo uses ~/.lofi-focus-luna-demo/ for its own focus history and companion data. Closing and reopening restores those demo records. Normal FocusTimerPanel construction still uses one-second ticks.

Focus history is now written before it is displayed or sent to Luna. An unsuccessful write leaves a pending session with the same ID; Retry save writes it, then notifies Luna. The timer uses elapsed monotonic time, including for the accelerated demo (which supplies a 20x clock separately from its repaint interval).

New entries that qualify for a reward include a marker in the history file. If the focus write succeeded but a Luna update failed, Retry rewards or the next launch can recover the eligible ID. Luna updates progress and processed IDs together; legacy history is not eligible, and existing processed IDs do not earn new points. The files are still separate rather than a cross-file transaction.

The demo stops the timer and shuts down the controller on window close. Controller shutdown lets queued operations finish but does not wait on the EDT or guarantee completion after forced termination. The shared main window separately wires city-based scenery through `WeatherAssembly`; weather has no role in completing focus sessions.

Historical standalone-demo validation ran 27 Java 11 tests with no failures; the GUI launch at that time exited with code 134. See the [current review](csc207-review.md#d-verification) for shared-window evidence and remaining manual checks.
