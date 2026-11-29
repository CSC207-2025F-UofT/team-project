package data_access;

import entity.Item;
import entity.Pet;
import use_case.adopt_pet.AdoptPetDataAccessInterface;
import use_case.interact_with_pet.PetDataAccessInterface;
import use_case.play_with_pet.PlayWithPetDataAccessInterface;
import use_case.purchase_pet_item.PurchasePetItemDataAccessInterface;
import use_case.use_pet_item.UsePetItemDataAccessInterface;

public class StoredPetDataAccessObject
        implements PetDataAccessInterface,
        AdoptPetDataAccessInterface,
        PlayWithPetDataAccessInterface,
        UsePetItemDataAccessInterface {

    private final FileBudgetDataAccessObject store;
    private final PurchasePetItemDataAccessInterface itemCatalogue;

    public StoredPetDataAccessObject(
            FileBudgetDataAccessObject store,
            PurchasePetItemDataAccessInterface itemCatalogue) {
        this.store = store;
        this.itemCatalogue = itemCatalogue;
    }

    @Override
    public Pet findByOwnerUsername(String username) {
        return store.findPetByOwnerUsername(username);
    }

    @Override
    public void save(Pet pet) {
        store.savePet(pet);
    }

    @Override
    public Item findItemById(String itemId) {
        return itemCatalogue.findItemById(itemId);
    }

    @Override
    public int getPetItemQuantity(String username, String itemId) {
        return store.getPetItemQuantity(username, itemId);
    }

    @Override
    public int savePetAndConsumeItem(Pet updatedPet, String itemId) {
        return store.savePetAndConsumeItem(updatedPet, itemId);
    }
}