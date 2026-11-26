
package linkshortener.service;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import linkshortener.model.ShortLink;
import linkshortener.storage.StorageData;
import linkshortener.storage.StorageService;
import linkshortener.service.UserService;

public class ExpirationService {

    private final LinkService linkService;
    private final StorageService storageService;
    private final UserService userService;
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public ExpirationService(
            LinkService linkService,
            StorageService storageService,
            UserService userService
    ) {
        this.linkService = linkService;
        this.storageService = storageService;
        this.userService = userService;
    }

    public void start() {

        scheduler.scheduleAtFixedRate(
                this::removeExpiredLinks,
                0,
                1,
                TimeUnit.MINUTES
        );
    }

    public void removeExpiredLinks() {

        List<String> expiredIds = linkService.getExpiredLinkIds();

        for (String id : expiredIds) {
            linkService.removeLink(id);
        }

        if (!expiredIds.isEmpty()) {

            StorageData data = new StorageData();

            data.setUserId(userService.getCurrentUser().getId());
            data.setLinks(linkService.getAllLinks());

            storageService.save(data);

            System.out.println(
                    "Удалено просроченных ссылок: " + expiredIds.size()
            );
        }
    }

    public void stop() {
        scheduler.shutdown();
    }
}
