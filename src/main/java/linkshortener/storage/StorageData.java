package linkshortener.storage;

import linkshortener.model.ShortLink;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StorageData {

    private UUID userId;
    private List<ShortLink> links = new ArrayList<>();

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public List<ShortLink> getLinks() {
        return links;
    }

    public void setLinks(List<ShortLink> links) {
        this.links = links;
    }
}