package use_case.shopping_list;

public class CreateListInputData {
    private final String listName;

    public CreateListInputData(String listName) {
        this.listName = listName;
    }

    public String getListName() {
        return listName;
    }
}
