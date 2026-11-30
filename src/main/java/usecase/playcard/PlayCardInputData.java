package usecase.playcard;

/**
 * Index in the displayed hand snapshot and zero-based board coordinates.
 * A hand index is not a stable multiplayer identifier; selection/version protection
 * must be agreed before delayed or network requests are enabled.
 */
public record PlayCardInputData(int handIndex, int destinationX, int destinationY) {
}
