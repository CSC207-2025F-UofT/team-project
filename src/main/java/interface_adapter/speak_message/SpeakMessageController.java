package interface_adapter.speak_message;

import use_case.speak_message.SpeakMessageInputBoundary;

import java.util.Objects;
import java.util.concurrent.Executor;

public class SpeakMessageController {

    private final SpeakMessageInputBoundary interactor;
    private final Executor worker;

    public SpeakMessageController(SpeakMessageInputBoundary interactor, Executor worker) {
        this.interactor = Objects.requireNonNull(interactor, "interactor cannot be null");
        this.worker = Objects.requireNonNull(worker, "worker cannot be null");
    }

    public void speak() {
        worker.execute(interactor::speak);
    }
}