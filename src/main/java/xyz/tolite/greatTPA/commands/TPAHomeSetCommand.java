package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.managers.HomeManager;
import xyz.tolite.greatTPA.managers.HomePermissionManager;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class TPAHomeSetCommand extends BaseCommand {

    private final HomePermissionManager homePermissionManager;
    private final HomeManager homeManager;
    private final Map<UUID, PendingAction> pendingActions;

    private static class PendingAction {
        private final String key;
        private final long expireAt;

        private PendingAction(String key, long expireAt) {
            this.key = key;
            this.expireAt = expireAt;
        }

        public String getKey() {
            return key;
        }

        public long getExpireAt() {
            return expireAt;
        }
    }

    public TPAHomeSetCommand(GreatTPA plugin) {
        super(plugin);
        this.homePermissionManager = plugin.getHomePermissionManager();
        this.homeManager = plugin.getHomeManager();
        this.pendingActions = new ConcurrentHashMap<>();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) {
            return true;
        }
        Player player = getPlayer(sender);

        if (!checkFeatureEnabled(sender, "tpahomeset")) {
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(player);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("cost")) {
            handleCost(player, args);
            return true;
        }
        if (sub.equals("permission")) {
            handlePermission(player, args);
            return true;
        }
        if (sub.equals("admin")) {
            handleAdmin(player, args);
            return true;
        }

        messageUtil.sendMessage(player, "tpahomeset.usage");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            return Collections.emptyList();
        }
        Player player = (Player) sender;
        if (args.length == 1) {
            return Arrays.asList("cost", "permission", "admin", "help").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT)))
                    .collect(Collectors.toList());
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("cost")) {
                return Arrays.asList("money", "points", "on", "off").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase(Locale.ROOT)))
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("permission")) {
                return Arrays.asList("add", "remove", "list", "admin").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase(Locale.ROOT)))
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("admin")) {
                return Arrays.asList("add", "remove", "list").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase(Locale.ROOT)))
                        .collect(Collectors.toList());
            }
        }
        if (args.length == 3) {
            if (args[0].equalsIgnoreCase("permission") &&
                    (args[1].equalsIgnoreCase("add") || args[1].equalsIgnoreCase("remove"))) {
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(args[2].toLowerCase(Locale.ROOT)))
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("admin") &&
                    (args[1].equalsIgnoreCase("add") || args[1].equalsIgnoreCase("remove"))) {
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(args[2].toLowerCase(Locale.ROOT)))
                        .collect(Collectors.toList());
            }
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("permission") &&
                (args[1].equalsIgnoreCase("add") || args[1].equalsIgnoreCase("remove"))) {
            return homeManager.getHomes(player).stream()
                    .map(h -> h.getHomeName())
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(args[3].toLowerCase(Locale.ROOT)))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpahomeset";
    }

    @Override
    public String getDescription() {
        return "家园传送管理设置";
    }

    private void sendHelp(Player player) {
        messageUtil.sendMessage(player, "tpahomeset.help.header");
        messageUtil.sendMessage(player, "tpahomeset.help.cost");
        messageUtil.sendMessage(player, "tpahomeset.help.permission");
        messageUtil.sendMessage(player, "tpahomeset.help.admin");
        messageUtil.sendMessage(player, "tpahomeset.help.footer");
    }

    private void handleCost(Player player, String[] args) {
        if (!homePermissionManager.isPlayerEditable()) {
            messageUtil.sendMessage(player, "tpahomeset.cost.readonly");
            return;
        }
        UUID ownerUUID = player.getUniqueId();
        if (args.length == 2) {
            String status = args[1].toLowerCase(Locale.ROOT);
            if (status.equals("off")) {
                String key = "cost:off";
                if (isConfirmed(player, key)) {
                    homePermissionManager.updateTeleportSetting(ownerUUID, false, null, -1);
                    messageUtil.sendMessage(player, "tpahomeset.cost.disabled");
                } else {
                    setPending(player, key);
                    messageUtil.sendMessage(player, "tpahomeset.confirm", "/tpahomeset cost off");
                }
                return;
            }
            if (status.equals("on")) {
                double amount = homePermissionManager.getTeleportCost(ownerUUID);
                if (amount <= 0) {
                    messageUtil.sendMessage(player, "tpahomeset.cost.no-amount");
                    return;
                }
                String type = homePermissionManager.getTeleportCurrencyType(ownerUUID);
                homePermissionManager.updateTeleportSetting(ownerUUID, true, type, amount);
                String currencyName = type.equals("points") ? "点券" : "金币";
                messageUtil.sendMessage(player, "tpahomeset.cost.enabled",
                        String.valueOf((int) amount), currencyName);
                return;
            }
            messageUtil.sendMessage(player, "tpahomeset.cost.usage");
            return;
        }
        if (args.length == 3) {
            String typeArg = args[1].toLowerCase(Locale.ROOT);
            if (typeArg.equals("gold")) {
                typeArg = "money";
            } else if (typeArg.equals("coupon")) {
                typeArg = "points";
            }
            String amountArg = args[2];
            if (!typeArg.equals("money") && !typeArg.equals("points")) {
                messageUtil.sendMessage(player, "tpahomeset.cost.invalid-type");
                return;
            }
            int amount;
            try {
                amount = Integer.parseInt(amountArg);
            } catch (NumberFormatException e) {
                messageUtil.sendMessage(player, "tpahomeset.cost.invalid-amount");
                return;
            }
            if (amount <= 0) {
                messageUtil.sendMessage(player, "tpahomeset.cost.invalid-amount");
                return;
            }
            String type = typeArg;
            homePermissionManager.updateTeleportSetting(ownerUUID, true, type, amount);
            String currencyName = type.equals("points") ? "点券" : "金币";
            messageUtil.sendMessage(player, "tpahomeset.cost.set",
                    String.valueOf(amount), currencyName);
            return;
        }
        messageUtil.sendMessage(player, "tpahomeset.cost.usage");
    }

    private void handlePermission(Player player, String[] args) {
        if (args.length < 2) {
            messageUtil.sendMessage(player, "tpahomeset.permission.usage");
            return;
        }
        String sub = args[1].toLowerCase(Locale.ROOT);
        UUID ownerUUID = player.getUniqueId();

        if (sub.equals("list")) {
            String homeName = null;
            if (args.length >= 3) {
                homeName = args[2];
            }
            Map<String, Set<UUID>> map = homePermissionManager.listWhitelist(ownerUUID);
            if (map.isEmpty()) {
                messageUtil.sendMessage(player, "tpahomeset.permission.empty");
                return;
            }
            messageUtil.sendMessage(player, "tpahomeset.permission.header");
            for (Map.Entry<String, Set<UUID>> entry : map.entrySet()) {
                String keyHome = entry.getKey();
                if (homeName != null && !keyHome.equalsIgnoreCase(homeName)) {
                    continue;
                }
                String displayHome = keyHome.equals("*") ? "*" : keyHome;
                Set<UUID> set = entry.getValue();
                if (set.isEmpty()) {
                    continue;
                }
                List<String> names = set.stream()
                        .map(uuid -> {
                            OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
                            String name = offline.getName();
                            return name != null ? name : uuid.toString();
                        })
                        .collect(Collectors.toList());
                messageUtil.sendMessage(player, "tpahomeset.permission.entry",
                        displayHome, String.join(", ", names));
            }
            messageUtil.sendMessage(player, "tpahomeset.permission.footer");
            return;
        }

        if (sub.equals("admin")) {
            sendAdminHelp(player);
            return;
        }

        if (sub.equals("add") || sub.equals("remove")) {
            if (args.length < 4) {
                messageUtil.sendMessage(player, "tpahomeset.permission.usage");
                return;
            }
            String targetName = args[2];
            String homeName = args[3];
            OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
            UUID targetUUID = target.getUniqueId();

            if (homeManager.getHome(player, homeName) == null) {
                messageUtil.sendMessage(player, "tpahomeset.permission.home-not-found", homeName);
                return;
            }

            if (sub.equals("add")) {
                homePermissionManager.addWhitelist(ownerUUID, homeName, targetUUID);
                messageUtil.sendMessage(player, "tpahomeset.permission.added",
                        targetName, homeName);
                return;
            } else {
                String actionKey = "permission:remove:" + targetUUID + ":" + homeName.toLowerCase(Locale.ROOT);
                if (isConfirmed(player, actionKey)) {
                    boolean removed = homePermissionManager.removeWhitelist(ownerUUID, homeName, targetUUID);
                    if (removed) {
                        messageUtil.sendMessage(player, "tpahomeset.permission.removed",
                                targetName, homeName);
                    } else {
                        messageUtil.sendMessage(player, "tpahomeset.permission.not-found",
                                targetName, homeName);
                    }
                } else {
                    setPending(player, actionKey);
                    messageUtil.sendMessage(player, "tpahomeset.confirm",
                            "/tpahomeset permission remove " + targetName + " " + homeName);
                }
                return;
            }
        }

        messageUtil.sendMessage(player, "tpahomeset.permission.usage");
    }

    private void handleAdmin(Player player, String[] args) {
        UUID ownerUUID = player.getUniqueId();
        if (args.length < 2) {
            messageUtil.sendMessage(player, "tpahomeset.admin.usage");
            return;
        }
        String sub = args[1].toLowerCase(Locale.ROOT);
        if (sub.equals("list")) {
            Set<UUID> admins = homePermissionManager.listAdmins(ownerUUID);
            if (admins.isEmpty()) {
                messageUtil.sendMessage(player, "tpahomeset.admin.empty");
                return;
            }
            messageUtil.sendMessage(player, "tpahomeset.admin.header");
            for (UUID uuid : admins) {
                OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
                String name = offline.getName();
                if (name == null) {
                    name = uuid.toString();
                }
                messageUtil.sendMessage(player, "tpahomeset.admin.entry", name);
            }
            messageUtil.sendMessage(player, "tpahomeset.admin.footer");
            return;
        }

        if (sub.equals("add") || sub.equals("remove")) {
            if (args.length < 3) {
                messageUtil.sendMessage(player, "tpahomeset.admin.usage");
                return;
            }
            String targetName = args[2];
            OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
            UUID targetUUID = target.getUniqueId();

            if (targetUUID.equals(ownerUUID)) {
                messageUtil.sendMessage(player, "tpahomeset.admin.cannot-self");
                return;
            }

            if (sub.equals("add")) {
                homePermissionManager.addAdmin(ownerUUID, targetUUID);
                messageUtil.sendMessage(player, "tpahomeset.admin.added", targetName);
                return;
            } else {
                String key = "admin:remove:" + targetUUID;
                if (isConfirmed(player, key)) {
                    boolean removed = homePermissionManager.removeAdmin(ownerUUID, targetUUID);
                    if (removed) {
                        messageUtil.sendMessage(player, "tpahomeset.admin.removed", targetName);
                    } else {
                        messageUtil.sendMessage(player, "tpahomeset.admin.not-found", targetName);
                    }
                } else {
                    setPending(player, key);
                    messageUtil.sendMessage(player, "tpahomeset.confirm",
                            "/tpahomeset admin remove " + targetName);
                }
                return;
            }
        }

        messageUtil.sendMessage(player, "tpahomeset.admin.usage");
    }

    private void sendAdminHelp(Player player) {
        messageUtil.sendMessage(player, "tpahomeset.admin.help.header");
        messageUtil.sendMessage(player, "tpahomeset.admin.help.add");
        messageUtil.sendMessage(player, "tpahomeset.admin.help.remove");
        messageUtil.sendMessage(player, "tpahomeset.admin.help.list");
        messageUtil.sendMessage(player, "tpahomeset.admin.help.footer");
    }

    private boolean isConfirmed(Player player, String key) {
        PendingAction action = pendingActions.get(player.getUniqueId());
        if (action == null) {
            return false;
        }
        if (System.currentTimeMillis() > action.getExpireAt()) {
            pendingActions.remove(player.getUniqueId());
            return false;
        }
        boolean match = action.getKey().equals(key);
        if (match) {
            pendingActions.remove(player.getUniqueId());
        }
        return match;
    }

    private void setPending(Player player, String key) {
        pendingActions.put(player.getUniqueId(), new PendingAction(key, System.currentTimeMillis() + 15000));
    }
}
