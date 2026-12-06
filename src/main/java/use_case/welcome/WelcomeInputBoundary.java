package use_case.welcome;

public interface WelcomeInputBoundary {
  void loadHome();

  void switchTo(String viewName);
}
