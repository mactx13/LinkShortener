package linkshortener.ui;

import linkshortener.service.BrowserService;
import linkshortener.service.LinkService;
import linkshortener.service.UserService;
import linkshortener.storage.StorageService;
import linkshortener.storage.StorageData;

import java.util.Scanner;

public class ConsoleMenu {

    private final Scanner scanner = new Scanner(System.in);

    private final LinkService linkService;
    private final UserService userService;
    private final BrowserService browserService = new BrowserService();
    private final StorageService storageService;

    public ConsoleMenu(
            LinkService linkService,
            UserService userService,
            StorageService storageService
    ) {
        this.linkService = linkService;
        this.userService = userService;
        this.storageService = storageService;
    }

    public void start() {

        boolean running = true;

        System.out.println("Добро пожаловать в Link Shortener!");

        while (running) {

            printMenu();

            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> createLink();
                case "2" -> showLinks();
                case "3" -> openLink();
                case "4" -> deleteLink();
                case "0" -> {
                    System.out.println("Завершение работы...");
                    running = false;
                }
                default -> System.out.println("Некорректный выбор. Попробуйте снова.");
            }

            System.out.println();
        }
    }

    private void createLink() {

        System.out.print("Введите исходный URL: ");
        String originalUrl = scanner.nextLine();

        System.out.print("Введите максимальное количество переходов: ");

        try {
            int maxClicks = Integer.parseInt(scanner.nextLine());

            var user = userService.getCurrentUser();

            var link = linkService.createLink(
                    originalUrl,
                    user.getId(),
                    maxClicks
            );
            saveData();

            System.out.println("Короткая ссылка успешно создана!");
            System.out.println("Короткая ссылка: " + link.getShortUrl());
            System.out.println("Исходный URL: " + link.getOriginalUrl());
            System.out.println("Максимум переходов: " + link.getMaxClicks());
            System.out.println("Действует до: " + link.getExpiresAt());

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: количество переходов должно быть целым числом.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }


    private void showLinks() {

        var user = userService.getCurrentUser();

        var links = linkService.getUserLinks(user.getId());

        if (links.isEmpty()) {
            System.out.println("У вас пока нет созданных ссылок.");
            return;
        }

        System.out.println("========== МОИ ССЫЛКИ ==========");

        for (var link : links) {

            System.out.println("Короткий URL: " + link.getShortUrl());
            System.out.println("Исходный URL: " + link.getOriginalUrl());
            System.out.println(
                    "Переходы: " + link.getClickCount()
                            + " / " + link.getMaxClicks()
            );
            System.out.println("Создана: " + link.getCreatedAt());
            System.out.println("Действует до: " + link.getExpiresAt());
            System.out.println("Активна: " + link.isActive());

            System.out.println("--------------------------------");
        }
    }

    private String extractId(String shortUrl) {
        String prefix = "clck.ru/";

        if (shortUrl == null || !shortUrl.startsWith(prefix)) {
            throw new IllegalArgumentException(
                    "Некорректный формат короткой ссылки."
            );
        }

        String id = shortUrl.substring(prefix.length());

        if (id.isBlank() || id.contains("/")) {
            throw new IllegalArgumentException(
                    "Некорректный формат короткой ссылки."
            );
        }

        return id;
    }

    private void openLink() {

        System.out.print("Введите короткую ссылку: ");
        String shortUrl = scanner.nextLine();

        try {
            String id = extractId(shortUrl);

            var originalUrl = linkService.resolveLink(id);

            if (originalUrl.isPresent()) {
                saveData();
                browserService.open(originalUrl.get());
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void deleteLink() {

        System.out.print("Введите короткую ссылку для удаления: ");
        String shortUrl = scanner.nextLine();

        try {
            String id = extractId(shortUrl);

            var user = userService.getCurrentUser();

            boolean deleted = linkService.deleteLink(id, user.getId());

            if (deleted) {
                saveData();
                System.out.println("Ссылка успешно удалена.");
            } else {
                System.out.println(
                        "Не удалось удалить ссылку. "
                                + "Возможно, она не существует или принадлежит другому пользователю."
                );
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void saveData() {

        StorageData data = new StorageData();

        data.setUserId(userService.getCurrentUser().getId());
        data.setLinks(linkService.getAllLinks());

        storageService.save(data);
    }

    private void printMenu() {
        // System.out.println("Сервис коротких ссылок");
        System.out.println("1. Создать короткую ссылку");
        System.out.println("2. Мои ссылки");
        System.out.println("3. Перейти по короткой ссылке");
        System.out.println("4. Удалить ссылку");
        System.out.println("0. Выход");
        // System.out.println("====================================");
    }
}