package framework_and_drivers.external;

import entities.ChessGame;
import org.json.JSONObject;
import usecases.ISANToFENConverter;
import usecases.api_interfaces.IChessRepo;
import usecases.api_interfaces.IUserProfileRepo;
import utils.JSONParser;
import utils.RegexHelper;

import java.awt.*;
import java.lang.reflect.Array;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ChessAPI implements IChessRepo, IUserProfileRepo {
    private final ISANToFENConverter sanToFENConverter;
    private final HttpClient client;

    public ChessAPI(ISANToFENConverter sanToFENConverter, HttpClient client) {
        this.sanToFENConverter = sanToFENConverter;
        this.client = client;
    }

    @Override
    public ArrayList<ChessGame> getGames(String username) {
        String[] monthList = getGameArchive(username);
        ArrayList<ChessGame> fullGameList = new ArrayList<>();
        for (String month : monthList) {
            fullGameList.addAll(getMonthlyGameList(username, month));
        }
        return fullGameList;
    }

    @Override
    public String getSource() {
        return "Chess.com API";
    }

    private String[] getGameArchive(String username) {
        String APIUrl = "https://api.chess.com/pub/player/" + username.toLowerCase() + "/games/archives";
        return parseDateBody(callChessAPI(APIUrl));
    }

    private ArrayList<ChessGame> getMonthlyGameList(String username, String date) {
        String APIUrl = "https://api.chess.com/pub/player/" + username.toLowerCase() + "/games/" + date;
        ArrayList<ChessGame> games = parseGameBody(callChessAPI(APIUrl));
        for (ChessGame game : games){
            game.setDate(date);
        }
        return games;
    }


    private String callChessAPI(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .build();
            return client
                    .send(request, HttpResponse.BodyHandlers.ofString())
                    .body();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public String getProfilePicture(String username){
        String url = "https://api.chess.com/pub/player/" + username.toLowerCase().trim();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .build();
            String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
            String avatar = (String) JSONParser.findProperty("avatar", body);
            return avatar;
        } catch (Exception e) {
            // No avatar set, returns default avatar
            return "";
        }
    }

    private String[] parseDateBody(String bodyText) {
        return RegexHelper
                .parseRegex("(\\d{4}/\\d{2})", bodyText)
                .toArray(new String[0]);
    }

    private ArrayList<ChessGame> parseGameBody(String bodyText) {
        ArrayList<ChessGame> games = new ArrayList<ChessGame>();
        ArrayList<String> gamesRaw = RegexHelper
                .parseRegex("\\{\\\"url.*?\\},.*?}.*?}", bodyText);
        for (String rawGame : gamesRaw) {
            try {
                if (!rawGame.contains("\"pgn\"")) {
                    // Weird scary chess format that the api doesn't handle properly
                    // Example: https://api.chess.com/pub/player/hikaru/games/2016/09 game 26
                    continue;
                }
                String rawGameBody = RegexHelper
                        .parseRegex("(?<=\\[Link \\\\\\\".{1,300}\\\"\\]\\\\n\\\\n).*?(?=\\\\n)", rawGame)
                        .get(0)
                        .replace("\\n", "");
                String san = rawGameBody
                        .replaceAll("\\{.*?} ", "")
                        .replaceAll(" \\d*?\\.\\.\\.", "")
                        .replace("1-0", "")
                        .replace("0-1", "")
                        .replace("1/2-1/2", "")
                        .replace(" *", "");
                if (san.equalsIgnoreCase("")) {
                    // Instant resign/timeout game, irrelevant can be dropped
                    // or handled seperately in the future
                    continue;
                }
                if (san.indexOf('@') != -1) {
                    // Crazyhouse variant of chess, not yet supported in chesslib
                    continue;
                }
                String whitePlayer = getPGNItem("White", rawGame);
                String blackPlayer = getPGNItem("Black", rawGame);
                int whiteElo = Integer.parseInt(getPGNItem("WhiteElo", rawGame));
                int blackElo = Integer.parseInt(getPGNItem("BlackElo", rawGame));
                String initialState = RegexHelper
                        .parseRegex("(?<=initial_setup\\\":\\\").*?\\\"", rawGame)
                        .get(0)
                        .replace("\"", "");
                String date = "1970/01";

                // Ensure the san starts at move 1 for conversion to FEN to work
                if (san.charAt(0) != '1') {
                    int startNum = Integer.parseInt(
                            RegexHelper.parseRegex("\\d+", san)
                                    .get(0));
                    san = RegexHelper.replace("\\d+(?=\\.)", san,
                            match -> String.valueOf(Integer.parseInt(match) - startNum + 1));
                }
                ArrayList<String> fenList = sanToFENConverter.sanToFen(initialState, san);
                ChessGame game = new ChessGame(fenList, date, whitePlayer, blackPlayer, whiteElo, blackElo);
                games.add(game);
            } catch (Exception e) {
                // In case there's a chess.com gamemode not handled above.
                // Also catches the edge cases that chesslib pull #143 solves, which means
                // some chess960 games will be omitted even though chess960 should be supported.
                System.out.println(e.getMessage());
            }
        }
        return games;
    }

    private String getPGNItem(String item, String pgn){
        return RegexHelper
                .parseRegex("(?<=" + item + " \\\\\\\").*?\\\\", pgn)
                .get(0)
                .replace("\\", "");
    }

}
