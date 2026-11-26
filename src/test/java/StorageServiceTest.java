
import linkshortener.model.ShortLink;
import linkshortener.storage.StorageData;
import linkshortener.storage.StorageService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

    class StorageServiceTest {

        @Test
        void shouldSaveAndLoadData() {

            StorageService storageService = new StorageService();

            UUID userId = UUID.randomUUID();
            Instant createdAt = Instant.now().minusSeconds(3600);

            ShortLink link = new ShortLink(
                    "aB123x",
                    "https://google.com",
                    userId,
                    10,
                    3,
                    createdAt,
                    createdAt.plusSeconds(86400),
                    true
            );

            StorageData data = new StorageData();
            data.setUserId(userId);
            data.getLinks().add(link);

            // Сохраняем данные
            storageService.save(data);

            // Загружаем данные
            StorageData loadedData = storageService.load();

            // Проверяем пользователя
            assertEquals(userId, loadedData.getUserId());

            // Проверяем количество ссылок
            assertEquals(1, loadedData.getLinks().size());

            ShortLink loadedLink = loadedData.getLinks().get(0);

            // Проверяем восстановленные поля
            assertEquals("aB123x", loadedLink.getId());
            assertEquals("https://google.com", loadedLink.getOriginalUrl());
            assertEquals(userId, loadedLink.getUserId());
            assertEquals(10, loadedLink.getMaxClicks());
            assertEquals(3, loadedLink.getClickCount());
            assertEquals(createdAt, loadedLink.getCreatedAt());
            assertEquals(createdAt.plusSeconds(86400), loadedLink.getExpiresAt());
            assertTrue(loadedLink.isActive());
        }
    }