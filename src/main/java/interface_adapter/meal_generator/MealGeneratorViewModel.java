package interface_adapter.meal_generator;

import java.util.List;

public final class MealGeneratorViewModel {
    private String tableTitle = "Generated portions";
    private String status = "";
    private List<Row> rows = List.of();

    public String getTableTitle() {
        return tableTitle;
    }

    public String getStatus() {
        return status;
    }

    public List<Row> getRows() {
        return rows;
    }

    void setResult(String title, String status, List<Row> rows) {
        tableTitle = title;
        this.status = status;
        this.rows = List.copyOf(rows);
    }

    public static final class Row {
        public final String ingredient;
        public final String amount;
        public final String calories;

        Row(String ingredient, String amount, String calories) {
            this.ingredient = ingredient;
            this.amount = amount;
            this.calories = calories;
        }
    }
}
