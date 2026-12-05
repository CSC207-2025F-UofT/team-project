package interface_adapter.dashboard;

import entity.Prediction;

import java.util.ArrayList;
import java.util.List;

public class DashboardState {
    private String username = "";
    private int tBucks;
    private boolean isAdmin = false;

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }

    public int getTBucks() { return tBucks;}

    public void setTBucks(int tBucks) { this.tBucks = tBucks;}
    public boolean getIsAdmin() { return isAdmin; }

    public void setIsAdmin(boolean isAdmin) { this.isAdmin = isAdmin; }

    private List<Prediction> list = new ArrayList<Prediction>();

    private String fetchError = "";

    public List<Prediction> getPredictions() { return list; }

    public void setPredictions(List<Prediction> list) { this.list = list; }

    public String getFetchError() { return this.fetchError; }

    public void setFetchError(String error) { this.fetchError = error; }
}
