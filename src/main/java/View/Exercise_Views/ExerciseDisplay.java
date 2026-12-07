package View.Exercise_Views;

import use_case.log_workout.ExerciseData;

/** Shared display labels for draft cards and the exercise details view. */
public final class ExerciseDisplay {
    private ExerciseDisplay() {}

    // Verify these three accessors against the actual ExerciseData DTO.
    public static String sets(ExerciseData exercise) {
        return number(exercise.getSets());
    }

    public static String repsOrDistance(ExerciseData exercise) {
        return number(exercise.getRepsOrDistance());
    }

    public static String weightOrTime(ExerciseData exercise) {
        return number(exercise.getWeightOrTime());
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
