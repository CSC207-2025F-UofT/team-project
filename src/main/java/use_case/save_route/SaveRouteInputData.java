package use_case.save_route;

// The Input Data for the Save Route Use Case: the name to save the route under.
public class SaveRouteInputData {

    private final String name;

    public SaveRouteInputData(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }
}
