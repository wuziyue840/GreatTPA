package xyz.tolite.greatTPA.managers;

import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CooldownManager {

    private final GreatTPA plugin;
    private final Map<UUID, Map<String, Long>> cooldowns;

    public CooldownManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.cooldowns = new ConcurrentHashMap<>();
    }

    public void setCooldown(Player player, String command, int seconds) {
        setCooldown(player.getUniqueId(), command, seconds);
    }

    public void setCooldown(UUID playerUUID, String command, int seconds) {
        Map<String, Long> playerCooldowns = cooldowns.computeIfAbsent(playerUUID, k -> new HashMap<>());
        playerCooldowns.put(command.toLowerCase(), System.currentTimeMillis() + (seconds * 1000L));
    }

    public boolean hasCooldown(Player player, String command) {
        return hasCooldown(player.getUniqueId(), command);
    }

    public boolean hasCooldown(UUID playerUUID, String command) {
        Map<String, Long> playerCooldowns = cooldowns.get(playerUUID);
        if (playerCooldowns == null) return false;

        Long cooldownEnd = playerCooldowns.get(command.toLowerCase());
        if (cooldownEnd == null) return false;

        if (System.currentTimeMillis() >= cooldownEnd) {
            playerCooldowns.remove(command.toLowerCase());
            return false;
        }

        return true;
    }

    public long getCooldown(Player player, String command) {
        return getCooldown(player.getUniqueId(), command);
    }

    public long getCooldown(UUID playerUUID, String command) {
        Map<String, Long> playerCooldowns = cooldowns.get(playerUUID);
        if (playerCooldowns == null) return 0;

        Long cooldownEnd = playerCooldowns.get(command.toLowerCase());
        if (cooldownEnd == null) return 0;

        long remaining = (cooldownEnd - System.currentTimeMillis()) / 1000;
        return Math.max(0, remaining);
    }

    public void removeCooldown(Player player, String command) {
        removeCooldown(player.getUniqueId(), command);
    }

    public void removeCooldown(UUID playerUUID, String command) {
        Map<String, Long> playerCooldowns = cooldowns.get(playerUUID);
        if (playerCooldowns != null) {
            playerCooldowns.remove(command.toLowerCase());
        }
    }

    public void clearPlayerCooldowns(UUID playerUUID) {
        cooldowns.remove(playerUUID);
    }

    public void cleanupExpiredCooldowns() {
        long currentTime = System.currentTimeMillis();

        for (Map.Entry<UUID, Map<String, Long>> entry : cooldowns.entrySet()) {
            entry.getValue().entrySet().removeIf(cooldownEntry -> currentTime >= cooldownEntry.getValue());
        }
    }
}