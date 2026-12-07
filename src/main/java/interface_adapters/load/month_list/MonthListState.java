package interface_adapters.load.month_list;

import interface_adapters.DefaultViewstate;

import java.awt.*;

public class MonthListState extends DefaultViewstate {
    private String[] months;
    private final String monthInfoText = "Select Month";
    private final Dimension size = new Dimension(210, 32);

    public String[] getMonths() {
        return months;
    }

    public void setMonths(String[] months) {
        this.months = months;
    }

    public String getMonthInfoText() {
        return monthInfoText;
    }

    public Dimension getSize() {
        return size;
    }
}
