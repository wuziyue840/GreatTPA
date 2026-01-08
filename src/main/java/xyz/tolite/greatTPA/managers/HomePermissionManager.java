package xyz.tolite.greatTPA.managers;

import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.DatabaseManager;
import xyz.tolite.greatTPA.database.models.HomeAdmin;
import xyz.tolite.greatTPA.database.models.HomeTeleportSetting;
import xyz.tolite.greatTPA.database.models.HomeWhitelistEntry;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class HomePermissionManager {

    private final GreatTPA plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, HomeTeleportSetting> teleportSettings;
    private final Map<UUID, Map<String, Set<UUID>>> whitelists;
    private final Map<UUID, Set<UUID>> admins;

    public HomePermissionManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.databaseManager = plugin.getDatabaseManager();
        this.teleportSettings = new ConcurrentHashMap<>();
        this.whitelists = new ConcurrentHashMap<>();
        this.admins = new ConcurrentHashMap<>();
    }

    public HomeTeleportSetting getTeleportSetting(UUID playerUUID) {
        return teleportSettings.computeIfAbsent(playerUUID, uuid -> {
            HomeTeleportSetting setting = databaseManager.getHomeTeleportSetting(uuid);
            if (setting == null) {
                return new HomeTeleportSetting(uuid, false, "money", 0D);
            }
            return setting;
        });
    }

    public void updateTeleportSetting(UUID playerUUID, boolean enabled, String costType, double amount) {
        HomeTeleportSetting setting = getTeleportSetting(playerUUID);
        setting.setEnabled(enabled);
        if (costType != null) {
            setting.setCostType(costType);
        }
        if (amount >= 0) {
            setting.setAmount(amount);
        }
        databaseManager.saveHomeTeleportSetting(setting);
    }

    private boolean isGlobalDefaultEnabled() {
        return plugin.getConfig().getBoolean("command-settings.tpahomeset.visitor-default.enabled", false);
    }

    private boolean isGlobalCostEnabled() {
        return plugin.getConfig().getBoolean("command-settings.tpahomeset.visitor-default.cost-enabled", false);
    }

    private String getGlobalCostType() {
        String type = plugin.getConfig().getString("command-settings.tpahomeset.visitor-default.cost-type", "money");
        if (!"points".equalsIgnoreCase(type)) {
            return "money";
        }
        return "points";
    }

    private double getGlobalCostAmount() {
        return plugin.getConfig().getDouble("command-settings.tpahomeset.visitor-default.cost-amount", 0D);
    }

    private boolean isGlobalOverride() {
        return plugin.getConfig().getBoolean("command-settings.tpahomeset.visitor-default.override-player", false);
    }

    private boolean isGlobalPlayerEditable() {
        return plugin.getConfig().getBoolean("command-settings.tpahomeset.visitor-default.player-editable", true);
    }

    public double getGlobalTaxPercent() {
        double percent = plugin.getConfig().getDouble("command-settings.tpahomeset.visitor-default.tax-percent", 10D);
        if (percent < 0D) {
            percent = 0D;
        }
        if (percent > 100D) {
            percent = 100D;
        }
        return percent;
    }

    private boolean isDefaultUnset(HomeTeleportSetting setting) {
        return !setting.isEnabled() && setting.getAmount() == 0D;
    }

    public boolean isTeleportCostEnabled(UUID ownerUUID) {
        HomeTeleportSetting setting = getTeleportSetting(ownerUUID);
        if (isGlobalDefaultEnabled()) {
            if (isGlobalOverride()) {
                return isGlobalCostEnabled();
            }
            if (isDefaultUnset(setting)) {
                return isGlobalCostEnabled();
            }
        }
        return setting.isEnabled();
    }

    public double getTeleportCost(UUID ownerUUID) {
        HomeTeleportSetting setting = getTeleportSetting(ownerUUID);
        if (isGlobalDefaultEnabled()) {
            if (isGlobalOverride()) {
                return getGlobalCostAmount();
            }
            if (isDefaultUnset(setting)) {
                return getGlobalCostAmount();
            }
        }
        return setting.getAmount();
    }

    public String getTeleportCurrencyType(UUID ownerUUID) {
        HomeTeleportSetting setting = getTeleportSetting(ownerUUID);
        if (isGlobalDefaultEnabled()) {
            if (isGlobalOverride()) {
                return getGlobalCostType();
            }
            if (isDefaultUnset(setting)) {
                return getGlobalCostType();
            }
        }
        String type = setting.getCostType();
        if (!"money".equalsIgnoreCase(type) && !"points".equalsIgnoreCase(type)) {
            return "money";
        }
        return type.toLowerCase(Locale.ROOT);
    }

    public boolean isPlayerEditable() {
        if (!isGlobalDefaultEnabled()) {
            return true;
        }
        return isGlobalPlayerEditable();
    }

    private Map<String, Set<UUID>> getOwnerWhitelist(UUID ownerUUID) {
        return whitelists.computeIfAbsent(ownerUUID, uuid -> {
            Map<String, Set<UUID>> map = new ConcurrentHashMap<>();
            List<HomeWhitelistEntry> entries = databaseManager.getHomeWhitelist(uuid);
            for (HomeWhitelistEntry entry : entries) {
                String homeName = entry.getHomeName() == null ? "*" : entry.getHomeName().toLowerCase(Locale.ROOT);
                map.computeIfAbsent(homeName, k -> new HashSet<>()).add(entry.getTargetUUID());
            }
            return map;
        });
    }

    public boolean isWhitelisted(UUID ownerUUID, String homeName, UUID targetUUID) {
        Map<String, Set<UUID>> ownerMap = getOwnerWhitelist(ownerUUID);
        String lowerHome = homeName.toLowerCase(Locale.ROOT);
        Set<UUID> specific = ownerMap.get(lowerHome);
        if (specific != null && specific.contains(targetUUID)) {
            return true;
        }
        Set<UUID> all = ownerMap.get("*");
        return all != null && all.contains(targetUUID);
    }

    public void addWhitelist(UUID ownerUUID, String homeName, UUID targetUUID) {
        String key = homeName.toLowerCase(Locale.ROOT);
        Map<String, Set<UUID>> ownerMap = getOwnerWhitelist(ownerUUID);
        Set<UUID> set = ownerMap.computeIfAbsent(key, k -> new HashSet<>());
        if (!set.contains(targetUUID)) {
            set.add(targetUUID);
            databaseManager.addHomeWhitelist(ownerUUID, targetUUID, homeName);
        }
    }

    public boolean removeWhitelist(UUID ownerUUID, String homeName, UUID targetUUID) {
        String key = homeName.toLowerCase(Locale.ROOT);
        Map<String, Set<UUID>> ownerMap = getOwnerWhitelist(ownerUUID);
        Set<UUID> set = ownerMap.get(key);
        if (set == null || !set.remove(targetUUID)) {
            return false;
        }
        databaseManager.removeHomeWhitelist(ownerUUID, targetUUID, homeName);
        if (set.isEmpty()) {
            ownerMap.remove(key);
        }
        return true;
    }

    public Map<String, Set<UUID>> listWhitelist(UUID ownerUUID) {
        return new HashMap<>(getOwnerWhitelist(ownerUUID));
    }

    private Set<UUID> getOwnerAdmins(UUID ownerUUID) {
        return admins.computeIfAbsent(ownerUUID, uuid -> {
            Set<UUID> set = new java.util.LinkedHashSet<>();
            List<HomeAdmin> list = databaseManager.getHomeAdmins(uuid);
            for (HomeAdmin admin : list) {
                set.add(admin.getAdminUUID());
            }
            return set;
        });
    }

    public boolean isAdmin(UUID ownerUUID, UUID adminUUID) {
        return getOwnerAdmins(ownerUUID).contains(adminUUID);
    }

    public void addAdmin(UUID ownerUUID, UUID adminUUID) {
        Set<UUID> set = getOwnerAdmins(ownerUUID);
        if (!set.contains(adminUUID)) {
            set.add(adminUUID);
            databaseManager.addHomeAdmin(ownerUUID, adminUUID);
        }
    }

    public boolean removeAdmin(UUID ownerUUID, UUID adminUUID) {
        Set<UUID> set = getOwnerAdmins(ownerUUID);
        if (!set.remove(adminUUID)) {
            return false;
        }
        databaseManager.removeHomeAdmin(ownerUUID, adminUUID);
        return true;
    }

    public Set<UUID> listAdmins(UUID ownerUUID) {
        return new java.util.LinkedHashSet<>(getOwnerAdmins(ownerUUID));
    }

    public boolean canDirectTeleport(UUID ownerUUID, String homeName, UUID playerUUID) {
        if (ownerUUID.equals(playerUUID)) {
            return true;
        }
        if (isAdmin(ownerUUID, playerUUID)) {
            return true;
        }
        return isWhitelisted(ownerUUID, homeName, playerUUID);
    }
}
