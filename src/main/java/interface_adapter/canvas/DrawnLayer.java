package interface_adapter.canvas;

public interface DrawnLayer {
    String getLayerId();
    boolean isVisible();
    default double getTransparency() { return 1.0; }
}
