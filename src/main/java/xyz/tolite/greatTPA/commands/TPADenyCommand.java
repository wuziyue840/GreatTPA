package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.TPARequest;
import xyz.tolite.greatTPA.managers.RequestManager;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TPADenyCommand extends BaseCommand {

    private final RequestManager requestManager;

    public TPADenyCommand(GreatTPA plugin) {
        super(plugin);
        this.requestManager = plugin.getRequestManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);
        UUID playerUUID = player.getUniqueId();

        TPARequest request;

        if (args.length > 0) {
            // 拒绝特定玩家的请求
            Player senderPlayer = Bukkit.getPlayer(args[0]);
            if (senderPlayer == null) {
                messageUtil.sendMessage(player, "player-offline", args[0]);
                return true;
            }

            request = requestManager.getRequestFromPlayer(playerUUID, senderPlayer.getUniqueId());
            if (request == null) {
                messageUtil.sendMessage(player, "tpadeny.no-request-from", args[0]);
                return true;
            }
        } else {
            // 拒绝最新的请求
            request = requestManager.getLatestRequest(playerUUID);
            if (request == null) {
                messageUtil.sendMessage(player, "tpadeny.no-requests");
                return true;
            }
        }

        // 发送通知
        Player senderPlayer = Bukkit.getPlayer(request.getSenderUUID());
        if (senderPlayer != null && senderPlayer.isOnline()) {
            messageUtil.sendMessage(senderPlayer, "tpadeny.request-denied", player.getName());
        }

        messageUtil.sendMessage(player, "tpadeny.denied",
                senderPlayer != null ? senderPlayer.getName() : "未知玩家");

        // 移除请求
        requestManager.removeRequest(request);

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1 && sender instanceof Player) {
            Player player = (Player) sender;
            return requestManager.getPendingRequests(player.getUniqueId()).stream()
                    .map(request -> Bukkit.getOfflinePlayer(request.getSenderUUID()).getName())
                    .filter(name -> name != null && name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpadeny";
    }

    @Override
    public String getDescription() {
        return "拒绝传送请求";
    }
}