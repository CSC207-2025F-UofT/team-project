package entity;

/**
 * Which result a {@link WeighStep} writes into the lab's {@link LabRecord}.
 */
public enum RecordField {
  START,        // A4: the unknown weighed into the conical tube
  WATCH_GLASS,  // B5: the empty watch glass
  FINAL         // B6: the dry solid on the watch glass
}
