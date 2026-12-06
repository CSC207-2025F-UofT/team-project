package use_case.packing_checklist;

import entity.PackingItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GetPackingItemsOutputData {

    private final List<PackingItem> items;

    public GetPackingItemsOutputData(List<PackingItem> items) {
        this.items = new ArrayList<>();

        for (PackingItem item : items) {
            this.items.add(new PackingItem(
                    item.getItemId(),
                    item.getTripId(),
                    item.getName(),
                    item.getQuantity(),
                    item.isPacked()
            ));
        }
    }

    public List<PackingItem> getItems() {
        List<PackingItem> result = new ArrayList<>();

        for (PackingItem item : items) {
            result.add(new PackingItem(
                    item.getItemId(),
                    item.getTripId(),
                    item.getName(),
                    item.getQuantity(),
                    item.isPacked()
            ));
        }

        return Collections.unmodifiableList(result);
    }
}
