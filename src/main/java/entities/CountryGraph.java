package entities;

/** Data structure of the shape of a country */
public class CountryGraph {
    private final String name;
    private final String isoCode;
    private final String flagCode;
    private final String region;
    private final double[][][][] coordinates;

    // here, inner double[x, y] means coordinates of a graph.
    // double[x, y][] means a array of coordinates that form a shape.
    // double[x, y][][0] is the outer boundary of the shape, double[x, y][][others] are holes inside
    // the shape(things that excluded).
    // double[x, y][][][] means a series of shape.
    // Overall, a country is made by a series of shape. for each shape, it has outer boundary and
    // holes. things inside
    // holes are not belongs to country. things between boundary and holes are belongs to country.
    // whatever holes or boundaries, they are formed by an array of coordinates. Connecting these
    // coordinates can form a
    // shape. Each coordinate is written by double[x, y].

    public CountryGraph(String name, String isoCode, double[][][][] coordinates) {
        this(name, isoCode, "", "", coordinates);
    }

    public CountryGraph(
            String name,
            String isoCode,
            String flagCode,
            String region,
            double[][][][] coordinates) {
        this.name = name;
        this.coordinates = coordinates;
        this.isoCode = isoCode;
        this.flagCode = flagCode;
        this.region = region;
    }

    public String getFlagCode() {
        return flagCode;
    }

    public String getRegion() {
        return region;
    }

    public String getName() {
        return name;
    }

    public String getIsoCode() {
        return isoCode;
    }

    public double[][][][] getCoordinates() {
        return coordinates;
    }
}
