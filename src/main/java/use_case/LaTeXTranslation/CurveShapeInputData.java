package use_case.LaTeXTranslation;

public class CurveShapeInputData extends LaTeXInputData {
    private final String origin;
    private final String xRadius;
    private final String yRadius;
    private final String degree;

    public CurveShapeInputData(String name, String solid, String color, String fillColor,
                               String origin,
                               String xRadius, String yRadius, String degree) {
        super(name, solid, color, fillColor);
        this.origin = origin;
        this.xRadius = xRadius;
        this.yRadius = yRadius;
        this.degree = degree;
    }

    public String getOrigin() {
        return origin;
    }

    public String getXRadius() {
        return xRadius;
    }


    public String getYRadius() {
        return yRadius;
    }

    public String getDegree() {
        return degree;
    }
}