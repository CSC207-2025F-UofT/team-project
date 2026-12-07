package framework_and_drivers.storage;

import entities.ChessGame;
import usecases.api_interfaces.IChessRepo;
import usecases.storage_interfaces.IGameDataAccess;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Saves each user's games to a text file on disk, one file per user
 * (for example {@code data/hikaru.tsv}).
 *
 * <p>Each line is one game, with tab-separated fields:
 * date, white player, black player, white rating, black rating, and the
 * game's positions as FEN strings separated by {@code |}.
 *
 * <p>The last user loaded is kept in {@code last_user.txt} in the same folder.
 */
public class FileGameDataAccess implements IGameDataAccess, IChessRepo {
    private static final String FIELD_SEPARATOR = "\t";
    private static final String FEN_SEPARATOR = "|";
    private static final int FIELD_COUNT = 6;
    private static final String LAST_USER_FILE = "last_user.txt";

    private final Path directory;

    /**
     * Creates a data access object that stores files in the given folder.
     * The folder is created when the first games are saved.
     *
     * @param directory the folder to store the files in
     */
    public FileGameDataAccess(String directory) {
        this.directory = Paths.get(directory);
    }

    private static String toLine(ChessGame game) {
        return String.join(FIELD_SEPARATOR,
                game.getDate(),
                game.getWhiteUser(),
                game.getBlackUser(),
                String.valueOf(game.getWhiteRating()),
                String.valueOf(game.getBlackRating()),
                String.join(FEN_SEPARATOR, game.getBoardStateList()));
    }

    private static ChessGame parseLine(String line) {
        String[] fields = line.split(FIELD_SEPARATOR);
        if (fields.length != FIELD_COUNT) {
            // Skip lines that are empty or were edited by hand
            return null;
        }
        try {
            ArrayList<String> positions =
                    new ArrayList<>(Arrays.asList(fields[5].split("\\" + FEN_SEPARATOR)));
            return new ChessGame(positions, fields[0], fields[1], fields[2],
                    Integer.parseInt(fields[3]), Integer.parseInt(fields[4]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Path fileFor(String username) {
        // Chess.com usernames are case-insensitive, so "Hikaru" and "hikaru" share a file
        String name = username.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "_");
        return directory.resolve(name + ".tsv");
    }

    @Override
    public boolean hasGames(String username) {
        return Files.isRegularFile(fileFor(username));
    }

    @Override
    public String getSource() {
        return "Memory";
    }

    @Override
    public ArrayList<ChessGame> getGames(String username) {
        ArrayList<ChessGame> games = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(fileFor(username), StandardCharsets.UTF_8)) {
                ChessGame game = parseLine(line);
                if (game != null) {
                    games.add(game);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read saved games: " + e.getMessage());
        }
        return games;
    }

    @Override
    public boolean saveGames(String username, List<ChessGame> games) {
        List<String> lines = new ArrayList<>();
        for (ChessGame game : games) {
            lines.add(toLine(game));
        }
        try {
            Files.createDirectories(directory);
            Files.write(fileFor(username), lines, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save games: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getLastUsername() {
        Path file = directory.resolve(LAST_USER_FILE);
        try {
            if (Files.isRegularFile(file)) {
                return Files.readString(file, StandardCharsets.UTF_8).trim();
            }
        } catch (IOException e) {
            System.out.println("Could not read last user: " + e.getMessage());
        }
        return "";
    }

    @Override
    public void saveLastUsername(String username) {
        try {
            Files.createDirectories(directory);
            Files.writeString(directory.resolve(LAST_USER_FILE), username.trim(),
                    StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not save last user: " + e.getMessage());
        }
    }
}
