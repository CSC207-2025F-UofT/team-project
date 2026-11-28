package use_case.update_application_status;

import java.util.List;

import entity.Application;

/** Data access the update application use case needs for applications. */
public interface UpdateApplicationDataAccessInterface {
    /** Returns the application with the given id, or null if there is none. */
    Application getApplicationById(String applicationId);

    /**
     * Returns every application for one pet, from every adopter.
     * @param petId the pet's id
     * @return the pet's applications, empty if there are none
     */
    List<Application> getApplicationsByPet(String petId);

    /** Saves the application, replacing any older copy. */
    void save(Application application);
}
