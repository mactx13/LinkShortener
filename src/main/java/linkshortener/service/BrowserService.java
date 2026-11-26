package linkshortener.service;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

public class BrowserService {

    public void open(String url) {

        if (!Desktop.isDesktopSupported()) {
            System.out.println("Ошибка: открытие браузера не поддерживается.");
            return;
        }

        Desktop desktop = Desktop.getDesktop();

        if (!desktop.isSupported(Desktop.Action.BROWSE)) {
            System.out.println("Ошибка: действие BROWSE не поддерживается.");
            return;
        }

        try {
            desktop.browse(new URI(url));
            System.out.println("Ссылка открыта в браузере.");

        } catch (Exception e) {
            System.out.println("Не удалось открыть ссылку: " + e.getMessage());
        }
    }
}