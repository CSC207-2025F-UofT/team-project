package interface_adapter.job_list;

import java.util.ArrayList;

/**
 * The state for the JobList view model. The same index in every list refers to the same job.
 */
public class JobListState {
  private ArrayList<String> titles = new ArrayList<>();
  private ArrayList<String> companies = new ArrayList<>();
  private ArrayList<String> locations = new ArrayList<>();
  private ArrayList<String> dates = new ArrayList<>();
  private ArrayList<String> salaries = new ArrayList<>();
  private ArrayList<ArrayList<String>> skills = new ArrayList<>();
  private ArrayList<String> descriptions = new ArrayList<>();
  private ArrayList<String> urls = new ArrayList<>();
  private String error;

  public ArrayList<String> getTitles() {
    return titles;
  }

  public void setTitles(ArrayList<String> titles) {
    this.titles = titles;
  }

  public ArrayList<String> getCompanies() {
    return companies;
  }

  public void setCompanies(ArrayList<String> companies) {
    this.companies = companies;
  }

  public ArrayList<String> getLocations() {
    return locations;
  }

  public void setLocations(ArrayList<String> locations) {
    this.locations = locations;
  }

  public ArrayList<String> getDates() {
    return dates;
  }

  public void setDates(ArrayList<String> dates) {
    this.dates = dates;
  }

  public ArrayList<String> getSalaries() {
    return salaries;
  }

  public void setSalaries(ArrayList<String> salaries) {
    this.salaries = salaries;
  }

  public ArrayList<ArrayList<String>> getSkills() {
    return skills;
  }

  public void setSkills(ArrayList<ArrayList<String>> skills) {
    this.skills = skills;
  }

  public ArrayList<String> getDescriptions() {
    return descriptions;
  }

  public void setDescriptions(ArrayList<String> descriptions) {
    this.descriptions = descriptions;
  }

  public ArrayList<String> getUrls() {
    return urls;
  }

  public void setUrls(ArrayList<String> urls) {
    this.urls = urls;
  }

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error;
  }

  @Override
  public String toString() {
    return "JobListState{titles=" + titles + ", error='" + error + '\'' + '}';
  }
}
