package use_case.logout;

import org.junit.jupiter.api.Test;
import support.AccountTestData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogoutInteractorTest {
    @Test
    void clearsSessionBeforeNotifyingPresenter() {
        AccountTestData.Users users = new AccountTestData.Users();
        users.setCurrentUsername("William");
        boolean[] called = {false};
        new LogoutInteractor(users, output -> {
            called[0] = true;
            assertNull(users.getCurrentUsername());
            assertEquals("William", output.getUsername());
        }).execute();
        assertTrue(called[0]);
    }

    @Test
    void repeatedLogoutIsSafe() {
        AccountTestData.Users users = new AccountTestData.Users();
        new LogoutInteractor(users, output -> assertEquals("", output.getUsername())).execute();
        assertNull(users.getCurrentUsername());
    }
}
