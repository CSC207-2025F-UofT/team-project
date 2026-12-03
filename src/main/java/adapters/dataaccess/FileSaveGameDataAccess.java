package adapters.dataaccess;

import entity.GameResult;
import entity.SavedGameResult;
import entity.SavedGameResult.TileSnapshot;
import usecase.savegame.SaveGameDataAccess;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FileSaveGameDataAccess implements SaveGameDataAccess {

    private final Path directory;

    public FileSaveGameDataAccess(Path directory) {
        this.directory = directory;
    }

    @Override
    public void save(SavedGameResult saved, String slotName) {
        Path file = fileFor(slotName);
        GameResult r = saved.result();
        List<String> lines = new ArrayList<>();
        lines.add("player1Name=" + enc(r.getPlayer1Name()));
        lines.add("player2Name=" + enc(r.getPlayer2Name()));
        lines.add("player1Score=" + r.getPlayer1Score());
        lines.add("player2Score=" + r.getPlayer2Score());
        lines.add("winnerName=" + enc(r.getWinnerName()));
        lines.add("endedAt=" + r.getEndedAt());
        for (TileSnapshot t : saved.tiles()) {
            String spells = String.join(";", t.spellNames().stream().map(FileSaveGameDataAccess::enc).toList());
            lines.add("tile=" + t.x() + "," + t.y() + ","
                    + enc(t.characterName()) + "," + enc(t.characterOwnerName()) + ","
                    + (t.characterHp() == null ? "" : t.characterHp()) + ","
                    + enc(t.sorceryName()) + "," + spells);
        }
        try {
            Files.createDirectories(directory);
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save game.", e);
        }
    }

    @Override
    public SavedGameResult load(String slotName) {
        Path file = fileFor(slotName);
        if (!Files.exists(file)) {
            return null;
        }
        try {
            String p1 = null, p2 = null, winner = null;
            int s1 = 0, s2 = 0;
            LocalDateTime endedAt = null;
            List<TileSnapshot> tiles = new ArrayList<>();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                int eq = line.indexOf('=');
                if (eq < 0) continue;
                String key = line.substring(0, eq);
                String value = line.substring(eq + 1);
                switch (key) {
                    case "player1Name" -> p1 = dec(value);
                    case "player2Name" -> p2 = dec(value);
                    case "player1Score" -> s1 = Integer.parseInt(value);
                    case "player2Score" -> s2 = Integer.parseInt(value);
                    case "winnerName" -> winner = dec(value);
                    case "endedAt" -> endedAt = value.isEmpty() ? null : LocalDateTime.parse(value);
                    case "tile" -> {
                        String[] parts = value.split(",", -1);
                        List<String> spells = parts.length > 6 && !parts[6].isEmpty()
                                ? java.util.Arrays.stream(parts[6].split(";")).map(FileSaveGameDataAccess::dec).toList()
                                : List.of();
                        tiles.add(new TileSnapshot(
                                Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                                dec(parts[2]), dec(parts[3]),
                                parts[4].isEmpty() ? null : Integer.parseInt(parts[4]),
                                dec(parts[5]), spells));
                    }
                    default -> { }
                }
            }
            return new SavedGameResult(new GameResult(p1, p2, s1, s2, winner, endedAt), tiles);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load game.", e);
        }
    }

    private Path fileFor(String slotName) {
        if (slotName == null || slotName.isBlank()
                || slotName.contains("/") || slotName.contains("\\") || slotName.contains("..")) {
            throw new IllegalArgumentException("Invalid save name.");
        }
        return directory.resolve(slotName.trim() + ".txt");
    }

    private static String enc(String value) {
        return value == null ? "" : URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String dec(String value) {
        return value == null || value.isEmpty() ? null : URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}