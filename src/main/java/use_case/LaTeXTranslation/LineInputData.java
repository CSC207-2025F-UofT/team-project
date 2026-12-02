package use_case.LaTeXTranslation;

import java.util.List;

public class LineInputData extends LaTeXInputData {
    private final List<String> endPoints;
    private final List<String> midPoints;

    public LineInputData(String name, String solid, String color,
                         List<String> endPoints, List<String> midPoints) {
        // a line has no fill, same as LineEntity
        super(name, solid, color, null);
        this.endPoints = endPoints;
        this.midPoints = midPoints;
    }

    public List<String> getEndPoints() {
        return endPoints;
    }

    public List<String> getMidPoints() {
        return midPoints;
    }
}
