package xyz.tolite.greatTPA.tasks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.TPARequest;
import xyz.tolite.greatTPA.managers.RequestManager;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.util.List;
import java.util.UUID;

public class RequestExpireTask extends BukkitRunnable {

    private final GreatTPA plugin;
    private final RequestManager requestManager;
    private final MessageUtil messageUtil;

    public RequestExpireTask(GreatTPA plugin) {
        this.plugin = plugin;
        this.requestManager = plugin.getRequestManager();
        this.messageUtil = plugin.getMessageUtil();
    }

    @Override
    public void run() {
        long currentTime = System.currentTimeMillis();

        // 清理所有过期的请求
        for (UUID playerUUID : requestManager.getPendingRequestsMap().keySet()) {
            List<TPARequest> requests = requestManager.getPendingRequests(playerUUID);
            requests.removeIf(request -> {
                if (request.getExpiresAt() <= currentTime) {
                    // 通知接收者请求过期
                    Player receiver = Bukkit.getPlayer(request.getReceiverUUID());
                    if (receiver != null && receiver.isOnline()) {
                        messageUtil.sendMessage(receiver, "request.expired", Bukkit.getOfflinePlayer(request.getSenderUUID()).getName());
                    }

                    // 通知发送者请求过期
                    Player sender = Bukkit.getPlayer(request.getSenderUUID());
                    if (sender != null && sender.isOnline()) {
                        messageUtil.sendMessage(sender, "request.expired-sender", Bukkit.getOfflinePlayer(request.getReceiverUUID()).getName());
                    }

                    return true;
                }
                return false;
            });
        }
    }
}