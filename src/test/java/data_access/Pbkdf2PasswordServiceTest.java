package data_access;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Pbkdf2PasswordServiceTest {
    private final Pbkdf2PasswordService passwords = new Pbkdf2PasswordService();

    @Test
    void samePasswordGetsDifferentSaltsAndBothHashesVerify() {
        String first = passwords.hash("example-password");
        String second = passwords.hash("example-password");
        assertNotEquals(first, second);
        assertFalse(first.contains("example-password"));
        assertTrue(passwords.matches("example-password", first));
        assertTrue(passwords.matches("example-password", second));
        assertFalse(passwords.matches("wrong-password", first));
    }

    @Test
    void malformedOrUnsupportedHashesAreRejected() {
        for (String value : new String[] {"", "plain-password", "other:600000:AAAA:AAAA",
                "pbkdf2-sha256:bad:AAAA:AAAA", "pbkdf2-sha256:1:AAAA:AAAA",
                "pbkdf2-sha256:600000:!:!", "pbkdf2-sha256:600000:AAAA:AAAA"}) {
            assertFalse(passwords.matches("example-password", value));
        }
        assertFalse(passwords.matches(null, "hash"));
        assertFalse(passwords.matches("example-password", null));
    }
}
