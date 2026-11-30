package use_case.edit_item;

import entity.PantryItem;
import entity.Quantity;
import entity.Unit;
import use_case.HistoryDataAccessInterface;
import use_case.PantryDataAccessInterface;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

// import entity.EventType;
// import entity.PantryEvent;
// import java.util.UUID;

public class EditItemInteractor implements EditItemInputBoundary {
    private final PantryDataAccessInterface pantryDataAccessObject;
    private final EditItemOutputBoundary editItemPresenter;
    private final HistoryDataAccessInterface historyDataAccessObject;

    public EditItemInteractor(PantryDataAccessInterface pantryDataAccessObject,
                              EditItemOutputBoundary editItemPresenter,
                              HistoryDataAccessInterface historyDataAccessObject) {
        this.pantryDataAccessObject = pantryDataAccessObject;
        this.editItemPresenter = editItemPresenter;
        this.historyDataAccessObject = historyDataAccessObject;
    }

    @Override
    public void execute(EditItemInputData inputData) {
        final String itemId = inputData.getItemId();
        if (!pantryDataAccessObject.existsById(itemId)) {
            editItemPresenter.prepareFailView("This item is no longer in the pantry.");
            return;
        }

        final String name = inputData.getName().trim();
        if (name.isEmpty()) {
            editItemPresenter.prepareFailView("Enter an item name.");
            return;
        }

        if (name.contains(",") || name.contains("\"")
                || name.contains("\n") || name.contains("\r")) {
            editItemPresenter.prepareFailView(
                    "Item names cannot contain commas, double quotes, or line breaks.");
            return;
        }

        final int amount;
        try {
            amount = Integer.parseInt(inputData.getAmount().trim());
        } catch (NumberFormatException exception) {
            editItemPresenter.prepareFailView("Enter a valid whole number for the quantity.");
            return;
        }

        if (amount <= 0) {
            editItemPresenter.prepareFailView("Quantity must be greater than zero.");
            return;
        }

        final Unit unit = inputData.getUnit();
        if (unit == null) {
            editItemPresenter.prepareFailView("Select a unit.");
            return;
        }

        final String expiryText = inputData.getExpiryDate().trim();
        final LocalDate expiryDate;
        try {
            expiryDate = expiryText.isEmpty() ? null
                    : LocalDate.parse(expiryText, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException exception) {
            editItemPresenter.prepareFailView(
                    "Enter a valid expiry date in YYYY-MM-DD format, or leave it blank.");
            return;
        }

        final PantryItem item = pantryDataAccessObject.getById(itemId);
        final Quantity quantity = new Quantity(amount, unit);
        item.editPantryItem(name, quantity, expiryDate);

        try {
            pantryDataAccessObject.save(item);
        } catch (UncheckedIOException exception) {
            editItemPresenter.prepareFailView(
                    "Could not save the changes to the pantry file.");
            return;
        }

        // Enable this block and the history imports once EventType.EDITED exists.
        // final PantryEvent edit = new PantryEvent(
        //         UUID.randomUUID().toString(),
        //         item.getId(),
        //         item.getName(),
        //         item.getQuantity(),
        //         EventType.EDITED,
        //         LocalDate.now());
        // historyDataAccessObject.record(edit);

        editItemPresenter.prepareSuccessView();
    }
}
