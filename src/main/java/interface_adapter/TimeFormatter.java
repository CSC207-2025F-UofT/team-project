package interface_adapter;

/** Formats solve times for display. Shared by the presenters. */
public final class TimeFormatter {

    private TimeFormatter() {
        // Utility class: not instantiated.
    }

    /**
     * Formats a time in milliseconds, following WCA formatting (time truncated to hundredths):
     * eg: 14230 -> "14.23", 83456 -> "1:23.45".
     */
    public static String format(long millis) {
        long hundredthsTotal = millis / 10;
        long minutes = hundredthsTotal / 6000;
        long seconds = (hundredthsTotal / 100) % 60;
        long hundredths = hundredthsTotal % 100;
        if (minutes > 0) {
            return String.format("%d:%02d.%02d", minutes, seconds, hundredths);
        }
        return String.format("%d.%02d", seconds, hundredths);
    }
}
