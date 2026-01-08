package xyz.tolite.greatTPA.managers;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.util.List;

public class BungeeCordManager {

    private final GreatTPA plugin;
    private final MessageUtil messageUtil;

    public BungeeCordManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.messageUtil = plugin.getMessageUtil();
    }

    /**
     * 传送玩家到其他服务器
     */
    public boolean connectToServer(Player player, String serverName) {
        if (!plugin.getConfig().getBoolean("cross-server.enabled", false)) {
            messageUtil.sendMessage(player, "cross-server-not-enabled");
            return false;
        }

        List<String> servers = plugin.getConfig().getStringList("cross-server.servers");
        if (!servers.contains(serverName)) {
            messageUtil.sendMessage(player, "cross-server-not-found", serverName);
            return false;
        }

        try {
            ByteArrayDataOutput out = ByteStreams.newDataOutput();
            out.writeUTF("Connect");
            out.writeUTF(serverName);

            player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
            messageUtil.sendMessage(player, "cross-server-teleport", serverName);
            return true;
        } catch (Exception e) {
            plugin.getLogger().warning("BungeeCord 传送失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 检查服务器是否可用
     */
    public boolean isServerAvailable(String serverName) {
        List<String> servers = plugin.getConfig().getStringList("cross-server.servers");
        return servers.contains(serverName);
    }
}