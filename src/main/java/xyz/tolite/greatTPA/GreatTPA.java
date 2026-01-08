package xyz.tolite.greatTPA;

import org.bukkit.plugin.java.JavaPlugin;
import xyz.tolite.greatTPA.commands.CommandManager;
import xyz.tolite.greatTPA.database.DatabaseManager;
import xyz.tolite.greatTPA.events.GUIListener;
import xyz.tolite.greatTPA.events.PlayerChatListener;
import xyz.tolite.greatTPA.events.PlayerListener;
import xyz.tolite.greatTPA.gui.GUIManager;
import xyz.tolite.greatTPA.managers.*;
import xyz.tolite.greatTPA.utils.*;

public class GreatTPA extends JavaPlugin {

    private static GreatTPA instance;
    private DatabaseManager databaseManager;
    private RequestManager requestManager;
    private CooldownManager cooldownManager;
    private EconomyManager economyManager;
    private DeathManager deathManager;
    private HomeManager homeManager;
    private HomePermissionManager homePermissionManager;
    private HomeMailManager homeMailManager;
    private GUIManager guiManager;
    private ConfigUtil configUtil;
    private MessageUtil messageUtil;
    private PlaceholderAPIUtil placeholderAPI;
    private ParticleEffectManager particleEffectManager;
    private TeleportUtil teleportUtil;
    private GUIListener guiListener;

    @Override
    public void onEnable() {
        instance = this;

        // 检查版本并显示兼容性消息
        checkVersionCompatibility();
        
        // 设置日志过滤器，减少HikariCP日志输出
        setupLogFilter();

        // 初始化工具类
        this.configUtil = new ConfigUtil(this);
        this.messageUtil = new MessageUtil(this);
        this.particleEffectManager = new ParticleEffectManager(this);

        // 加载配置
        configUtil.loadConfigs();

        // 初始化数据库
        this.databaseManager = new DatabaseManager(this);
        databaseManager.initialize();

        // 初始化管理器
        this.requestManager = new RequestManager(this);
        this.cooldownManager = new CooldownManager(this);
        this.economyManager = new EconomyManager(this);
        this.deathManager = new DeathManager(this);
        this.homeManager = new HomeManager(this);
        this.homePermissionManager = new HomePermissionManager(this);
        this.homeMailManager = new HomeMailManager(this.databaseManager);
        this.guiManager = new GUIManager(this);
        this.teleportUtil = new TeleportUtil(this);

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            this.placeholderAPI = new PlaceholderAPIUtil(this);
            this.placeholderAPI.registerExpansion();
            getLogger().info("PlaceholderAPI已上舰");
        }

        // 注册BungeeCord通道（如果启用）
        if (getConfig().getBoolean("cross-server.enabled", false)) {
            setupBungeeCord();
        }

        // 注册命令
        CommandManager commandManager = new CommandManager(this);
        commandManager.registerCommands();

        // 注册事件
        registerEvents();

        // 启动任务 - 数据库清理间隔改为1小时
        startTasks();

        getLogger().info("GreatTPA 插件已成功上舰!");
        getLogger().info("Great系列插件交流群：461220691");
    }

    private void checkVersionCompatibility() {
        String version = getServer().getVersion();
        if (version.contains("1.8") || version.contains("1.9") ||
                version.contains("1.10") || version.contains("1.11") ||
                version.contains("1.12")) {
            getLogger().info("检测到旧版本 Minecraft，已启用兼容模式");
        }
    }
    
    private void setupLogFilter() {
        // 设置日志过滤器，过滤掉HikariCP的INFO级别日志
        java.util.logging.Logger rootLogger = java.util.logging.LogManager.getLogManager().getLogger("");
        for (java.util.logging.Handler handler : rootLogger.getHandlers()) {
            handler.setFilter(new java.util.logging.Filter() {
                @Override
                public boolean isLoggable(java.util.logging.LogRecord record) {
                    // 过滤掉HikariCP的INFO级别日志
                    if (record.getLoggerName() != null && record.getLoggerName().contains("HikariPool") 
                            && record.getLevel() == java.util.logging.Level.INFO) {
                        return false;
                    }
                    return true;
                }
            });
        }
    }

    private void setupBungeeCord() {
        if (getConfig().getBoolean("cross-server.enabled", false)) {
            // 注册BungeeCord插件消息通道
            getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
            getLogger().info("BungeeCord 跨服传送支持已启用");
        }
    }

    private void startTasks() {
        // 请求过期检查任务
        new xyz.tolite.greatTPA.tasks.RequestExpireTask(this).runTaskTimer(this, 20L, 20L);

        // 数据库清理任务 - 1小时一次 (3600秒 * 20 ticks)
        long cleanupInterval = getConfig().getLong("database.cleanup-interval", 3600L) * 20L;
        new xyz.tolite.greatTPA.tasks.DataCleanupTask(this).runTaskTimer(this, cleanupInterval, cleanupInterval);

        getLogger().info("数据库清理间隔设置为: " + (cleanupInterval / 20) + " 秒");
    }

    @Override
    public void onDisable() {
        // 取消挂钩PlaceholderAPI
        if (placeholderAPI != null) {
            placeholderAPI.unregisterExpansion();
        }

        // 停止所有粒子效果
        if (particleEffectManager != null) {
            particleEffectManager.stopAllEffects();
        }

        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("GreatTPA 插件已下舰!");
    }

    private void registerEvents() {
        // 创建 GUIListener 实例并保存引用
        this.guiListener = new GUIListener(this);

        // 注册事件监听器
        getServer().getPluginManager().registerEvents(guiListener, this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerChatListener(this), this);
    }

    // 提供 GUIListener 的访问方法
    public GUIListener getGuiListener() {
        return guiListener;
    }

    // Getter 方法
    public static GreatTPA getInstance() { return instance; }
    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public RequestManager getRequestManager() { return requestManager; }
    public CooldownManager getCooldownManager() { return cooldownManager; }
    public EconomyManager getEconomyManager() { return economyManager; }
    public DeathManager getDeathManager() { return deathManager; }
    public HomeManager getHomeManager() { return homeManager; }
    public HomePermissionManager getHomePermissionManager() { return homePermissionManager; }
    public HomeMailManager getHomeMailManager() { return homeMailManager; }
    public GUIManager getGuiManager() { return guiManager; }
    public ConfigUtil getConfigUtil() { return configUtil; }
    public MessageUtil getMessageUtil() { return messageUtil; }
    public PlaceholderAPIUtil getPlaceholderAPI() { return placeholderAPI; }
    public ParticleEffectManager getParticleEffectManager() { return particleEffectManager; }
    public TeleportUtil getTeleportUtil() { return teleportUtil; }
}
