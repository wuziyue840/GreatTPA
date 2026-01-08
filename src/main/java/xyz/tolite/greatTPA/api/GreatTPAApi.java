package xyz.tolite.greatTPA.api;

import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.DatabaseManager;
import xyz.tolite.greatTPA.events.GUIListener;
import xyz.tolite.greatTPA.gui.GUIManager;
import xyz.tolite.greatTPA.managers.CooldownManager;
import xyz.tolite.greatTPA.managers.DeathManager;
import xyz.tolite.greatTPA.managers.EconomyManager;
import xyz.tolite.greatTPA.managers.HomeManager;
import xyz.tolite.greatTPA.managers.HomePermissionManager;
import xyz.tolite.greatTPA.managers.HomeMailManager;
import xyz.tolite.greatTPA.managers.RequestManager;
import xyz.tolite.greatTPA.utils.ConfigUtil;
import xyz.tolite.greatTPA.utils.MessageUtil;
import xyz.tolite.greatTPA.utils.ParticleEffectManager;
import xyz.tolite.greatTPA.utils.PlaceholderAPIUtil;
import xyz.tolite.greatTPA.utils.TeleportUtil;

public final class GreatTPAApi {

    private GreatTPAApi() {
    }

    public static boolean isAvailable() {
        GreatTPA plugin = GreatTPA.getInstance();
        return plugin != null && plugin.isEnabled();
    }

    public static GreatTPA getPlugin() {
        return requirePlugin();
    }

    public static String getVersion() {
        return requirePlugin().getDescription().getVersion();
    }

    public static DatabaseManager getDatabaseManager() {
        return requirePlugin().getDatabaseManager();
    }

    public static RequestManager getRequestManager() {
        return requirePlugin().getRequestManager();
    }

    public static CooldownManager getCooldownManager() {
        return requirePlugin().getCooldownManager();
    }

    public static EconomyManager getEconomyManager() {
        return requirePlugin().getEconomyManager();
    }

    public static DeathManager getDeathManager() {
        return requirePlugin().getDeathManager();
    }

    public static HomeManager getHomeManager() {
        return requirePlugin().getHomeManager();
    }

    public static HomePermissionManager getHomePermissionManager() {
        return requirePlugin().getHomePermissionManager();
    }

    public static HomeMailManager getHomeMailManager() {
        return requirePlugin().getHomeMailManager();
    }

    public static GUIManager getGuiManager() {
        return requirePlugin().getGuiManager();
    }

    public static ConfigUtil getConfigUtil() {
        return requirePlugin().getConfigUtil();
    }

    public static MessageUtil getMessageUtil() {
        return requirePlugin().getMessageUtil();
    }

    public static PlaceholderAPIUtil getPlaceholderAPI() {
        return requirePlugin().getPlaceholderAPI();
    }

    public static boolean hasPlaceholderAPI() {
        GreatTPA plugin = GreatTPA.getInstance();
        return plugin != null && plugin.isEnabled() && plugin.getPlaceholderAPI() != null;
    }

    public static ParticleEffectManager getParticleEffectManager() {
        return requirePlugin().getParticleEffectManager();
    }

    public static TeleportUtil getTeleportUtil() {
        return requirePlugin().getTeleportUtil();
    }

    public static GUIListener getGuiListener() {
        return requirePlugin().getGuiListener();
    }

    private static GreatTPA requirePlugin() {
        GreatTPA plugin = GreatTPA.getInstance();
        if (plugin == null || !plugin.isEnabled()) {
            throw new IllegalStateException("GreatTPA is not loaded");
        }
        return plugin;
    }
}

