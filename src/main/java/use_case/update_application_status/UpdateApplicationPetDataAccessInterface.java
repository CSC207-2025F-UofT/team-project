package use_case.update_application_status;

import entity.Pet;

/** Data access the update application use case needs for pets. */
public interface UpdateApplicationPetDataAccessInterface {
    /** Returns the pet with the given id, or null if there is none. */
    Pet findById(String id);

    /** Saves changes to an existing pet and returns whether it was found. */
    boolean update(Pet pet);
}
