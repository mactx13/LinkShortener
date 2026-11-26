
package linkshortener.service;

import linkshortener.model.User;

import java.util.UUID;

public class UserService {

    private User currentUser;

    public User loadOrCreateUser(UUID savedUserId) {

        if (currentUser == null) {

            if (savedUserId != null) {
                currentUser = new User(savedUserId);
            } else {
                UUID userId = UUID.randomUUID();
                currentUser = new User(userId);
            }
        }

        return currentUser;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
