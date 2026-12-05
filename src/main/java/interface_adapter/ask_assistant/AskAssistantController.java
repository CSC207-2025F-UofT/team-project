package interface_adapter.ask_assistant;

import use_case.ask_assistant.AskAssistantInputBoundary;
import use_case.ask_assistant.AskAssistantInputData;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AskAssistantController {
    private final AskAssistantInputBoundary interactor;

    // Asking Gemini takes seconds, so it runs on its own thread (one at a time, in order)
    // and the screen never freezes. The daemon flag lets the app exit while a request is pending.
    private final ExecutorService worker = Executors.newSingleThreadExecutor(runnable -> {
        final Thread thread = new Thread(runnable, "assistant-worker");
        thread.setDaemon(true);
        return thread;
    });

    public AskAssistantController(AskAssistantInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Returns immediately; the answer arrives later through the view model. */
    public void execute(String prompt) {
        worker.submit(() -> interactor.execute(new AskAssistantInputData(prompt)));
    }

    public void startNewChat() {
        interactor.startNewChat();
    }
}
