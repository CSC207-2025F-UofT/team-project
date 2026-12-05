package use_case.viewGraph;

import entities.CognitiveData;
import use_case.get_data.get_dataDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FauxDB implements get_dataDataAccessInterface {
    private List<CognitiveData> data;
    private double[] avgProductivityMood;
    private double[] avgProductivityTest;

    public List<CognitiveData> fetchByUsername(String username) {
        return data;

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
    }

    /**
     * sets the data to be basic, no duplicates of any kind
     */
    public void setBasicData() {
        CognitiveData c1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("happy")
                .productivityRating(10.0)
                .cogTest("attention", 9.0)
                .build();

        CognitiveData c2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .mood("sad")
                .productivityRating(8.0)
                .cogTest("memory", 7.0)
                .build();

        ArrayList<CognitiveData> data = new ArrayList<CognitiveData>();
        data.add(c1);
        data.add(c2);
        this.data = data;
    }

    /**
     * sets the data to contain duplicate test types
     */
    public void setDuplicateTest() {
        CognitiveData c1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("happy")
                .productivityRating(10.0)
                .cogTest("attention", 9.0)
                .build();

        CognitiveData c2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .mood("sad")
                .productivityRating(8.0)
                .cogTest("attention", 7.0)
                .build();
        CognitiveData c3 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(2))
                .mood("sad")
                .productivityRating(6.0)
                .cogTest("memory", 5.0)
                .build();

        ArrayList<CognitiveData> data = new ArrayList<CognitiveData>();
        data.add(c1);
        data.add(c2);
        data.add(c3);
        this.data = data;
    }

    /**
     * sets the data to contain duplicate moods
     */
    public void setDuplicateMood() {
        CognitiveData c1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("happy")
                .productivityRating(10.0)
                .cogTest("attention", 9.0)
                .build();
        CognitiveData c2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .mood("happy")
                .productivityRating(6.0)
                .cogTest("memory", 5.0)
                .build();
        CognitiveData c3 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(2))
                .mood("happy")
                .productivityRating(8.0)
                .cogTest("speed", 7.0)
                .build();

        ArrayList<CognitiveData> data = new ArrayList<CognitiveData>();
        data.add(c1);
        data.add(c2);
        data.add(c3);
        this.data = data;
    }

    /**
     * sets the data to contain duplicates of moods and test types
     */
    public void setLarge() {
        CognitiveData c1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("happy")
                .productivityRating(10.0)
                .cogTest("attention", 9.0)
                .build();
        CognitiveData c2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .mood("sad")
                .productivityRating(8.0)
                .cogTest("attention", 7.0)
                .build();
        CognitiveData c3 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(4))
                .mood("sad")
                .productivityRating(6.0)
                .cogTest("memory", 5.0)
                .build();
        CognitiveData c4 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .mood("mad")
                .productivityRating(0.0)
                .cogTest("speed", 9.0)
                .build();
        CognitiveData c5 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(2))
                .mood("sad")
                .productivityRating(6.0)
                .cogTest("speed", 1.0)
                .build();

        ArrayList<CognitiveData> data = new ArrayList<CognitiveData>();
        data.add(c1);
        data.add(c2);
        data.add(c3);
        data.add(c4);
        data.add(c5);

        // set the avg productivity for the moods
        this.avgProductivityMood = new double[]{10.0, (8.0 + 6.0 + 6.0) / 3, 0.0};
        this.avgProductivityTest = new double[]{(10.0 + 0.0)/2, 8.0, 6.0, 6.0};

        this.data = data;
    }

    /**
     * sets the data to contain an empty mood
     */
    public void setEmptyMood() {
        CognitiveData c1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("happy")
                .productivityRating(10.0)
                .cogTest("attention", 9.0)
                .build();
        CognitiveData c2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .mood("sad")
                .productivityRating(8.0)
                .cogTest("attention", 7.0)
                .build();
        CognitiveData c3 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(4))
                .productivityRating(6.0)
                .cogTest("memory", 5.0)
                .build();
        CognitiveData c4 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .mood("mad")
                .productivityRating(0.0)
                .cogTest("speed", 9.0)
                .build();
        CognitiveData c5 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(2))
                .mood("sad")
                .productivityRating(6.0)
                .cogTest("speed", 1.0)
                .build();

        ArrayList<CognitiveData> data = new ArrayList<CognitiveData>();
        data.add(c1);
        data.add(c2);
        data.add(c3);
        data.add(c4);
        data.add(c5);

        // set the avg productivity for the moods
        this.avgProductivityMood = new double[]{10.0, (8.0 + 6.0) / 2, 0.0};

        this.data = data;
    }

    /**
     * sets the data to contain an empty test
     */
    public void setEmptyTest() {
        CognitiveData c1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .mood("happy")
                .productivityRating(10.0)
                .cogTest("attention", 9.0)
                .build();
        CognitiveData c2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .productivityRating(8.0)
                .cogTest("attention", 7.0)
                .build();
        CognitiveData c3 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(4))
                .mood("sad")
                .productivityRating(6.0)
                .cogTest("memory", 5.0)
                .build();
        CognitiveData c4 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .mood("mad")
                .productivityRating(0.0)
                .build();
        CognitiveData c5 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(2))
                .mood("sad")
                .productivityRating(6.0)
                .cogTest("speed", 1.0)
                .build();

        ArrayList<CognitiveData> data = new ArrayList<CognitiveData>();
        data.add(c1);
        data.add(c2);
        data.add(c3);
        data.add(c4);
        data.add(c5);

        // set the avg productivity for the moods
        this.avgProductivityTest = new double[]{10.0, 8.0, 6.0, 6.0};

        this.data = data;
    }

    /**
     * sets the data to contain gaps in cognitive data
     */
    public void setGap() {
        CognitiveData c1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .productivityRating(10.0)
                .cogTest("attention", 9.0)
                .build();
        CognitiveData c2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .productivityRating(8.0)
                .build();
        CognitiveData c3 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(4))
                .mood("sad")
                .cogTest("memory", 5.0)
                .build();
        CognitiveData c4 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .build();
        CognitiveData c5 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(2))
                .build();

        ArrayList<CognitiveData> data = new ArrayList<CognitiveData>();
        data.add(c1);
        data.add(c2);
        data.add(c3);
        data.add(c4);
        data.add(c5);

        // set the avg productivity for the moods and tests
        this.avgProductivityMood = new double[]{0.0};
        this.avgProductivityTest = new double[]{10.0, 0.0};

        this.data = data;
    }

    /**
     * sets the data to contain incomplete tests in cognitive data
     */
    public void setIncompleteTest() {
        CognitiveData c1 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(0))
                .productivityRating(10.0)
                .build();
        CognitiveData c2 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .productivityRating(8.0)
                .build();
        CognitiveData c3 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(4))
                .mood("sad")
                .build();
        CognitiveData c4 = new CognitiveData.CogBuilder(LocalDate.ofEpochDay(1))
                .build();

        ArrayList<CognitiveData> data = new ArrayList<CognitiveData>();
        data.add(c1);
        data.add(c2);
        data.add(c3);
        data.add(c4);

        // set the avg productivity for the moods and tests
        this.avgProductivityMood = new double[]{0.0};
        this.avgProductivityTest = new double[]{};

        this.data = data;
    }

    public double[] getAvgProductivityMood() { return this.avgProductivityMood; }
    public double[] getAvgProductivityTest() { return avgProductivityTest; }
}
