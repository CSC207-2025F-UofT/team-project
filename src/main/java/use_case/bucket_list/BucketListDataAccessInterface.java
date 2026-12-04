package use_case.bucket_list;

import entities.Passport;

/** Passport storage used when reading or changing a user's saved dishes. */
public interface BucketListDataAccessInterface {
    Passport getPassport(String userId);

    void savePassport(Passport passport);
}
