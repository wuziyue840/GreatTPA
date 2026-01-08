package xyz.tolite.greatTPA.events;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.UUID;

public class PlayerListener implements Listener {

    private final GreatTPA plugin;

    public PlayerListener(GreatTPA plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // 预加载玩家数据
        plugin.getRequestManager().getPlayerData(player.getUniqueId());
        plugin.getHomeManager().loadPlayerHomes(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();

        // 清理内存数据
        plugin.getCooldownManager().clearPlayerCooldowns(playerUUID);
        plugin.getGuiManager().removeGUI(playerUUID);

        // 取消所有与该玩家相关的传送请求
        plugin.getRequestManager().cleanupPlayerRequests(playerUUID);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        // 记录死亡位置
        plugin.getDeathManager().recordDeath(event);
    }
}