package xyz.tolite.greatTPA.tasks;

import org.bukkit.scheduler.BukkitRunnable;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.managers.DeathManager;
import java.util.logging.Level;

public class DataCleanupTask extends BukkitRunnable {

    private final GreatTPA plugin;

    public DataCleanupTask(GreatTPA plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        plugin.getLogger().info("开始执行数据库清理任务...");

        try {
            // 清理过期传送请求
            plugin.getRequestManager().cleanupExpiredRequests();

            // 清理旧死亡记录
            plugin.getDeathManager().cleanupOldRecords();

            // 清理过期的冷却时间
            plugin.getCooldownManager().cleanupExpiredCooldowns();

            // 清理数据库中的过期数据
            plugin.getDatabaseManager().cleanupExpiredData();

            plugin.getLogger().info("数据库清理任务完成");
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "数据库清理任务执行失败", e);
        }
    }
}