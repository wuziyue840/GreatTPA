package xyz.tolite.greatTPA.database.models;

import java.util.UUID;

public class HomeAdmin {
    private final int id;
    private final UUID ownerUUID;
    private final UUID adminUUID;
    private final long createdAt;

    public HomeAdmin(int id, UUID ownerUUID, UUID adminUUID, long createdAt) {
        this.id = id;
        this.ownerUUID = ownerUUID;
        this.adminUUID = adminUUID;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    public UUID getAdminUUID() {
        return adminUUID;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}

