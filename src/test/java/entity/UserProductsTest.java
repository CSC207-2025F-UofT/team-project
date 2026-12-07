package entity;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static entity.TestProducts.product;
import static entity.TestProducts.products;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserProductsTest {

    @Test
    void outfitProductsKeepTheOrderTheyWereAdded() {
        User user = new UserFactory().register("alice", "abc");
        user.saveProduct(product("p2"));
        user.saveProduct(product("p1"));

        assertEquals("p2", user.getSavedProducts().get(0).getId());
        assertEquals("p1", user.getSavedProducts().get(1).getId());
    }

    @Test
    void productMatchesByIdEvenIfOtherDetailsChanged() {
        User user = new UserFactory().register("alice", "abc");
        Product original = Product.builder().id("p1").title("Scarf").build();
        user.saveProduct(original);

        user.saveProduct(Product.builder().id("p1").title("Scarf (on sale)").build());

        assertEquals(1, user.getSavedProducts().size());
        assertSame(original, user.getSavedProducts().get(0));
        user.unsaveProduct("p1");
        assertFalse(user.productIsSaved("p1"));
    }

    @Test
    void returnedProductListIsACopy() {
        User user = new UserFactory().register("alice", "abc");
        user.saveProduct(product("p1"));

        user.getSavedProducts().clear();

        assertTrue(user.productIsSaved("p1"));
    }

    @Test
    void reconstitutedUserHoldsTheGivenProducts() {
        User user = new UserFactory().reconstitute("bob", "pw",
                Map.of("Party", products("a", "b")));

        assertEquals(Set.of("a", "b"), user.getOutfitItemIds("Party"));
        assertEquals(List.of("a", "b"), List.of(
                user.getOutfitProducts("Party").get(0).getId(),
                user.getOutfitProducts("Party").get(1).getId()));
        assertTrue(user.getSavedProducts().isEmpty());
    }

    @Test
    void nullProductOrIdIsRejected() {
        User user = new UserFactory().register("alice", "abc");

        assertThrows(IllegalArgumentException.class, () -> user.saveProduct(null));
        assertThrows(IllegalArgumentException.class,
                () -> user.saveProduct(Product.builder().build()));
    }

    @Test
    void addingToMissingOutfitThrows() {
        User user = new UserFactory().register("alice", "abc");

        assertThrows(IllegalArgumentException.class,
                () -> user.addProductToOutfit("Nope", product("p1")));
    }
}
