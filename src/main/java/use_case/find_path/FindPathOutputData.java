package use_case.find_path;

import entity.Geolocation;

import java.time.Duration;
import java.util.List;

// The Output Data for the Find Path Use Case: the path's positions, its length in metres and the estimated walking time.
public class FindPathOutputData {

    private final List<Geolocation> path;
    private final double lengthMetres;
    private final Duration duration;

    public FindPathOutputData(List<Geolocation> path, double lengthMetres, Duration duration) {
        this.path = List.copyOf(path);
        this.lengthMetres = lengthMetres;
        this.duration = duration;
    }

    public List<Geolocation> getPath() {
        return path;
    }

    public double getLengthMetres() {
        return lengthMetres;
    }

    public Duration getDuration() {
        return duration;
    }
}
