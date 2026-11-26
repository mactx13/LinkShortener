
package linkshortener;

import linkshortener.service.ExpirationService;
import linkshortener.service.LinkService;
import linkshortener.service.UserService;
import linkshortener.storage.StorageData;
import linkshortener.storage.StorageService;
import linkshortener.ui.ConsoleMenu;

public class Main {

    public static void main(String[] args) {

        // Создаём хранилище и загружаем данные
        StorageService storageService = new StorageService();
        StorageData storageData = storageService.load();

        // Восстанавливаем ссылки
        LinkService linkService = new LinkService();
        linkService.loadLinks(storageData.getLinks());

        // Восстанавливаем пользователя
        UserService userService = new UserService();
        userService.loadOrCreateUser(storageData.getUserId());

        // Запускаем автоматическую очистку
        ExpirationService expirationService =
                new ExpirationService(
                        linkService,
                        storageService,
                        userService
                );

        expirationService.start();

        ConsoleMenu consoleMenu =
                new ConsoleMenu(linkService, userService, storageService);

        try {
            consoleMenu.start();
        } finally {
            expirationService.stop();
            System.out.println("Сервис остановлен.");
        }
    }
}
