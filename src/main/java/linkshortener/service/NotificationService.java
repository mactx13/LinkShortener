
package linkshortener.service;

public class NotificationService {

    public void linkNotFound() {
        System.out.println("Ошибка: ссылка не найдена.");
    }

    public void linkExpired() {
        System.out.println("Срок действия ссылки истёк.");
    }

    public void clickLimitReached() {
        System.out.println("Лимит переходов по ссылке исчерпан.");
    }

    public void linkDeactivated() {
        System.out.println("Ссылка деактивирована.");
    }

    public void linkCreated(String shortUrl) {
        System.out.println("Короткая ссылка создана: " + shortUrl);
    }

    public void linkDeleted() {
        System.out.println("Ссылка успешно удалена.");
    }
}
