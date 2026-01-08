package xyz.tolite.greatTPA.managers;

import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.DatabaseManager;
import xyz.tolite.greatTPA.database.models.PlayerData;
import xyz.tolite.greatTPA.database.models.TPARequest;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RequestManager {

    private final GreatTPA plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, List<TPARequest>> pendingRequests;
    private final Map<UUID, PlayerData> playerDataCache;

    public RequestManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.databaseManager = plugin.getDatabaseManager();
        this.pendingRequests = new ConcurrentHashMap<>();
        this.playerDataCache = new ConcurrentHashMap<>();
    }

    public boolean createRequest(TPARequest request) {
        UUID receiverUUID = request.getReceiverUUID();

        // 检查是否已有待处理请求
        List<TPARequest> requests = getPendingRequests(receiverUUID);
        boolean hasPending = requests.stream()
                .anyMatch(r -> r.getSenderUUID().equals(request.getSenderUUID()));

        if (hasPending) {
            return false;
        }

        // 设置过期时间
        int timeout = plugin.getConfig().getInt("teleport-restrictions.request-timeout", 30);
        request.setExpiresAt(System.currentTimeMillis() + (timeout * 1000L));

        // 添加到内存缓存
        requests.add(0, request);
        pendingRequests.put(receiverUUID, requests);

        return true;
    }

    public void cleanupPlayerRequests(UUID playerUUID) {
        // 清理该玩家发送和接收的所有请求
        for (List<TPARequest> requests : pendingRequests.values()) {
            requests.removeIf(request ->
                    request.getSenderUUID().equals(playerUUID) ||
                            request.getReceiverUUID().equals(playerUUID)
            );
        }

        // 清理该玩家的请求列表
        pendingRequests.remove(playerUUID);

        // 从数据库清理过期请求（可选）
        databaseManager.cleanupExpiredRequests();
    }

    public Map<UUID, List<TPARequest>> getPendingRequestsMap() {
        return new ConcurrentHashMap<>(pendingRequests);
    }

    public List<TPARequest> getPendingRequests(UUID playerUUID) {
        return pendingRequests.computeIfAbsent(playerUUID, k -> new ArrayList<>());
    }

    public TPARequest getLatestRequest(UUID playerUUID) {
        List<TPARequest> requests = getPendingRequests(playerUUID);
        return requests.isEmpty() ? null : requests.get(0);
    }

    public TPARequest getRequestFromPlayer(UUID receiverUUID, UUID senderUUID) {
        return getPendingRequests(receiverUUID).stream()
                .filter(request -> request.getSenderUUID().equals(senderUUID))
                .findFirst()
                .orElse(null);
    }

    public void removeRequest(TPARequest request) {
        UUID senderUUID = request.getSenderUUID();
        long createdAt = request.getCreatedAt();
        TPARequest.RequestType type = request.getRequestType();
        String homeName = request.getHomeName();

        for (UUID key : new HashSet<>(pendingRequests.keySet())) {
            List<TPARequest> list = pendingRequests.get(key);
            if (list == null || list.isEmpty()) {
                continue;
            }
            list.removeIf(r ->
                    r.getSenderUUID().equals(senderUUID) &&
                            r.getRequestType() == type &&
                            r.getCreatedAt() == createdAt &&
                            (homeName == null ? r.getHomeName() == null : homeName.equals(r.getHomeName()))
            );
            if (list.isEmpty()) {
                pendingRequests.remove(key);
            }
        }

        // 更新数据库状态（如需持久化请求状态，可在此处实现）
    }

    public PlayerData getPlayerData(UUID playerUUID) {
        return playerDataCache.computeIfAbsent(playerUUID, k -> {
            PlayerData data = databaseManager.getPlayerData(playerUUID);
            return data != null ? data : new PlayerData(playerUUID);
        });
    }

    public void savePlayerData(PlayerData playerData) {
        playerDataCache.put(playerData.getPlayerUUID(), playerData);
        databaseManager.savePlayerData(playerData);
    }

    public boolean isBlocked(UUID targetUUID, UUID senderUUID) {
        PlayerData data = getPlayerData(targetUUID);
        return data != null && data.isBlocked(senderUUID);
    }

    public boolean isToggleEnabled(UUID playerUUID) {
        PlayerData data = getPlayerData(playerUUID);
        return data != null && data.isToggleEnabled();
    }

    public void setToggleEnabled(UUID playerUUID, boolean enabled) {
        PlayerData data = getPlayerData(playerUUID);
        if (data != null) {
            data.setToggleEnabled(enabled);
            savePlayerData(data);
        }
    }

    public boolean isAutoAcceptEnabled(UUID playerUUID) {
        PlayerData data = getPlayerData(playerUUID);
        return data != null && data.isAutoAcceptTpa();
    }

    public void setAutoAcceptEnabled(UUID playerUUID, boolean enabled) {
        PlayerData data = getPlayerData(playerUUID);
        if (data != null) {
            data.setAutoAcceptTpa(enabled);
            savePlayerData(data);
        }
    }

    public void addBlockedPlayer(UUID playerUUID, UUID blockedUUID) {
        PlayerData data = getPlayerData(playerUUID);
        if (data != null) {
            data.addBlockedPlayer(blockedUUID);
            savePlayerData(data);
        }
    }

    public void removeBlockedPlayer(UUID playerUUID, UUID blockedUUID) {
        PlayerData data = getPlayerData(playerUUID);
        if (data != null) {
            data.removeBlockedPlayer(blockedUUID);
            savePlayerData(data);
        }
    }

    public void cleanupExpiredRequests() {
        long currentTime = System.currentTimeMillis();

        for (List<TPARequest> requests : pendingRequests.values()) {
            requests.removeIf(request -> request.getExpiresAt() <= currentTime);
        }
    }
}
