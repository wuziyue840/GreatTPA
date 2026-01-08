package xyz.tolite.greatTPA.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageUtil {

    private final GreatTPA plugin;
    private FileConfiguration messages;
    private final LegacyComponentSerializer serializer;
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    public MessageUtil(GreatTPA plugin) {
        this.plugin = plugin;
        this.serializer = LegacyComponentSerializer.legacySection();
        loadMessages();
    }

    public void loadMessages() {
        String language = plugin.getConfig().getString("global-settings.language", "zh_CN");
        File languageFile = new File(plugin.getDataFolder(), "language/" + language + ".yml");

        // 如果语言文件不存在，从资源文件夹复制
        if (!languageFile.exists()) {
            plugin.saveResource("language/" + language + ".yml", false);
        }

        messages = YamlConfiguration.loadConfiguration(languageFile);
    }

    public void sendMessage(CommandSender sender, String key, String... args) {
        String message = getMessage(key, args);
        if (message != null && !message.isEmpty()) {
            // 使用传统颜色代码发送消息，确保兼容1.8+
            sender.sendMessage(parseColor(message));
        }
    }

    public void sendRequestMessage(Player player, String message, String senderName) {
        boolean chatButtonsEnabled = plugin.getConfig().getBoolean("chat-buttons.enabled", true);
        boolean showInRequests = plugin.getConfig().getBoolean("chat-buttons.show-in-requests", true);

        if (chatButtonsEnabled && showInRequests) {
            // 对于1.8+兼容性，使用传统方式发送带按钮的消息
            if (isLegacyVersion()) {
                sendLegacyRequestMessage(player, message, senderName);
            } else {
                try {
                    Component component = buildRequestMessage(message, senderName);
                    player.sendMessage(component);
                } catch (Exception e) {
                    // 回退到传统方式
                    sendLegacyRequestMessage(player, message, senderName);
                }
            }
        } else {
            player.sendMessage(parseColor(message));
        }
    }

    private Component buildRequestMessage(String message, String senderName) {
        // 解析颜色代码
        Component baseMessage = parseColorComponent(message);

        // 添加接受和拒绝按钮
        Component acceptButton = Component.text(" [✓] ")
                .color(TextColor.color(0x00FF00))
                .clickEvent(ClickEvent.runCommand("/tpaaccept " + senderName))
                .hoverEvent(HoverEvent.showText(Component.text("点击接受传送请求")));

        Component denyButton = Component.text(" [✗] ")
                .color(TextColor.color(0xFF0000))
                .clickEvent(ClickEvent.runCommand("/tpadeny " + senderName))
                .hoverEvent(HoverEvent.showText(Component.text("点击拒绝传送请求")));

        return baseMessage.append(acceptButton).append(denyButton);
    }

    private void sendLegacyRequestMessage(Player player, String message, String senderName) {
        String parsedMessage = parseColor(message);
        player.sendMessage(parsedMessage);

        // 在1.8-1.12版本中，使用文本按钮
        String acceptText = parseColor("&a[✓] /tpaaccept " + senderName + " &6- 接受");
        String denyText = parseColor("&c[✗] /tpadeny " + senderName + " &6- 拒绝");

        player.sendMessage(acceptText);
        player.sendMessage(denyText);
    }

    public String getMessage(String key, String... args) {
        String message = messages.getString(key);
        if (message == null) {
            // 如果消息未配置，返回默认消息
            return getDefaultMessage(key, args);
        }

        // 替换参数
        for (int i = 0; i < args.length; i++) {
            message = message.replace("{" + i + "}", args[i]);
        }

        // 添加前缀
        String prefix = messages.getString("prefix", "&6[&eGreatTPA&6]");
        if (!key.equals("prefix") && !key.startsWith("help.")) {
            message = prefix + " " + message;
        }

        return message;
    }

    private String getDefaultMessage(String key, String... args) {
        // 提供一些默认消息
        switch (key) {
            case "tpareload.reloaded":
                return "&a配置已重载完成";
            case "feature-disabled":
                return "&c该功能已被禁用: &e" + (args.length > 0 ? args[0] : "");
            case "no-permission":
                return "&c你没有权限使用此命令!";
            case "player-offline":
                return "&c玩家不在线或不存在!";
            default:
                return "&c消息未配置: " + key;
        }
    }

    public String parseColor(String text) {
        if (text == null) return "";

        // 支持十六进制颜色代码（1.16+）
        if (!isLegacyVersion()) {
            Matcher matcher = HEX_PATTERN.matcher(text);
            StringBuffer result = new StringBuffer();

            while (matcher.find()) {
                String hex = matcher.group(1);
                matcher.appendReplacement(result, "§x§" + hex.charAt(0) + "§" + hex.charAt(1) +
                        "§" + hex.charAt(2) + "§" + hex.charAt(3) + "§" + hex.charAt(4) + "§" + hex.charAt(5));
            }
            matcher.appendTail(result);

            // 传统颜色代码
            return result.toString().replace('&', '§');
        } else {
            // 对于1.15及以下版本，只支持传统颜色代码
            return text.replace('&', '§');
        }
    }

    private Component parseColorComponent(String text) {
        return serializer.deserialize(parseColor(text));
    }

    private boolean isLegacyVersion() {
        String version = plugin.getServer().getVersion();
        return version.contains("1.8") || version.contains("1.9") ||
                version.contains("1.10") || version.contains("1.11") ||
                version.contains("1.12") || version.contains("1.13") ||
                version.contains("1.14") || version.contains("1.15");
    }
}