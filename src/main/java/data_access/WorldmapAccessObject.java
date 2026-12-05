package data_access;

import entities.CountryGraph;
import java.io.IOException;
import java.io.InputStream;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/** Reads country borders from the bundled GeoJSON file. */
public class WorldmapAccessObject {

    /**
     * Reads every country's shape from a GeoJSON resource.
     *
     * @param countries the resource path of the GeoJSON file, e.g. "/worldmap.geojson"
     * @return one shape per country in the file
     */
    public CountryGraph[] getCountryGraph(String countries) {
        try {
            JSONArray features = readFeatures(countries);
            CountryGraph[] countryGraphs = new CountryGraph[features.length()];
            for (int i = 0; i < features.length(); i++) {
                JSONObject object = features.getJSONObject(i);
                JSONObject properties = object.getJSONObject("properties");
                String name = properties.optString("NAME_LONG", properties.getString("NAME"));
                String isoCode = properties.getString("ISO_A3_EH");
                String flagCode = properties.optString("ISO_A2_EH");
                // Shapes without an ISO code use their unique Natural Earth identifier for the
                // flag.
                if ("-99".equals(flagCode)) {
                    flagCode = properties.getString("ADM0_A3");
                }
                String region = properties.optString("REGION_UN");
                JSONObject geometry = object.getJSONObject("geometry");
                JSONArray jsonCoordinates = geometry.getJSONArray("coordinates");
                if (geometry.getString("type")
                        .equals("MultiPolygon")) { //  the case that a country is multipolygon

                    double[][][][] country2DGraph = new double[jsonCoordinates.length()][][][];

                    for (int j = 0; j < jsonCoordinates.length(); j++) { // for each shape

                        double[][][] shape =
                                new double[jsonCoordinates.getJSONArray(j).length()][][];

                        for (int k = 0;
                                k < jsonCoordinates.getJSONArray(j).length();
                                k++) { // for each boundary or holes of a shape

                            double[][] boundaryOrHole =
                                    new double
                                            [jsonCoordinates
                                                    .getJSONArray(j)
                                                    .getJSONArray(k)
                                                    .length()]
                                            [];

                            for (int l = 0;
                                    l < jsonCoordinates.getJSONArray(j).getJSONArray(k).length();
                                    l++) { // for each coordinate of a boundary or hole

                                double x =
                                        jsonCoordinates
                                                .getJSONArray(j)
                                                .getJSONArray(k)
                                                .getJSONArray(l)
                                                .getDouble(0);
                                double y =
                                        jsonCoordinates
                                                .getJSONArray(j)
                                                .getJSONArray(k)
                                                .getJSONArray(l)
                                                .getDouble(1);
                                double[] coordinate = new double[] {x, y};

                                boundaryOrHole[l] = coordinate;
                            }
                            shape[k] = boundaryOrHole;
                        }
                        country2DGraph[j] = shape;
                    }

                    CountryGraph countrygraph =
                            new CountryGraph(name, isoCode, flagCode, region, country2DGraph);
                    countryGraphs[i] = countrygraph;
                } else { // the case that the country is single polygon

                    double[][][][] country2DGraph =
                            new double[1][][][]; // as single polygon, there's only 1 shape.

                    double[][][] shape = new double[jsonCoordinates.length()][][];

                    for (int j = 0;
                            j < jsonCoordinates.length();
                            j++) { // for each boundary or holes

                        double[][] boundaryOrHole =
                                new double[jsonCoordinates.getJSONArray(j).length()][];

                        for (int k = 0;
                                k < jsonCoordinates.getJSONArray(j).length();
                                k++) { // for each coordinate

                            double x = jsonCoordinates.getJSONArray(j).getJSONArray(k).getDouble(0);
                            double y = jsonCoordinates.getJSONArray(j).getJSONArray(k).getDouble(1);

                            double[] coordinate = new double[] {x, y};

                            boundaryOrHole[k] = coordinate;
                        }
                        shape[j] = boundaryOrHole;
                    }
                    country2DGraph[0] = shape;
                    CountryGraph countrygraph =
                            new CountryGraph(name, isoCode, flagCode, region, country2DGraph);
                    countryGraphs[i] = countrygraph;
                }
            }
            return countryGraphs;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private JSONArray readFeatures(String countries) throws IOException {
        try (InputStream input = WorldmapAccessObject.class.getResourceAsStream(countries)) {

            if (input == null) {
                throw new IOException("no such file " + countries);
            }

            JSONObject world = new JSONObject(new JSONTokener(input));
            return world.getJSONArray("features");
        }
    }
}
