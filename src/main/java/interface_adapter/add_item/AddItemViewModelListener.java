package interface_adapter.add_item;

public interface AddItemViewModelListener {
    void itemSaved();

    void saveFailed(String errorMessage);
}
