package xyz.tolite.greatTPA.database.models;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerData {
    private final UUID playerUUID;
    private boolean toggleEnabled;
    private Set<UUID> blockedPlayers;

    public PlayerData(UUID playerUUID) {
        this.playerUUID = playerUUID;
        this.toggleEnabled = false;
        this.blockedPlayers = new HashSet<>();
    }

    public PlayerData(UUID playerUUID, boolean toggleEnabled, String blockedPlayersString) {
        this.playerUUID = playerUUID;
        this.toggleEnabled = toggleEnabled;
        this.blockedPlayers = new HashSet<>();

        if (blockedPlayersString != null && !blockedPlayersString.isEmpty()) {
            String[] uuids = blockedPlayersString.split(",");
            for (String uuid : uuids) {
                try {
                    blockedPlayers.add(UUID.fromString(uuid));
                } catch (IllegalArgumentException e) {
                    // 忽略无效的UUID
                }
            }
        }
    }

    // Getter 和 Setter 方法
    public UUID getPlayerUUID() { return playerUUID; }
    public boolean isToggleEnabled() { return toggleEnabled; }
    public void setToggleEnabled(boolean toggleEnabled) { this.toggleEnabled = toggleEnabled; }

    public Set<UUID> getBlockedPlayers() {
        return new HashSet<>(blockedPlayers);
    }

    public boolean isBlocked(UUID playerUUID) {
        return blockedPlayers.contains(playerUUID);
    }

    public void addBlockedPlayer(UUID playerUUID) {
        blockedPlayers.add(playerUUID);
    }

    public void removeBlockedPlayer(UUID playerUUID) {
        blockedPlayers.remove(playerUUID);
    }

    public String getBlockedPlayersString() {
        StringBuilder sb = new StringBuilder();
        for (UUID uuid : blockedPlayers) {
            if (sb.length() > 0) sb.append(",");
            sb.append(uuid.toString());
        }
        return sb.toString();
    }
}
