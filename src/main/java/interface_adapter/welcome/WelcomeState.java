package interface_adapter.welcome;

/**
 * things that welcome screen shows: the user's name and today's weather...
 * carmen's login presenter and zahraa's weather presenter
 */
public class WelcomeState {
    private String name = "";
    private String temperature = "--";
    private String description = "Loading weather…";
    private String location = "";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
