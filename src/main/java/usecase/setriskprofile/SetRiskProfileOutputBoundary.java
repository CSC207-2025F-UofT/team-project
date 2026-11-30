package usecase.setriskprofile;

import java.util.List;

/**
 * Output boundary for the Set Risk Profile use case.
 */
public interface SetRiskProfileOutputBoundary {
  /**
   * Prepares the success view for the Set Risk Profile use case.
   *
   * @param outputData The output data
   */
  void prepareSuccessView(SetRiskProfileOutputData outputData);

  /**
   * Prepares the failure view for the Set Risk Profile use case.
   *
   * @param errorMessage Explanation of the failure
   */
  void prepareFailView(String errorMessage);

  /**
   * Prepares the view with the available presets and the user's current (saved or default)
   * settings.
   *
   * @param outputData The presets and settings
   */
  void prepareSettingsView(SetRiskProfileSettingsOutputData outputData);

  /**
   * Prepares the view with the tickers the user can choose from.
   *
   * @param tickers Tickers in the user's watchlist, in watchlist order
   */
  void prepareWatchlistView(List<String> tickers);

  /**
   * Prepares the view after the watchlist could not be loaded.
   *
   * @param errorMessage Explanation of the failure
   */
  void prepareWatchlistFailView(String errorMessage);
}
