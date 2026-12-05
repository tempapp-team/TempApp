
package com.tempapp.dto;

import java.time.OffsetDateTime;

public class TelegramLinkResponse {

    private String link;
    private OffsetDateTime expiresAt;

    public TelegramLinkResponse() {
    }

    public TelegramLinkResponse(String link, OffsetDateTime expiresAt) {
        this.link = link;
        this.expiresAt = expiresAt;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public OffsetDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(OffsetDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
