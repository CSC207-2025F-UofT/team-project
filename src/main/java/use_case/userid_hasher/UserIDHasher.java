package use_case.userid_hasher;

public interface UserIDHasher {
    String hash(String email, String salt);
}
