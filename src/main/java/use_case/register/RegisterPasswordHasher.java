
package use_case.register;

public interface RegisterPasswordHasher {
    String hash(String password);
}
