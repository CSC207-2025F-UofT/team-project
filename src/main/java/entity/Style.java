package entity;

public class Style {
    private RGBColor fillColor;
    private RGBColor lineColor;
    private String solid;
    private String name;

    public Style(String n, String s, String c, String fc) {
        this.fillColor = (fc == null) ? null : new RGBColor(fc);
        this.lineColor = new RGBColor(c);
        this.solid = s;
        this.name = n;
    }

    public RGBColor getLineColor() {
        return this.lineColor;
    }

    public String getSolid() {
        return solid;
    }

    public String getName() {
        return name;
    }

    public RGBColor getFillColor() {
        return fillColor;
    }
}
