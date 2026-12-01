package use_case.mark_item;

import entity.EventType;

public interface MarkItemOutputBoundary {
    void prepareSuccessView(EventType eventType);

    void prepareFailView(String errorMessage);
}
