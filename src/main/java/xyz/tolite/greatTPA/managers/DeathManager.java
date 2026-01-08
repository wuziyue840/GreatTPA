package xyz.tolite.greatTPA.managers;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.DatabaseManager;
import xyz.tolite.greatTPA.database.models.DeathLocation;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DeathManager {

    private final GreatTPA plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, List<DeathLocation>> deathRecords;

    public DeathManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.databaseManager = plugin.getDatabaseManager();
        this.deathRecords = new ConcurrentHashMap<>();
    }

    public void recordDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Location location = player.getLocation();

        DeathLocation deathLocation = new DeathLocation(
                player.getUniqueId(),
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch(),
                System.currentTimeMillis(),
                event.getDeathMessage()
        );

        // 保存到数据库
        databaseManager.saveDeathLocation(deathLocation);

        // 更新内存缓存
        List<DeathLocation> records = getDeathRecords(player.getUniqueId());
        records.add(0, deathLocation); // 添加到开头

        // 限制记录数量
        int maxRecords = plugin.getConfig().getInt("back.max-records", 10);
        if (records.size() > maxRecords) {
            records = records.subList(0, maxRecords);
            deathRecords.put(player.getUniqueId(), records);

            // 从数据库删除多余的记录
            databaseManager.cleanupOldDeathRecords(player.getUniqueId(), maxRecords);
        }
    }

    public List<DeathLocation> getDeathRecords(UUID playerUUID) {
        return deathRecords.computeIfAbsent(playerUUID, k -> {
            List<DeathLocation> records = databaseManager.getDeathLocations(playerUUID);
            return records != null ? records : new ArrayList<>();
        });
    }

    public DeathLocation getLastDeathLocation(UUID playerUUID) {
        List<DeathLocation> records = getDeathRecords(playerUUID);
        return records.isEmpty() ? null : records.get(0);
    }

    public DeathLocation getDeathLocation(UUID playerUUID, int index) {
        List<DeathLocation> records = getDeathRecords(playerUUID);
        return (index >= 0 && index < records.size()) ? records.get(index) : null;
    }

    public double getBackCost(int index) {
        // 根据索引计算费用，越新的记录费用越低
        if (index < 0) return 0.0;
        
        // 基础费用，第一个记录（最新的）免费，之后每个递增
        if (index == 0) return 0.0;
        
        // 每个后续记录增加10点费用
        return index * 10.0;
    }

    public boolean deleteDeathRecord(UUID playerUUID, int index) {
        List<DeathLocation> records = getDeathRecords(playerUUID);
        
        if (index < 0 || index >= records.size()) {
            return false;
        }
        
        DeathLocation deathLocation = records.get(index);
        
        // 从数据库删除
        if (databaseManager.deleteDeathLocation(playerUUID, deathLocation.getDeathTime())) {
            // 从内存缓存中删除
            records.remove(index);
            return true;
        }
        
        return false;
    }

    public void cleanupOldRecords() {
        // 清理超过最大记录数的数据
        for (List<DeathLocation> records : deathRecords.values()) {
            int maxRecords = plugin.getConfig().getInt("back.max-records", 10);
            if (records.size() > maxRecords) {
                records = records.subList(0, maxRecords);
            }
        }

        // 清理数据库中的旧记录
        databaseManager.cleanupAllOldDeathRecords(plugin.getConfig().getInt("back.max-records", 10));
    }
}