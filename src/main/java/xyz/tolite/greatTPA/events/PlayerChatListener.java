package xyz.tolite.greatTPA.events;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import xyz.tolite.greatTPA.GreatTPA;

public class PlayerChatListener implements Listener {

    private final GreatTPA plugin;

    public PlayerChatListener(GreatTPA plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        // 直接通过插件实例获取 GUIListener
        GUIListener guiListener = plugin.getGuiListener();
        if (guiListener != null && guiListener.isAwaitingHomeName(player.getUniqueId())) {
            event.setCancelled(true); // 取消聊天消息

            // 在同步任务中处理家园创建
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                String homeName = event.getMessage().trim();

                // 处理家园名称
                guiListener.processHomeName(player, homeName);
            });
        }
    }
}