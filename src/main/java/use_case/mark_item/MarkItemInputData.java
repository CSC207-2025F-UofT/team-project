package use_case.mark_item;

import entity.EventType;

public class MarkItemInputData {
    private final String itemId;
    private final EventType eventType;

    public MarkItemInputData(String itemId, EventType eventType) {
        this.itemId = itemId;
        this.eventType = eventType;
    }

    public String getItemId() {
        return itemId;
    }

    public EventType getEventType() {
        return eventType;
    }
}
