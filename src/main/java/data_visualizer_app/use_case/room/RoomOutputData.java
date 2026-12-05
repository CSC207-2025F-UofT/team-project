package data_visualizer_app.use_case.room;

import java.util.List;

public class RoomOutputData
{
    private final List<Double> trendLineCoefficients;

    public RoomOutputData(List<Double> trendLineCoefficients)
    {
        this.trendLineCoefficients = trendLineCoefficients;
    }

    public List<Double> getTrendLineCoefficients()
    {
        return this.trendLineCoefficients;
    }
}
