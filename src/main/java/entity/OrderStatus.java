package entity;

public enum OrderStatus {
    PENDING,            // order has been created but not yet sent. Order can still be edited.
    FILLED,
    REJECTED
}
