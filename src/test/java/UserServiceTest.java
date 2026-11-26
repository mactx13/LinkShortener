

import linkshortener.service.UserService;
import org.junit.jupiter.api.Test;
import linkshortener.model.User;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    @Test
    void shouldCreateUser() {

        UserService userService = new UserService();

        User user = userService.loadOrCreateUser(null);

        assertNotNull(user);
        assertNotNull(user.getId());
    }

    @Test
    void shouldReturnSameUser() {

        UserService userService = new UserService();

        User firstUser = userService.loadOrCreateUser(null);
        User secondUser = userService.loadOrCreateUser(null);

        assertSame(firstUser, secondUser);
    }

    @Test
    void shouldRestoreUser() {

        UserService userService = new UserService();

        UUID savedUserId = UUID.randomUUID();

        User user = userService.loadOrCreateUser(savedUserId);

        assertNotNull(user);
        assertEquals(savedUserId, user.getId());
    }
}
