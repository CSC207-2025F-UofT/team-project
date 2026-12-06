package interface_adapter.home;

import entity.User;

public class HomeState {
    User user;
    private java.util.List<use_case.open_project.SavedProjectSummary> savedProjects = new java.util.ArrayList<>();
    private String errorMessage = "";
    public java.util.List<use_case.open_project.SavedProjectSummary> getSavedProjects() {
        return java.util.Collections.unmodifiableList(savedProjects);
    }
    public void setSavedProjects(java.util.List<use_case.open_project.SavedProjectSummary> projects) {
        savedProjects = new java.util.ArrayList<>(projects);
    }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String value) { errorMessage = value; }


    public User getUser() {return this.user;}

    public void setUser(User user) {this.user = user;}
}
