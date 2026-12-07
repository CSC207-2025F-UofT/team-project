package adapters.dataaccess;

import entity.GameResult;
import entity.board.Direction;
import java.util.Arrays;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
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
                    + enc(t.sorceryName()) + "," + spells + "," + enc(t.sorceryOwner()) + ","
                    + (t.facing() == null ? "" : t.facing().name()) + ","
                    + t.moved() + "," + t.cast() + "," + t.stunned());
        }
        try {
            Files.createDirectories(directory);
            Path temporary = Files.createTempFile(directory, ".board-", ".tmp");
            try {
                Files.write(temporary, lines, StandardCharsets.UTF_8);
                try {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException unsupported) {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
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
                        // Earlier saves end at the spell list. Missing action flags decode as false.
                        String[] parts = Arrays.copyOf(value.split(",", -1), 12);
                        List<String> spells = parts[6] != null && !parts[6].isEmpty()
                                ? Arrays.stream(parts[6].split(";")).map(FileSaveGameDataAccess::dec).toList()
                                : List.of();
                        tiles.add(new TileSnapshot(
                                Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                                dec(parts[2]), dec(parts[3]),
                                parts[4].isEmpty() ? null : Integer.parseInt(parts[4]),
                                dec(parts[5]), spells, dec(parts[7]),
                                parts[8] == null || parts[8].isEmpty() ? null : Direction.valueOf(parts[8]),
                                Boolean.parseBoolean(parts[9]), Boolean.parseBoolean(parts[10]),
                                Boolean.parseBoolean(parts[11])));
                    }
                    default -> { }
                }
            }
            if (p1 == null || p2 == null) throw new IllegalArgumentException("Missing player names.");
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