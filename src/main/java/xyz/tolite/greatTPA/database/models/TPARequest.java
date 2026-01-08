package xyz.tolite.greatTPA.database.models;

import java.util.UUID;

public class TPARequest {
    private int id;
    private final UUID senderUUID;
    private final UUID receiverUUID;
    private final RequestType requestType;
    private final long createdAt;
    private long expiresAt;
    private RequestStatus status;
    private String homeName;
    private UUID homeOwnerUUID;

    public enum RequestType {
        TPA, TPAHERE, TPAHOME
    }

    public enum RequestStatus {
        PENDING, ACCEPTED, DENIED, EXPIRED, CANCELLED
    }

    public TPARequest(UUID senderUUID, UUID receiverUUID, RequestType requestType, long createdAt) {
        this.senderUUID = senderUUID;
        this.receiverUUID = receiverUUID;
        this.requestType = requestType;
        this.createdAt = createdAt;
        this.status = RequestStatus.PENDING;
    }

    // Getter 和 Setter 方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public UUID getSenderUUID() { return senderUUID; }
    public UUID getReceiverUUID() { return receiverUUID; }
    public RequestType getRequestType() { return requestType; }
    public long getCreatedAt() { return createdAt; }
    public long getExpiresAt() { return expiresAt; }
    public void setExpiresAt(long expiresAt) { this.expiresAt = expiresAt; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public String getHomeName() { return homeName; }
    public void setHomeName(String homeName) { this.homeName = homeName; }
    public UUID getHomeOwnerUUID() { return homeOwnerUUID; }
    public void setHomeOwnerUUID(UUID homeOwnerUUID) { this.homeOwnerUUID = homeOwnerUUID; }
}
