package org.example.cocktailcraft.use_case.profile;

import org.example.cocktailcraft.entity.Cocktail;

public interface ProfileCatalogDataAccessInterface {

    Cocktail get(String cocktailId);
}
