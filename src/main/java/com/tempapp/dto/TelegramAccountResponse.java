package com.tempapp.dto;

import java.time.OffsetDateTime;

public class TelegramAccountResponse {

    private boolean linked;
    private String username;
    private OffsetDateTime linkedAt;

    public TelegramAccountResponse() {
    }

    public TelegramAccountResponse(
            boolean linked,
            String username,
            OffsetDateTime linkedAt
    ) {
        this.linked = linked;
        this.username = username;
        this.linkedAt = linkedAt;
    }

    public boolean isLinked() {
        return linked;
    }

    public void setLinked(boolean linked) {
        this.linked = linked;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public OffsetDateTime getLinkedAt() {
        return linkedAt;
    }

    public void setLinkedAt(OffsetDateTime linkedAt) {
        this.linkedAt = linkedAt;
    }
}