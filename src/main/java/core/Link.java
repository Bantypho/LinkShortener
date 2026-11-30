
package core;

import java.time.LocalDateTime;

public class Link {
    private final String shortCode;
    private final String originalUrl;
    private final String ownerId;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;
    private int maxClicks;
    private int clicks;

    public Link(String shortCode, String originalUrl, String ownerId,
                LocalDateTime createdAt, LocalDateTime expiresAt, int maxClicks) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.maxClicks = maxClicks;
        this.clicks = 0;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public int getMaxClicks() {
        return maxClicks;
    }

    public int getClicks() {
        return clicks;
    }

    public void incrementClicks() {
        clicks++;
    }

    public void setMaxClicks(int maxClicks) {
        this.maxClicks = maxClicks;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt)
                || clicks >= maxClicks;
    }
}
