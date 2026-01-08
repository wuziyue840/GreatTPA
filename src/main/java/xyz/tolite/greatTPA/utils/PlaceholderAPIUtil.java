package xyz.tolite.greatTPA.utils;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.DeathLocation;
import xyz.tolite.greatTPA.database.models.TPARequest;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class PlaceholderAPIUtil extends PlaceholderExpansion {

    private final GreatTPA plugin;
    private boolean registered = false;

    public PlaceholderAPIUtil(GreatTPA plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getAuthor() {
        return "Tolite";
    }

    @Override
    public String getIdentifier() {
        return "greattpa";
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) return "";

        String[] args = params.split("_");

        switch (args[0].toLowerCase()) {
            case "pendingrequests":
                if (player.isOnline()) {
                    List<TPARequest> requests = plugin.getRequestManager().getPendingRequests(player.getUniqueId());
                    return String.valueOf(requests.size());
                }
                return "0";

            case "toggle":
                if (player.isOnline()) {
                    boolean enabled = plugin.getRequestManager().isToggleEnabled(player.getUniqueId());
                    return enabled ? "开启" : "关闭";
                }
                return "关闭";

            case "togglebool":
                if (player.isOnline()) {
                    boolean enabled = plugin.getRequestManager().isToggleEnabled(player.getUniqueId());
                    return String.valueOf(enabled);
                }
                return "false";

            case "homes":
                if (player.isOnline()) {
                    int homeCount = plugin.getHomeManager().getHomeCount((Player) player);
                    return String.valueOf(homeCount);
                }
                return "0";

            case "maxhomes":
                if (player.isOnline()) {
                    int maxHomes = plugin.getHomeManager().getMaxHomes((Player) player);
                    return String.valueOf(maxHomes);
                }
                return "3";

            case "freehomesleft":
                if (player.isOnline()) {
                    int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
                    int currentHomes = plugin.getHomeManager().getHomeCount((Player) player);
                    int left = freeHomes - currentHomes;
                    if (left < 0) {
                        left = 0;
                    }
                    return String.valueOf(left);
                }
                return "0";

            case "cooldown":
                if (args.length > 1 && player.isOnline()) {
                    String command = args[1].toLowerCase();
                    long cooldown = plugin.getCooldownManager().getCooldown((Player) player, command);
                    return String.valueOf(cooldown);
                }
                return "0";

            case "deaths":
                List<DeathLocation> records = plugin.getDeathManager().getDeathRecords(player.getUniqueId());
                return String.valueOf(records.size());

            case "lastdeath":
                if (args.length > 1) {
                    DeathLocation last = plugin.getDeathManager().getLastDeathLocation(player.getUniqueId());
                    if (last == null) {
                        switch (args[1].toLowerCase()) {
                            case "x":
                            case "y":
                            case "z":
                                return "0";
                            default:
                                return "";
                        }
                    }
                    switch (args[1].toLowerCase()) {
                        case "world":
                            return last.getWorld() != null ? last.getWorld() : "";
                        case "x":
                            return String.format("%.1f", last.getX());
                        case "y":
                            return String.format("%.1f", last.getY());
                        case "z":
                            return String.format("%.1f", last.getZ());
                        case "reason":
                            return last.getDeathReason() != null ? last.getDeathReason() : "";
                        case "time":
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            return sdf.format(new Date(last.getDeathTime()));
                        default:
                            return "";
                    }
                }
                return "";

            case "homemail":
                int mails = plugin.getHomeMailManager().getMails(player.getUniqueId()).size();
                if (args.length == 1 || "unread".equalsIgnoreCase(args[1])) {
                    return String.valueOf(mails);
                }
                return "";

            case "homevisitor":
                if (args.length > 1) {
                    switch (args[1].toLowerCase()) {
                        case "enabled":
                            boolean enabled = plugin.getHomePermissionManager().isTeleportCostEnabled(player.getUniqueId());
                            return enabled ? "开启" : "关闭";
                        case "cost":
                            double amount = plugin.getHomePermissionManager().getTeleportCost(player.getUniqueId());
                            String currencyType = plugin.getHomePermissionManager().getTeleportCurrencyType(player.getUniqueId());
                            return plugin.getEconomyManager().format(amount, currencyType);
                        case "currency":
                            return plugin.getHomePermissionManager().getTeleportCurrencyType(player.getUniqueId());
                        case "taxpercent":
                            double percent = plugin.getHomePermissionManager().getGlobalTaxPercent();
                            return String.valueOf(percent);
                        default:
                            return "";
                    }
                }
                return "";

            case "version":
                return plugin.getDescription().getVersion();

            case "language":
                return plugin.getConfig().getString("global-settings.language", "zh_CN");

            default:
                return null;
        }
    }

    public void registerExpansion() {
        if (plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            if (!this.registered) {
                this.register();
                this.registered = true;
                plugin.getLogger().info("已挂钩 PlaceholderAPI");
            }
        }
    }

    public void unregisterExpansion() {
        if (this.registered) {
            this.unregister();
            this.registered = false;
            plugin.getLogger().info("已取消挂钩 PlaceholderAPI");
        }
    }
}
