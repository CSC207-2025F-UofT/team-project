package use_case.save_route;

// The Input Data for the Save Route Use Case: the name to save the route under, and the user who saves it.
public class SaveRouteInputData {

    private final String name;
    private final String username;

    public SaveRouteInputData(String name, String username) {
        this.name = name;
        this.username = username;
    }

    String getName() {
        return name;
    }

    String getUsername() {
        return username;
    }
}
