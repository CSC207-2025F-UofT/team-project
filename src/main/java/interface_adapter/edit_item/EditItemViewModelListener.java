package interface_adapter.edit_item;

public interface EditItemViewModelListener {
    void itemSaved();

    void saveFailed(String errorMessage);
}
