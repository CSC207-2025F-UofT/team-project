package use_case.start_game;

import entity.Team;
import entity.Board;

public interface StartGameDataAccessInterface {
    /**
     * Checks if the given team exists.
     * @param teamName the team name to look for
     * @return true if a user with the given username exists; false otherwise
     */
    boolean teamExists(String teamName);

    /**
     * Gets the team entity with the given team name.
     * @param teamName the team to look up
     * @return the team entity with the given team name.
     */
    Team getTeam(String teamName);

    /**
     * Set the current team entities.
     * @param team1 the name of the first team to be stored
     * @param team2 the name of the second team to be stored
     */
    void setTeams(String team1, String team2);
}
