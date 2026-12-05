package interface_adapter.find_restaurants;

import java.util.ArrayList;
import java.util.List;

/** What the Find Restaurants screen shows: the search, the results and any error. */
public class FindRestaurantsState {
    private String isoCode = "";
    private String address = "";
    private double radiusKm = 2.0;
    private List<String> resultLines = new ArrayList<>();
    private String errorMessage = "";
    private boolean openedFromDiscover = false;
    private String matchedLocation = "";

    public String getIsoCode() {
        return isoCode;
    }

    public void setIsoCode(String isoCode) {
        this.isoCode = isoCode;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getRadiusKm() {
        return radiusKm;
    }

    public void setRadiusKm(double radiusKm) {
        this.radiusKm = radiusKm;
    }

    public List<String> getResultLines() {
        return resultLines;
    }

    public void setResultLines(List<String> resultLines) {
        this.resultLines = resultLines;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isOpenedFromDiscover() {
        return openedFromDiscover;
    }

    public void setOpenedFromDiscover(boolean openedFromDiscover) {
        this.openedFromDiscover = openedFromDiscover;
    }

    public String getMatchedLocation() {
        return matchedLocation;
    }

    public void setMatchedLocation(String matchedLocation) {
        this.matchedLocation = matchedLocation;
    }
}
