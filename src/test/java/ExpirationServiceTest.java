


import linkshortener.model.ShortLink;
import linkshortener.service.ExpirationService;
import linkshortener.service.LinkService;
import linkshortener.service.UserService;
import linkshortener.storage.StorageService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ExpirationServiceTest {

    @Test
    void shouldRemoveExpiredLinks() {

        LinkService linkService = new LinkService();
        UUID userId = UUID.randomUUID();
        StorageService storageService = new StorageService();
        UserService userService = new UserService();

        userService.loadOrCreateUser(userId);

        ExpirationService expirationService =
                new ExpirationService(
                        linkService,
                        storageService,
                        userService
                );

        // Создаём ссылку с датой двухдневной давности
        Instant oldDate = Instant.now().minusSeconds(172800);

        ShortLink expiredLink = linkService.createLink(
                "https://google.com",
                userId,
                10,
                oldDate
        );

        // Создаём обычную действующую ссылку
        ShortLink activeLink = linkService.createLink(
                "https://yandex.ru",
                userId,
                10
        );

        assertEquals(2, linkService.getUserLinks(userId).size());

        // Запускаем очистку вручную
        expirationService.removeExpiredLinks();

        assertEquals(1, linkService.getUserLinks(userId).size());
        assertEquals(
                activeLink.getId(),
                linkService.getUserLinks(userId).get(0).getId()
        );

        assertFalse(
                linkService.getUserLinks(userId)
                        .stream()
                        .anyMatch(link -> link.getId().equals(expiredLink.getId()))
        );

        expirationService.stop();
    }
}
