package xyz.tolite.greatTPA.utils;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import xyz.tolite.greatTPA.GreatTPA;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class ConfigUtil {

    private final GreatTPA plugin;
    private FileConfiguration config;
    private FileConfiguration messages;
    private FileConfiguration backGUI;
    private FileConfiguration homeGUI;
    private FileConfiguration controlPanelGUI;
    private FileConfiguration emailGUI;
    private FileConfiguration homePermissionGUI;
    private FileConfiguration tpaGUI;

    private final Map<String, FileConfiguration> guiConfigs;

    private static final String DEFAULT_CONFIG_VERSION = "1.0.9";

    public ConfigUtil(GreatTPA plugin) {
        this.plugin = plugin;
        this.guiConfigs = new HashMap<>();
    }

    public void loadConfigs() {
        // 创建插件数据文件夹
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        // 创建GUI配置文件夹
        File guiFolder = new File(plugin.getDataFolder(), "gui");
        if (!guiFolder.exists()) {
            guiFolder.mkdirs();
        }

        // 创建语言文件夹
        File languageFolder = new File(plugin.getDataFolder(), "language");
        if (!languageFolder.exists()) {
            languageFolder.mkdirs();
        }

        plugin.saveDefaultConfig();
        upgradeMainConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();

        // 加载语言配置
        loadLanguageConfig();

        // 加载GUI配置
        loadGUIConfigs();
    }

    private void loadLanguageConfig() {
        String language = config.getString("global-settings.language", "zh_CN");
        File languageFile = new File(plugin.getDataFolder(), "language/" + language + ".yml");

        if (!languageFile.exists()) {
            plugin.saveResource("language/" + language + ".yml", false);
        }

        messages = YamlConfiguration.loadConfiguration(languageFile);
    }

    private void loadGUIConfigs() {
        String[] guiFiles = {"back.yml", "home.yml", "control_panel.yml", "email.yml", "home_permission.yml", "tpa.yml"};

        for (String fileName : guiFiles) {
            File guiFile = new File(plugin.getDataFolder(), "gui/" + fileName);
            if (!guiFile.exists()) {
                try (InputStream in = plugin.getResource("gui/" + fileName)) {
                    if (in != null) {
                        Files.copy(in, guiFile.toPath());
                    }
                } catch (IOException e) {
                    plugin.getLogger().warning("无法创建GUI配置文件: " + fileName);
                }
            }

            if (guiFile.exists()) {
                FileConfiguration guiConfig = YamlConfiguration.loadConfiguration(guiFile);
                guiConfigs.put(fileName.replace(".yml", ""), guiConfig);

                switch (fileName) {
                    case "back.yml":
                        backGUI = guiConfig;
                        break;
                    case "home.yml":
                        homeGUI = guiConfig;
                        break;
                    case "control_panel.yml":
                        controlPanelGUI = guiConfig;
                        break;
                    case "email.yml":
                        emailGUI = guiConfig;
                        break;
                    case "home_permission.yml":
                        homePermissionGUI = guiConfig;
                        break;
                    case "tpa.yml":
                        tpaGUI = guiConfig;
                        break;
                }
            }
        }
    }

    public void reloadConfigs() {
        upgradeMainConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();
        loadLanguageConfig();
        loadGUIConfigs();
    }

    public void saveConfig() {
        plugin.saveConfig();
    }

    // Getter方法
    public FileConfiguration getConfig() {
        return config;
    }

    public FileConfiguration getMessagesConfig() {
        return messages;
    }

    public FileConfiguration getBackGUIConfig() {
        return backGUI;
    }

    public FileConfiguration getHomeGUIConfig() {
        return homeGUI;
    }

    public FileConfiguration getControlPanelGUIConfig() {
        return controlPanelGUI;
    }

    public FileConfiguration getEmailGUIConfig() {
        return emailGUI;
    }

    public FileConfiguration getHomePermissionGUIConfig() {
        return homePermissionGUI;
    }

    public FileConfiguration getTpaGUIConfig() {
        return tpaGUI;
    }

    public FileConfiguration getGUIConfig(String name) {
        return guiConfigs.get(name);
    }

    public boolean exportConfig(String configName) {
        try {
            File exportFile = new File(plugin.getDataFolder(), configName + ".yml");
            FileConfiguration configToExport;

            switch (configName.toLowerCase()) {
                case "config":
                    configToExport = config;
                    break;
                case "messages":
                    configToExport = messages;
                    break;
                case "back":
                    configToExport = backGUI;
                    break;
                case "home":
                    configToExport = homeGUI;
                    break;
                case "control_panel":
                    configToExport = controlPanelGUI;
                    break;
                default:
                    return false;
            }

            if (configToExport != null) {
                configToExport.save(exportFile);
                return true;
            }
        } catch (IOException e) {
            plugin.getLogger().warning("导出配置失败: " + configName);
        }

        return false;
    }

    public boolean importConfig(String configName) {
        File importFile = new File(plugin.getDataFolder(), configName + ".yml");
        if (!importFile.exists()) {
            return false;
        }

        try {
            FileConfiguration importedConfig = YamlConfiguration.loadConfiguration(importFile);

            switch (configName.toLowerCase()) {
                case "config":
                    File target = new File(plugin.getDataFolder(), "config.yml");
                    importedConfig.save(target);
                    upgradeMainConfig();
                    plugin.reloadConfig();
                    config = plugin.getConfig();
                    // 重新加载语言与GUI
                    loadLanguageConfig();
                    loadGUIConfigs();
                    // 重新初始化数据库以应用新的配置
                    if (plugin.getDatabaseManager() != null) {
                        plugin.getDatabaseManager().close();
                        plugin.getDatabaseManager().initialize();
                    }
                    break;
                case "messages":
                    messages = importedConfig;
                    messages.save(new File(plugin.getDataFolder(), "language/" + config.getString("global-settings.language", "zh_CN") + ".yml"));
                    break;
                case "back":
                    backGUI = importedConfig;
                    backGUI.save(new File(plugin.getDataFolder(), "gui/back.yml"));
                    break;
                case "home":
                    homeGUI = importedConfig;
                    homeGUI.save(new File(plugin.getDataFolder(), "gui/home.yml"));
                    break;
                case "control_panel":
                    controlPanelGUI = importedConfig;
                    controlPanelGUI.save(new File(plugin.getDataFolder(), "gui/control_panel.yml"));
                    break;
                case "email":
                    emailGUI = importedConfig;
                    emailGUI.save(new File(plugin.getDataFolder(), "gui/email.yml"));
                    break;
                case "home_permission":
                    homePermissionGUI = importedConfig;
                    homePermissionGUI.save(new File(plugin.getDataFolder(), "gui/home_permission.yml"));
                    break;
                default:
                    return false;
            }

            return true;
        } catch (IOException e) {
            plugin.getLogger().warning("导入配置失败: " + configName);
        }

        return false;
    }

    private void upgradeMainConfig() {
        File configFile = new File(plugin.getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            return;
        }

        YamlConfiguration currentConfig = YamlConfiguration.loadConfiguration(configFile);

        try (InputStream defaultStream = plugin.getResource("config.yml")) {
            if (defaultStream == null) {
                return;
            }

            YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(defaultStream, StandardCharsets.UTF_8)
            );

            String currentVersion = currentConfig.getString("version", "1.0.0");
            String latestVersion = defaultConfig.getString("version", DEFAULT_CONFIG_VERSION);

            if (currentVersion != null && currentVersion.equals(latestVersion)) {
                return;
            }

            for (String path : defaultConfig.getKeys(true)) {
                if (defaultConfig.isConfigurationSection(path)) {
                    if (!currentConfig.isConfigurationSection(path) && !currentConfig.contains(path)) {
                        currentConfig.createSection(path);
                    }
                } else {
                    if (!currentConfig.contains(path)) {
                        currentConfig.set(path, defaultConfig.get(path));
                    }
                }
            }

            for (String path : currentConfig.getKeys(true)) {
                if (!defaultConfig.contains(path)) {
                    currentConfig.set(path, null);
                }
            }

            currentConfig.set("version", latestVersion);
            currentConfig.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().warning("升级配置文件失败: " + e.getMessage());
        }
    }
}
