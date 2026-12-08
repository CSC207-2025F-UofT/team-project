package use_case;

import use_case.adopter_login.AdopterLoginDataAccessInterface;
import use_case.adopter_signup.AdopterSignupDataAccessInterface;

/**
 * Everything the app needs from adopter account storage.
 *
 * <p>Interface Segregation: each interactor still depends only on its own small
 * interface (signup needs existsByUsername + save, login needs existsByUsername + get).
 * This interface just groups them so the app setup (Main) can depend on ONE
 * abstraction and swap the storage (AWS API or CSV file) without changing anything else
 * (Dependency Inversion + Open/Closed).</p>
 *
 * <p>Implemented by ApiAdopterDataAccessObject (AWS) and FileAdopterDataAccessObject (CSV).</p>
 */
public interface AdopterDataAccessInterface
        extends AdopterSignupDataAccessInterface, AdopterLoginDataAccessInterface {
}
