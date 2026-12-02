package use_case.LaTeXTranslation;

public class FunctionInputData extends LaTeXInputData {
    private final String function;
    private final double xMin;
    private final double xMax;

    public FunctionInputData(String name, String solid, String color,
                             String function, String xMin, String xMax) {
        // a function has no fill, same as FunctionEntity
        super(name, solid, color, null);
        this.function = function;
        this.xMin = Double.parseDouble(xMin);
        this.xMax = Double.parseDouble(xMax);
    }

    public String getFunction() {
        return function;
    }

    public double getXMin() {
        return xMin;
    }

    public double getXMax() {
        return xMax;
    }
}
