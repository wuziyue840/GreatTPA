package xyz.tolite.greatTPA.database.models;

import java.util.UUID;

public class HomeWhitelistEntry {
    private final int id;
    private final UUID ownerUUID;
    private final UUID targetUUID;
    private final String homeName;
    private final long createdAt;

    public HomeWhitelistEntry(int id, UUID ownerUUID, UUID targetUUID, String homeName, long createdAt) {
        this.id = id;
        this.ownerUUID = ownerUUID;
        this.targetUUID = targetUUID;
        this.homeName = homeName;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    public UUID getTargetUUID() {
        return targetUUID;
    }

    public String getHomeName() {
        return homeName;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}

