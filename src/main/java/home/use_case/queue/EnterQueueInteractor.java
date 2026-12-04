package home.use_case.queue;

public class EnterQueueInteractor implements EnterQueueInputBoundary {
    private final EnterQueueSocketBoundary socketInteractor;

    public EnterQueueInteractor(EnterQueueSocketBoundary socketInteractor) {
        this.socketInteractor = socketInteractor;
    }

    public void execute() {
        socketInteractor.enterQueue();
    }
}
