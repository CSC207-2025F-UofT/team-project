package use_case.LaTeXTranslation;

public abstract class LaTeXInputData {
    private final String name;
    private final String solid;
    private final String color;
    private final String fillColor;

    public LaTeXInputData(String name, String solid, String color, String fillColor) {
        this.name = name;
        this.solid = solid;
        this.color = color;
        this.fillColor = fillColor;
    }

    public String getName() {
        return name;
    }

    public String getSolid() {
        return solid;
    }

    public String getColor() {
        return color;
    }

    public String getFillColor() {
        return fillColor;
    }
}