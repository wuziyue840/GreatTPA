package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.TPARequest;
import xyz.tolite.greatTPA.managers.RequestManager;
import xyz.tolite.greatTPA.tasks.TeleportTask;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TPAAcceptCommand extends BaseCommand {

    private final RequestManager requestManager;

    public TPAAcceptCommand(GreatTPA plugin) {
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
            // 接受特定玩家的请求
            Player senderPlayer = Bukkit.getPlayer(args[0]);
            if (senderPlayer == null) {
                messageUtil.sendMessage(player, "player-offline", args[0]);
                return true;
            }

            request = requestManager.getRequestFromPlayer(playerUUID, senderPlayer.getUniqueId());
            if (request == null) {
                messageUtil.sendMessage(player, "tpaaccept.no-request-from", args[0]);
                return true;
            }
        } else {
            // 接受最新的请求
            request = requestManager.getLatestRequest(playerUUID);
            if (request == null) {
                messageUtil.sendMessage(player, "tpaaccept.no-requests");
                return true;
            }
        }

        // 检查请求是否过期
        if (request.getExpiresAt() <= System.currentTimeMillis()) {
            messageUtil.sendMessage(player, "tpaaccept.request-expired");
            requestManager.removeRequest(request);
            return true;
        }

        // 执行传送
        Player senderPlayer = Bukkit.getPlayer(request.getSenderUUID());

        if (senderPlayer == null || !senderPlayer.isOnline()) {
            messageUtil.sendMessage(player, "tpaaccept.sender-offline");
            requestManager.removeRequest(request);
            return true;
        }

        // 根据请求类型执行不同的传送
        if (request.getRequestType() == TPARequest.RequestType.TPA) {
            int castTime = plugin.getConfig().getInt("command-settings.tpa.cast-time", 0);
            int waitTime = plugin.getConfig().getInt("command-settings.tpa.wait-time", 3);
            double maxMoveDistance = plugin.getConfig().getDouble("command-settings.tpa.max-move-distance", 3.0);

            new TeleportTask(plugin, senderPlayer, player.getLocation(), castTime, waitTime, maxMoveDistance, "tpa").start();
        } else if (request.getRequestType() == TPARequest.RequestType.TPAHERE) {
            int castTime = plugin.getConfig().getInt("command-settings.tpahere.cast-time", 0);
            int waitTime = plugin.getConfig().getInt("command-settings.tpahere.wait-time", 3);
            double maxMoveDistance = plugin.getConfig().getDouble("command-settings.tpahere.max-move-distance", 3.0);

            new TeleportTask(plugin, player, senderPlayer.getLocation(), castTime, waitTime, maxMoveDistance, "tpahere").start();
        } else {
            String homeName = request.getHomeName();
            if (homeName == null || homeName.isEmpty()) {
                messageUtil.sendMessage(player, "tpatphome.home-not-found-other", "未知", player.getName());
                requestManager.removeRequest(request);
                return true;
            }

            java.util.UUID ownerUUID = request.getHomeOwnerUUID();
            if (ownerUUID == null) {
                ownerUUID = request.getReceiverUUID();
            }

            xyz.tolite.greatTPA.database.DatabaseManager db = plugin.getDatabaseManager();
            xyz.tolite.greatTPA.database.models.HomeLocation targetHome = db.getHomeLocations(ownerUUID).stream()
                    .filter(h -> h.getHomeName().equalsIgnoreCase(homeName))
                    .findFirst()
                    .orElse(null);
            org.bukkit.OfflinePlayer ownerOffline = Bukkit.getOfflinePlayer(ownerUUID);
            String ownerName = ownerOffline.getName() != null ? ownerOffline.getName() : ownerUUID.toString();

            if (targetHome == null) {
                messageUtil.sendMessage(player, "tpatphome.home-not-found-other", homeName, ownerName);
                if (senderPlayer.isOnline()) {
                    messageUtil.sendMessage(senderPlayer, "tpatphome.home-not-found-other", homeName, ownerName);
                }
                requestManager.removeRequest(request);
                return true;
            }

            int castTime = plugin.getConfig().getInt("command-settings.tpatphome.cast-time", 0);
            int waitTime = plugin.getConfig().getInt("command-settings.tpatphome.wait-time", 3);
            double maxMoveDistance = plugin.getConfig().getDouble("command-settings.tpatphome.max-move-distance", 3.0);

            boolean isServerAdmin = senderPlayer.isOp()
                    || senderPlayer.hasPermission("greattpa.admin")
                    || senderPlayer.hasPermission("greattpa.*");
            boolean isHomeAdmin = plugin.getHomePermissionManager().isAdmin(ownerUUID, senderPlayer.getUniqueId());

            double cost = plugin.getHomePermissionManager().getTeleportCost(ownerUUID);
            String currencyType = plugin.getHomePermissionManager().getTeleportCurrencyType(ownerUUID);
            if (plugin.getHomePermissionManager().isTeleportCostEnabled(ownerUUID) && cost > 0 && !isServerAdmin && !isHomeAdmin) {
                if (!plugin.getEconomyManager().hasEnough(senderPlayer, cost, currencyType)) {
                    String currencyName = currencyType.equals("points") ? "点券" : "金钱";
                    messageUtil.sendMessage(senderPlayer, "economy.insufficientFunds",
                            plugin.getEconomyManager().format(cost, currencyType) + " " + currencyName);
                    return true;
                }
                if (!plugin.getEconomyManager().withdraw(senderPlayer, cost, currencyType)) {
                    messageUtil.sendMessage(senderPlayer, "economy.transactionFailed");
                    return true;
                }
                double taxPercent = plugin.getHomePermissionManager().getGlobalTaxPercent();
                double ownerShare = cost * (1D - taxPercent / 100D);
                if (ownerShare > 0D) {
                    plugin.getEconomyManager().deposit(ownerUUID, ownerShare, currencyType);
                }
                String currencyName = currencyType.equals("points") ? "点券" : "金钱";
                messageUtil.sendMessage(senderPlayer, "economy.paid",
                        plugin.getEconomyManager().format(cost, currencyType) + " " + currencyName);
            }

            new TeleportTask(plugin, senderPlayer, targetHome.toLocation(), castTime, waitTime, maxMoveDistance, "tpatphome").start();
        }

        // 发送通知
        messageUtil.sendMessage(player, "tpaaccept.accepted", senderPlayer.getName());
        messageUtil.sendMessage(senderPlayer, "tpaaccept.request-accepted", player.getName());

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
        return "greattpa.tpaaccept";
    }

    @Override
    public String getDescription() {
        return "接受传送请求";
    }
}
