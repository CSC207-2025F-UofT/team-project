package View.Exercise_Views;

import use_case.log_workout.ExerciseData;

import java.util.Locale;

/** Shared display labels for draft cards and the exercise details view. */
public final class ExerciseDisplay {
    private ExerciseDisplay() {}

    // Verify these three accessors against the actual ExerciseData DTO.
    public static String sets(ExerciseData exercise) {
        return number(exercise.getSets());
    }

    public static String repsOrDistance(ExerciseData exercise) {
        if (exercise.getName().toLowerCase(Locale.ROOT).contains("run")) {
            double convertedDistance = exercise.getRepsOrDistance()/1000;
            return number(convertedDistance);
        }
        return number(exercise.getRepsOrDistance());
    }

    public static String weightOrTime(ExerciseData exercise) {
        if (exercise.getName().toLowerCase(Locale.ROOT).contains("run")) {
            double rawTime = exercise.getWeightOrTime();
            return convertSecondsToTime(rawTime);
        }

        return number(exercise.getWeightOrTime());
    }

    private static String convertSecondsToTime(double rawTime) {
        long totalSeconds = Math.round(rawTime);

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        return String.format(Locale.ROOT, "%d:%02d:%02d",
                hours, minutes, seconds);
    }

    private static String number(double value) {
        if (!Double.isFinite(value)) return "—";
        return java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    public static String cardText(ExerciseData exercise) {
        return "<html><b>" + escape(exercise.getName()) + "</b><br>"
                + "<span style='color:#666666'>Sets: " + sets(exercise) + "<br>"
                + "Reps/Distance: " + repsOrDistance(exercise) + "<br>"
                + "Weight/Time: " + weightOrTime(exercise) + "</span></html>";
    }

    private static String escape(String text) {
        return java.util.Objects.toString(text, "").replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
