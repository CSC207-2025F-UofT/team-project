package home.interface_adapter.queue;

import home.use_case.queue.EnterQueueInputBoundary;

public class EnterQueueController {
    private final EnterQueueInputBoundary enterQueueInteractor;

    public EnterQueueController(EnterQueueInputBoundary boundary) {
        this.enterQueueInteractor = boundary;
    }

    public void execute() {
        enterQueueInteractor.execute();
    }
}
