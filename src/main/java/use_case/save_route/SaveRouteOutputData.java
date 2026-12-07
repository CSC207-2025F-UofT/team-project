package use_case.save_route;

// The Output Data for the Save Route Use Case: the saved route's id and name.
public class SaveRouteOutputData {

    private final String routeId;
    private final String name;

    public SaveRouteOutputData(String routeId, String name) {
        this.routeId = routeId;
        this.name = name;
    }

    public String getRouteId() {
        return routeId;
    }

    public String getName() {
        return name;
    }
}
