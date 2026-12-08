package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserTest {
    @Test
    void accountExposesNameAndEncodedCredential() {
        User user = new UserFactory().create("William", "encoded-hash");
        assertEquals("William", user.getName());
        assertEquals("encoded-hash", user.getPasswordHash());
    }

    @Test
    void accountRequiresBothFields() {
        assertThrows(IllegalArgumentException.class, () -> new User("", "hash"));
        assertThrows(IllegalArgumentException.class, () -> new User(null, "hash"));
        assertThrows(IllegalArgumentException.class, () -> new User("William", ""));
        assertThrows(IllegalArgumentException.class, () -> new User("William", null));
    }
}
