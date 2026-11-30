package entity;

import java.time.LocalDate;

public class PantryEvent {

  private final String eventId;
  private final String itemId;
  private final String itemName;
  private final Quantity quantity;
  private final EventType type;
  private final LocalDate occurredAt;

  public PantryEvent(String eventId, String itemId,
                     String itemName, Quantity quantity,
                     EventType type, LocalDate occurredAt) {
    this.eventId = eventId;
    this.itemId = itemId;
    this.itemName = itemName;
    this.quantity = quantity;
    this.type = type;
    this.occurredAt = occurredAt;
  }

  public String getEventId() {
    return eventId;
  }

  public String getItemId() {
    return itemId;
  }

  public String getItemName() {
    return itemName;
  }

  public Quantity getQuantity() {
    return quantity;
  }

  public EventType getType() {
    return type;
  }

  public LocalDate getOccurredAt() {
    return occurredAt;
  }
}
