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

public class TPACancelCommand extends BaseCommand {

    private final RequestManager requestManager;

    public TPACancelCommand(GreatTPA plugin) {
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
            // 取消对特定玩家的请求
            Player targetPlayer = Bukkit.getPlayer(args[0]);
            if (targetPlayer == null) {
                messageUtil.sendMessage(player, "player-offline", args[0]);
                return true;
            }

            request = requestManager.getRequestFromPlayer(targetPlayer.getUniqueId(), playerUUID);
            if (request == null) {
                messageUtil.sendMessage(player, "tpacancel.no-request-to", args[0]);
                return true;
            }
        } else {
            // 取消最后发送的请求
            // 遍历所有请求，找到当前玩家发送的请求
            TPARequest foundRequest = null;
            for (List<TPARequest> allRequests : plugin.getRequestManager().getPendingRequestsMap().values()) {
                for (TPARequest req : allRequests) {
                    if (req.getSenderUUID().equals(playerUUID)) {
                        foundRequest = req;
                        break;
                    }
                }
                if (foundRequest != null) {
                    break;
                }
            }
            request = foundRequest;

            if (request == null) {
                messageUtil.sendMessage(player, "tpacancel.no-sent-requests");
                return true;
            }
        }

        // 发送通知
        Player receiverPlayer = Bukkit.getPlayer(request.getReceiverUUID());
        if (receiverPlayer != null && receiverPlayer.isOnline()) {
            messageUtil.sendMessage(receiverPlayer, "tpacancel.request-cancelled", player.getName());
        }

        messageUtil.sendMessage(player, "tpacancel.cancelled",
                receiverPlayer != null ? receiverPlayer.getName() : "未知玩家");

        // 移除请求
        requestManager.removeRequest(request);

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1 && sender instanceof Player) {
            Player player = (Player) sender;
            return requestManager.getPendingRequests(player.getUniqueId()).stream()
                    .filter(request -> request.getSenderUUID().equals(player.getUniqueId()))
                    .map(request -> Bukkit.getOfflinePlayer(request.getReceiverUUID()).getName())
                    .filter(name -> name != null && name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpacancel";
    }

    @Override
    public String getDescription() {
        return "取消传送请求";
    }
}