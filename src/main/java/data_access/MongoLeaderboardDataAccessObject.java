package data_access;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import org.bson.Document;
import use_case.leaderboard.LeaderboardDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MongoLeaderboardDataAccessObject
        implements LeaderboardDataAccessInterface {

    @Override
    public List<Solve> getSolvesForLeaderboard(
            PuzzleType puzzleType,
            LocalDate date
    ) {
        List<Solve> matchingSolves = new ArrayList<>();

        MongoCollection<Document> collection =
                MongoConnection.getDatabase()
                        .getCollection(MongoConnection.SOLVES);

        for (Document document : collection.find(Filters.and(
                Filters.eq("scramble.puzzleType", puzzleType.name()),
                Filters.eq("scramble.date", date.toString())
        ))) {
            Document scrambleDocument =
                    document.get("scramble", Document.class);

            PuzzleType savedPuzzleType = PuzzleType.valueOf(
                    scrambleDocument.getString("puzzleType")
            );
            LocalDate savedDate = LocalDate.parse(
                    scrambleDocument.getString("date")
            );
            String moves = scrambleDocument.getString("moves");
            String username = document.getString("username");
            Number savedTime = document.get("solveTime", Number.class);

            Scramble scramble =
                    new Scramble(savedPuzzleType, savedDate, moves);
            matchingSolves.add(
                    new Solve(username, scramble, savedTime.longValue())
            );
        }

        return matchingSolves;
    }
}
