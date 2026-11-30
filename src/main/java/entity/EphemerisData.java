package entity;

import java.util.List;

/**
 * A set of ephemeris data for a single object at a single point in time.
 */
public class EphemerisData {
    private final String name;
    private final int time;
    private final float longitude;
    private final float latitude;
    private final float azimuth;
    private final float altitude;

    /**
     * Creates an EphemerisData with given name, time, longitude, latitude, azimuth, and altitude.
     * @param name The name of the observed object.
     * @param time The time of the observation as a UNIX timestamp.
     * @param longitude The longitude of the observation point on Earth.
     * @param latitude The latitude of the observation point on Earth.
     * @param azimuth The azimuth of the observed object relative to the observation point.
     * @param altitude The altitude of the observed object relative to the observation point.
     */
    public EphemerisData(String name, int time, float longitude, float latitude, float azimuth, float altitude) {
        this.name = name;
        this.time = time;
        this.longitude = longitude;
        this.latitude = latitude;
        this.azimuth = azimuth;
        this.altitude = altitude;
    }

    /**
     * Gets the name of the observed object.
     * @return The name of the observed object.
     */
    public String getName() { return this.name; }

    /**
     * Gets the time of the observation in UNIX timestamp format.
     * @return The time of the observation in UNIX timestamp format.
     */
    public int getTime() {return this.time; }

    /**
     * Gets the observation location's coordinates.
     * @return The coordinates of the observation location as a longitude, latitude pair.
     */
    public List<Float> getObservationLocation() {
        return List.of(this.longitude, this.latitude);
    }

    /**
     * Gets the relative location of the observed object.
     * @return The relative location of the observed object as a pair of relative azimuth and altitude angles.
     */
    public List<Float> getObservedObjectLocation() {
        return List.of(this.azimuth, this.altitude);
    }
}
