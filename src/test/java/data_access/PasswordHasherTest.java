
package data_access;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void correctPassword() {
        String hash = hasher.hash("Test12345");

        assertTrue(hasher.verify("Test12345", hash));
    }

    @Test
    void incorrectPassword() {
        String hash = hasher.hash("Test12345");

        assertFalse(hasher.verify("WrongPassword", hash));
    }

    @Test
    void passwordIsNotStoredAsPlaintext() {
        String hash = hasher.hash("Test12345");

        assertNotEquals("Test12345", hash);
    }

    @Test
    void samePasswordProducesDifferentHashes() {
        String hash1 = hasher.hash("Test12345");
        String hash2 = hasher.hash("Test12345");

        assertNotEquals(hash1, hash2);
    }

    @Test
    void invalidHash() {
        assertFalse(hasher.verify("Test12345", "invalid"));
    }

    @Test
    void nullHash() {
        assertFalse(hasher.verify("Test12345", null));
    }
}
