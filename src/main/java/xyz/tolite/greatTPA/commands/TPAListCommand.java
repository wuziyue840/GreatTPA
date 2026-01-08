package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.TPARequest;

import java.util.*;

public class TPAListCommand extends BaseCommand {

    private final Map<UUID, Integer> playerPages;

    public TPAListCommand(GreatTPA plugin) {
        super(plugin);
        this.playerPages = new HashMap<>();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);
        UUID playerUUID = player.getUniqueId();

        // 获取待处理请求
        List<TPARequest> requests = plugin.getRequestManager().getPendingRequests(playerUUID);
        if (requests.isEmpty()) {
            messageUtil.sendMessage(player, "tpalist.no-requests");
            return true;
        }

        // 分页逻辑
        int page = 0;
        if (args.length > 0) {
            if (args[0].equalsIgnoreCase("next")) {
                page = playerPages.getOrDefault(playerUUID, 0) + 1;
            } else if (args[0].equalsIgnoreCase("prev")) {
                page = Math.max(0, playerPages.getOrDefault(playerUUID, 0) - 1);
            } else {
                try {
                    page = Integer.parseInt(args[0]) - 1;
                } catch (NumberFormatException e) {
                    page = 0;
                }
            }
        }

        int pageSize = 10;
        int totalPages = (int) Math.ceil((double) requests.size() / pageSize);
        if (page >= totalPages) {
            page = totalPages - 1;
        }
        if (page < 0) {
            page = 0;
        }

        playerPages.put(playerUUID, page);

        // 显示请求列表
        messageUtil.sendMessage(player, "tpalist.header", String.valueOf(page + 1), String.valueOf(totalPages));

        int startIndex = page * pageSize;
        int endIndex = Math.min(startIndex + pageSize, requests.size());

        for (int i = startIndex; i < endIndex; i++) {
            TPARequest request = requests.get(i);
            String senderName = Bukkit.getOfflinePlayer(request.getSenderUUID()).getName();
            if (senderName == null) {
                senderName = "未知玩家";
            }

            String requestType;
            if (request.getRequestType() == TPARequest.RequestType.TPA) {
                requestType = "传送到我";
            } else if (request.getRequestType() == TPARequest.RequestType.TPAHERE) {
                requestType = "传送到我这里";
            } else {
                requestType = "传送到我的家园(" + (request.getHomeName() != null ? request.getHomeName() : "未知") + ")";
            }
            String timeLeft = formatTime((request.getExpiresAt() - System.currentTimeMillis()) / 1000);

            messageUtil.sendMessage(player, "tpalist.entry",
                    String.valueOf(i + 1), senderName, requestType, timeLeft);
        }

        // 显示翻页提示
        if (page < totalPages - 1) {
            messageUtil.sendMessage(player, "tpalist.next-page");
        }
        if (page > 0) {
            messageUtil.sendMessage(player, "tpalist.prev-page");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("next", "prev");
        }
        return Collections.emptyList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpalist";
    }

    @Override
    public String getDescription() {
        return "查看传送请求列表";
    }

    public String formatTime(long seconds) {
        if (seconds < 60) {
            return seconds + "秒";
        } else {
            return (seconds / 60) + "分" + (seconds % 60) + "秒";
        }
    }
}
