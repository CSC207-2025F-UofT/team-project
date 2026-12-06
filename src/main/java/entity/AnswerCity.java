package entity;

/**
 * Entity representing the correct answer for the current round
 */
public class AnswerCity extends City {
    private final String landmark;

    /**
     * Creates a new answer city with the given non-empty arguements
     * @param name city name
     * @param landmark landmark for the city
     * @param lat latitude
     * @param lon longitude
     */
    public AnswerCity(String name, String landmark, double lat, double lon) {
        super(name, lat, lon);
        this.landmark = landmark;
    }

    public String getLandmark() {
        return this.landmark;
    }
}
