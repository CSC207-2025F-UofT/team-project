package use_case.packing_progress;

public class TogglePackingStatusInputData {
  private final String userId;
  private final String itemId;
  private final boolean packed;

  public TogglePackingStatusInputData(
      String userId,
      String itemId,
      boolean packed) {

    this.userId = userId;
    this.itemId = itemId;
    this.packed = packed;
  }

  public String getUserId() {
    return userId;
  }

  public String getItemId() {
    return itemId;
  }

  public boolean isPacked() {
    return packed;
  }
}
