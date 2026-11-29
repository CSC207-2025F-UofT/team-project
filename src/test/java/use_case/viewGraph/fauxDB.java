package use_case.viewGraph;

import entities.CognitiveData;
import use_case.get_data.get_dataDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class fauxDB implements get_dataDataAccessInterface {
    public List<CognitiveData> fetchByUsername(String username) {
        CognitiveData cog1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("happy")
                .productivityRating(10.0)
                .cogTest("mental", 10.0)
                .build();

        CognitiveData cog2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("sad")
                .productivityRating(9.0)
                .cogTest("mental", 9.0)
                .build();

        ArrayList<CognitiveData> done = new ArrayList<CognitiveData>();
        done.add(cog1);
        done.add(cog2);
        return done;

    }

    public List<CognitiveData> fetchAll(){
        CognitiveData cog1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("happy")
                .productivityRating(10.0)
                .cogTest("mental", 10.0)
                .build();

        CognitiveData cog2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("sad")
                .productivityRating(9.0)
                .cogTest("mental", 9.0)
                .build();

        ArrayList<CognitiveData> done = new ArrayList<CognitiveData>();
        done.add(cog1);
        done.add(cog2);
        return done;
    };
}
