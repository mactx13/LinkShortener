package linkshortener.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

public class ShortLink {

    private String id;
    private String originalUrl;
    private UUID userId;

    private int maxClicks;
    private int clickCount;

    private Instant createdAt;
    private Instant expiresAt;

    private boolean active;


    public ShortLink(
            String id,
            String originalUrl,
            UUID userId,
            int maxClicks
    ) {
        this(id, originalUrl, userId, maxClicks, Instant.now());
    }

    public ShortLink(
            String id,
            String originalUrl,
            UUID userId,
            int maxClicks,
            Instant createdAt
    ) {
        this.id = id;
        this.originalUrl = originalUrl;
        this.userId = userId;
        this.maxClicks = maxClicks;

        this.clickCount = 0;
        this.createdAt = createdAt;
        this.expiresAt = createdAt.plusSeconds(86400);
        this.active = true;
    }

    @JsonCreator
    public ShortLink(
            @JsonProperty("id") String id,
            @JsonProperty("originalUrl") String originalUrl,
            @JsonProperty("userId") UUID userId,
            @JsonProperty("maxClicks") int maxClicks,
            @JsonProperty("clickCount") int clickCount,
            @JsonProperty("createdAt") Instant createdAt,
            @JsonProperty("expiresAt") Instant expiresAt,
            @JsonProperty("active") boolean active
    ) {
        this.id = id;
        this.originalUrl = originalUrl;
        this.userId = userId;
        this.maxClicks = maxClicks;
        this.clickCount = clickCount;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.active = active;
    }

    @JsonIgnore
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    @JsonIgnore
    public boolean isClickLimitReached() {
        return clickCount >= maxClicks;
    }

    public void registerClick() {
        if (active && !isExpired() && !isClickLimitReached()) {
            clickCount++;
        }
    }

    public void deactivate() {
        active = false;
    }

    public String getId() {
        return id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public UUID getUserId() {
        return userId;
    }

    public int getMaxClicks() {
        return maxClicks;
    }

    public int getClickCount() {
        return clickCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public boolean isActive() {
        return active;
    }
    @JsonIgnore
    public String getShortUrl() { return "clck.ru/" + id; }
}

