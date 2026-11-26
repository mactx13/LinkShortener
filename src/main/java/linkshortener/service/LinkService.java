
package linkshortener.service;

import linkshortener.model.ShortLink;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Optional;
import java.time.Instant;

public class LinkService {

    private final Map<String, ShortLink> links = new HashMap<>();

    private final LinkGenerator linkGenerator = new LinkGenerator();

    private final NotificationService notificationService =
            new NotificationService();

    public ShortLink createLink(String originalUrl, UUID userId, int maxClicks) {

        if (maxClicks <= 0) {
            throw new IllegalArgumentException(
                    "Количество переходов должно быть больше нуля"
            );
        }
        validateUrl(originalUrl);
        String id = linkGenerator.generateUniqueId(links.keySet());

        ShortLink shortLink = new ShortLink(
                id,
                originalUrl,
                userId,
                maxClicks
        );

        links.put(id, shortLink);

        return shortLink;
    }

    public ShortLink createLink(
            String originalUrl,
            UUID userId,
            int maxClicks,
            Instant createdAt
    ) {

        if (maxClicks <= 0) {
            throw new IllegalArgumentException(
                    "Количество переходов должно быть больше нуля"
            );
        }
        validateUrl(originalUrl);
        String id = linkGenerator.generateUniqueId(links.keySet());

        ShortLink shortLink = new ShortLink(
                id,
                originalUrl,
                userId,
                maxClicks,
                createdAt
        );

        links.put(id, shortLink);

        return shortLink;
    }

    public List<ShortLink> getUserLinks(UUID userId) {

        List<ShortLink> userLinks = new ArrayList<>();

        for (ShortLink link : links.values()) {
            if (link.getUserId().equals(userId)) {
                userLinks.add(link);
            }
        }

        return userLinks;
    }

    public boolean deleteLink(String id, UUID userId) {

        ShortLink link = links.get(id);

        if (link == null || !link.getUserId().equals(userId)) {
            return false;
        }

        links.remove(id);

        return true;
    }



    public Optional<String> resolveLink(String id) {

        ShortLink link = links.get(id);

        if (link == null) {
            notificationService.linkNotFound();
            return Optional.empty();
        }

        if (link.isExpired()) {
            notificationService.linkExpired();
            return Optional.empty();
        }

        if (!link.isActive()) {
            notificationService.linkDeactivated();
            return Optional.empty();
        }

        if (link.isClickLimitReached()) {
            notificationService.clickLimitReached();
            return Optional.empty();
        }

        link.registerClick();

        return Optional.of(link.getOriginalUrl());
    }

    public List<String> getExpiredLinkIds() {

        List<String> expiredIds = new ArrayList<>();

        for (ShortLink link : links.values()) {
            if (link.isExpired()) {
                expiredIds.add(link.getId());
            }
        }

        return expiredIds;
    }

    public List<ShortLink> getAllLinks() {
        return new ArrayList<>(links.values());
    }

    // Восстановление ссылок из хранилища
    public void loadLinks(List<ShortLink> loadedLinks) {

        links.clear();

        for (ShortLink link : loadedLinks) {
            links.put(link.getId(), link);
        }
    }

    private void validateUrl(String originalUrl) {

        if (originalUrl == null || originalUrl.isBlank()) {
            throw new IllegalArgumentException("URL не может быть пустым.");
        }

        try {
            URI uri = new URI(originalUrl);

            if (uri.getScheme() == null ||
                    (!uri.getScheme().equalsIgnoreCase("http") &&
                            !uri.getScheme().equalsIgnoreCase("https")) ||
                    uri.getHost() == null) {

                throw new IllegalArgumentException("Некорректный URL.");
            }

        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Некорректный URL.");
        }
    }

    public void removeLink(String id) {
        links.remove(id);
    }
}
