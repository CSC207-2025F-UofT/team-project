package data_access;

import entities.Passport;
import java.util.HashMap;
import java.util.Map;
import use_case.bucket_list.BucketListDataAccessInterface;
import use_case.stamp_dish.StampDishDataAccessInterface;

/**
 * Keeps passports in memory. Data is lost when the app closes. Temporary until a file-based
 * passport DAO is written.
 */
public class InMemoryPassportDataAccessObject
        implements BucketListDataAccessInterface, StampDishDataAccessInterface {
    private final Map<String, Passport> passports = new HashMap<>();

    @Override
    public Passport getPassport(String userId) {
        return passports.computeIfAbsent(userId, Passport::new);
    }

    @Override
    public void savePassport(Passport passport) {
        passports.put(passport.getUserId(), passport);
    }
}
