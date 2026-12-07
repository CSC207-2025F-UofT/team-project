package use_case.welcome;

/**
 * What the home screen can ask for: load the user's home info, or go to another screen.
 */
public interface WelcomeInputBoundary {
  void loadHome();

  void switchTo(String viewName);
}
