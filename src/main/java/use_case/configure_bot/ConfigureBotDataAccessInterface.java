package use_case.configure_bot;

import entity.BotProfile;
/**
 * The DAO interface for the Configure Bot Use Case.
 */
public interface ConfigureBotDataAccessInterface {
    /**
     * Updates the system to record the bot settings.
     * @param botProfile the profile to be updated
     */
    void save(BotProfile botProfile);

    /**
     * Reads the data from file.
     */
    void read();

    /**
     * Returns the style name from file.
     */
    String getStyleName();

    /**
     * Returns the aggression from file.
     */
    int getAggression();
}
