package framework_and_drivers.external;

import entities.ComputerEval;
import usecases.api_interfaces.IComputerEvaluation;
import utils.JSONParser;
import utils.RegexHelper;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.Function;

public class StockfishAPI implements IComputerEvaluation {
    private HttpClient client;

    public StockfishAPI(HttpClient client){
        this.client = client;
    }

    @Override
    public ComputerEval getEvaluation(String FEN, int depth) {
        String payload = "?fen=" + FEN.replace(" ", "%20") + "&depth=" + depth;
        return convertToEntity(callStockfishAPI(payload));
    }

    private ComputerEval convertToEntity(String body){
        String description = (String) JSONParser.findProperty("continuation", body);
        double eval = ((BigDecimal) JSONParser.findProperty("evaluation", body)).doubleValue();
        String move = (String) JSONParser.findProperty("bestmove", body);

        return new ComputerEval(eval, move, description);
    }

    private String callStockfishAPI(String payload){
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://stockfish.online/api/s/v2.php" + payload))
                    .GET()
                    .timeout(Duration.ofSeconds(20))
                    .build();
            return client
                    .send(request, HttpResponse.BodyHandlers.ofString())
                    .body();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
