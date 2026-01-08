package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.DatabaseManager;
import xyz.tolite.greatTPA.database.models.HomeLocation;
import xyz.tolite.greatTPA.database.models.TPARequest;
import xyz.tolite.greatTPA.managers.HomeMailManager;
import xyz.tolite.greatTPA.managers.HomePermissionManager;
import xyz.tolite.greatTPA.managers.RequestManager;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TPATPHomeCommand extends BaseCommand {

    private final RequestManager requestManager;
    private final DatabaseManager databaseManager;
    private final HomePermissionManager homePermissionManager;
    private final HomeMailManager homeMailManager;

    public TPATPHomeCommand(GreatTPA plugin) {
        super(plugin);
        this.requestManager = plugin.getRequestManager();
        this.databaseManager = plugin.getDatabaseManager();
        this.homePermissionManager = plugin.getHomePermissionManager();
        this.homeMailManager = plugin.getHomeMailManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;
        Player player = getPlayer(sender);

        // 检查功能是否启用
        if (!checkFeatureEnabled(sender, "tpatphome")) return true;

        if (args.length < 2) {
            messageUtil.sendMessage(player, "tpatphome.usage");
            return true;
        }

        String targetName = args[0];
        String homeName = args[1];

        org.bukkit.OfflinePlayer targetOffline = Bukkit.getOfflinePlayer(targetName);
        if ((targetOffline.getName() == null || !targetOffline.getName().equalsIgnoreCase(targetName))
                && !targetOffline.isOnline()) {
            messageUtil.sendMessage(player, "playerOffline", targetName);
            return true;
        }

        UUID targetUUID = targetOffline.getUniqueId();
        UUID senderUUID = player.getUniqueId();

        boolean allowOffline = plugin.getConfig().getBoolean("command-settings.tpatphome.allow-offline", true);
        boolean isServerAdmin = player.isOp()
                || player.hasPermission("greattpa.admin")
                || player.hasPermission("greattpa.*");
        boolean isHomeAdmin = homePermissionManager.isAdmin(targetUUID, senderUUID);
        if (!allowOffline && !targetOffline.isOnline() && !isServerAdmin && !isHomeAdmin) {
            messageUtil.sendMessage(player, "playerOffline", targetName);
            return true;
        }

        if (targetUUID.equals(senderUUID)) {
            messageUtil.sendMessage(player, "cannotTpaSelf");
            return true;
        }
        HomeLocation targetHome = databaseManager.getHomeLocations(targetUUID).stream()
                .filter(h -> h.getHomeName().equalsIgnoreCase(homeName))
                .findFirst()
                .orElse(null);

        if (targetHome == null) {
            String displayName = targetOffline.getName() != null ? targetOffline.getName() : targetName;
            messageUtil.sendMessage(player, "tpatphome.home-not-found-other", homeName, displayName);
            return true;
        }

        String targetDisplayName = targetOffline.getName() != null ? targetOffline.getName() : targetName;

        if (homePermissionManager.canDirectTeleport(targetUUID, targetHome.getHomeName(), senderUUID)) {
            double maxDistance = plugin.getConfig().getDouble("command-settings.tpatphome.max-distance", 0.0);
            if (maxDistance > 0) {
                Location playerLoc = player.getLocation();
                Location homeLoc = targetHome.toLocation();
                if (homeLoc != null && homeLoc.getWorld() != null && playerLoc.getWorld() != null &&
                        homeLoc.getWorld().getName().equals(playerLoc.getWorld().getName())) {
                    if (playerLoc.distance(homeLoc) > maxDistance) {
                        messageUtil.sendMessage(player, "tpatphome.too-far", String.valueOf((int) maxDistance));
                        return true;
                    }
                }
            }

            if (plugin.getCooldownManager().hasCooldown(player, "tpatphome")) {
                long cooldown = plugin.getCooldownManager().getCooldown(player, "tpatphome");
                messageUtil.sendMessage(player, "cooldownMessage", formatTime(cooldown));
                return true;
            }

            plugin.getCooldownManager().setCooldown(player, "tpatphome",
                    plugin.getConfig().getInt("command-settings.tpatphome.cooldowns", 5));

            double cost = homePermissionManager.getTeleportCost(targetUUID);
            String currencyType = homePermissionManager.getTeleportCurrencyType(targetUUID);
            if (homePermissionManager.isTeleportCostEnabled(targetUUID) && cost > 0 && !isServerAdmin && !isHomeAdmin) {
                if (!plugin.getEconomyManager().hasEnough(player, cost, currencyType)) {
                    String currencyName = currencyType.equals("points") ? "点券" : "金钱";
                    messageUtil.sendMessage(player, "economy.insufficientFunds",
                            plugin.getEconomyManager().format(cost, currencyType) + " " + currencyName);
                    return true;
                }
                if (!plugin.getEconomyManager().withdraw(player, cost, currencyType)) {
                    messageUtil.sendMessage(player, "economy.transactionFailed");
                    return true;
                }
                double taxPercent = homePermissionManager.getGlobalTaxPercent();
                double ownerShare = cost * (1D - taxPercent / 100D);
                if (ownerShare > 0D) {
                    plugin.getEconomyManager().deposit(targetUUID, ownerShare, currencyType);
                }
                String currencyName = currencyType.equals("points") ? "点券" : "金钱";
                messageUtil.sendMessage(player, "economy.paid",
                        plugin.getEconomyManager().format(cost, currencyType) + " " + currencyName);
            }

            int castTime = plugin.getConfig().getInt("command-settings.tpatphome.cast-time", 0);
            int waitTime = plugin.getConfig().getInt("command-settings.tpatphome.wait-time", 3);
            double maxMoveDistance = plugin.getConfig().getDouble("command-settings.tpatphome.max-move-distance", 3.0);

            new xyz.tolite.greatTPA.tasks.TeleportTask(plugin, player, targetHome.toLocation(),
                    castTime, waitTime, maxMoveDistance, "tpatphome").start();
            return true;
        }

        // 距离限制校验（同世界才校验）
        double maxDistance = plugin.getConfig().getDouble("command-settings.tpatphome.max-distance", 0.0);
        if (maxDistance > 0) {
            Location playerLoc = player.getLocation();
            Location homeLoc = targetHome.toLocation();
            if (homeLoc.getWorld() != null && playerLoc.getWorld() != null &&
                    homeLoc.getWorld().getName().equals(playerLoc.getWorld().getName())) {
                if (playerLoc.distance(homeLoc) > maxDistance) {
                    messageUtil.sendMessage(player, "tpatphome.too-far", String.valueOf((int) maxDistance));
                    return true;
                }
            }
        }

        // 冷却
        if (plugin.getCooldownManager().hasCooldown(player, "tpatphome")) {
            long cooldown = plugin.getCooldownManager().getCooldown(player, "tpatphome");
            messageUtil.sendMessage(player, "cooldownMessage", formatTime(cooldown));
            return true;
        }

        // 创建请求
        long now = System.currentTimeMillis();
        TPARequest primaryRequest = new TPARequest(
                senderUUID,
                targetUUID,
                TPARequest.RequestType.TPAHOME,
                now
        );
        primaryRequest.setHomeName(targetHome.getHomeName());
        primaryRequest.setHomeOwnerUUID(targetUUID);

        if (requestManager.createRequest(primaryRequest)) {
            messageUtil.sendMessage(player, "tpatphome.sent", targetDisplayName, targetHome.getHomeName());

            java.util.Set<UUID> receivers = new java.util.LinkedHashSet<>();
            receivers.add(targetUUID);
            receivers.addAll(homePermissionManager.listAdmins(targetUUID));

            String ownerRequestMsg = messageUtil.getMessage("tpatphome.received",
                    player.getName(), targetHome.getHomeName());
            String adminRequestMsg = messageUtil.getMessage("tpatphome.received-admin",
                    player.getName(), targetHome.getHomeName(), targetDisplayName);

            for (UUID receiverUUID : receivers) {
                TPARequest request = new TPARequest(
                        senderUUID,
                        receiverUUID,
                        TPARequest.RequestType.TPAHOME,
                        now
                );
                request.setHomeName(targetHome.getHomeName());
                request.setHomeOwnerUUID(targetUUID);
                if (!receiverUUID.equals(targetUUID)) {
                    requestManager.createRequest(request);
                }

                org.bukkit.OfflinePlayer op = Bukkit.getOfflinePlayer(receiverUUID);
                if (op.isOnline() && op.getPlayer() != null) {
                    String msgToSend = receiverUUID.equals(targetUUID) ? ownerRequestMsg : adminRequestMsg;
                    messageUtil.sendRequestMessage(op.getPlayer(), msgToSend, player.getName());
                }

                java.util.List<String> lore = new java.util.ArrayList<>();
                lore.add("&7请求玩家: &e" + player.getName());
                lore.add("&7家园主人: &e" + targetDisplayName);
                lore.add("&7家园名称: &e" + targetHome.getHomeName());
                lore.add("&7类型: &f请求传送到家园");
                homeMailManager.addMail(receiverUUID, "&e家园传送请求", lore);
            }

            int cooldownTime = plugin.getConfig().getInt("command-settings.tpatphome.cooldowns", 5);
            plugin.getCooldownManager().setCooldown(player, "tpatphome", cooldownTime);
        } else {
            messageUtil.sendMessage(player, "tpatphome.pending-request");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        } else if (args.length == 2) {
            Player target = Bukkit.getPlayer(args[0]);
            if (target != null) {
                UUID targetUUID = target.getUniqueId();
                return databaseManager.getHomeLocations(targetUUID).stream()
                        .map(HomeLocation::getHomeName)
                        .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpatphome";
    }

    @Override
    public String getDescription() {
        return "请求传送到其他玩家的指定家园";
    }
}
