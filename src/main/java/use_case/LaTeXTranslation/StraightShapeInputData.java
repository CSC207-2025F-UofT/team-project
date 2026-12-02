package use_case.LaTeXTranslation;

import java.util.List;

public class StraightShapeInputData extends LaTeXInputData {
    private final List<String> points;

    public StraightShapeInputData(String name, String solid, String color, String fillColor,
                                  List<String> points) {
        super(name, solid, color, fillColor);
        this.points = points;
    }

    public List<String> getPoints() {
        return points;
    }
}