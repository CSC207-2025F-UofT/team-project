package data.user;

import entity.Product;
import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static entity.TestProducts.product;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CosmosUserDataBaseTest {
    private final UserFactory userFactory = new UserFactory();
    private final FakeCatalog catalog = new FakeCatalog();

    @Test
    void userSurvivesRoundTrip() {
        User user = userFactory.register("alice", "secret");
        user.saveProduct(product("p1"));
        user.addOutfit("Summer");
        catalog.products.add(product("p1"));

        User loaded = CosmosUserDataBase.fromDocument(
                CosmosUserDataBase.toDocument(user), userFactory, catalog);

        assertEquals("alice", loaded.getUsername());
        assertEquals("secret", loaded.getPassword());
        assertEquals(Set.of("Saved", "Summer"), loaded.getOutfitNames());
        assertEquals(Set.of("p1"), loaded.getSavedItemIDs());
        assertTrue(loaded.getOutfitItemIds("Summer").isEmpty());
    }

    @Test
    void documentStoresOnlyProductIds() {
        User user = userFactory.register("alice", "secret");
        user.saveProduct(Product.builder().id("p1").title("Red scarf").build());

        assertEquals("p1", CosmosUserDataBase.toDocument(user)
                .path("outfits").path("Saved").get(0).asText());
    }

    @Test
    void loadingFillsOutfitsWithCatalogProducts() {
        User user = userFactory.register("alice", "secret");
        user.addOutfit("Summer");
        user.addProductToOutfit("Summer", product("p1"));
        user.saveProduct(product("p1"));
        Product catalogProduct = Product.builder().id("p1").title("Red scarf").build();
        catalog.products.add(catalogProduct);

        User loaded = CosmosUserDataBase.fromDocument(
                CosmosUserDataBase.toDocument(user), userFactory, catalog);

        assertSame(catalogProduct, loaded.getOutfitProducts("Summer").get(0));
        assertSame(catalogProduct, loaded.getSavedProducts().get(0));
        assertEquals(1, catalog.lookups);
        assertEquals(List.of("p1"), catalog.lastRequested);
    }

    @Test
    void storedIdsMissingFromCatalogAreDropped() {
        User user = userFactory.register("alice", "secret");
        user.saveProduct(product("p1"));
        user.saveProduct(product("gone"));
        catalog.products.add(product("p1"));

        User loaded = CosmosUserDataBase.fromDocument(
                CosmosUserDataBase.toDocument(user), userFactory, catalog);

        assertEquals(Set.of("p1"), loaded.getSavedItemIDs());
    }

    @Test
    void userWithNoProductsSkipsTheLookup() {
        User loaded = CosmosUserDataBase.fromDocument(
                CosmosUserDataBase.toDocument(userFactory.register("alice", "secret")),
                userFactory, catalog);

        assertTrue(loaded.getSavedProducts().isEmpty());
        assertEquals(0, catalog.lookups);
    }

    @Test
    void documentStoresPassword() {
        assertEquals("secret", CosmosUserDataBase.toDocument(userFactory.register("alice", "secret"))
                .path("password").asText());
    }

    @Test
    void documentIdIsTheUsername() {
        assertEquals("alice", CosmosUserDataBase.toDocument(userFactory.register("alice", "secret"))
                .path("id").asText());
    }

    private static final class FakeCatalog implements ProductLookup {
        final List<Product> products = new ArrayList<>();
        List<String> lastRequested = List.of();
        int lookups;

        @Override
        public List<Product> findProductsByIds(Collection<String> productIds) {
            lookups++;
            lastRequested = new ArrayList<>(productIds);
            List<Product> found = new ArrayList<>();
            for (Product product : products) {
                if (productIds.contains(product.getId())) {
                    found.add(product);
                }
            }
            return found;
        }
    }
}
