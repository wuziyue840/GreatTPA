package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.util.List;

public abstract class BaseCommand {

    protected final GreatTPA plugin;
    protected final MessageUtil messageUtil;

    public BaseCommand(GreatTPA plugin) {
        this.plugin = plugin;
        this.messageUtil = plugin.getMessageUtil();
    }

    public abstract boolean execute(CommandSender sender, String[] args);

    public abstract List<String> onTabComplete(CommandSender sender, String[] args);

    public abstract String getPermission();

    public abstract String getDescription();

    public boolean isPlayerOnly() {
        return true;
    }

    protected boolean checkPlayer(CommandSender sender) {
        if (!(sender instanceof Player)) {
            messageUtil.sendMessage(sender, "该命令只能由玩家执行！");
            return false;
        }
        return true;
    }

    protected Player getPlayer(CommandSender sender) {
        return (Player) sender;
    }

    protected boolean checkFeatureEnabled(String feature) {
        if (feature.equals("back")) {
            return plugin.getConfig().getBoolean("back.enabled", true);
        }
        return plugin.getConfig().getBoolean("command-settings." + feature + ".enabled", true);
    }

    protected boolean checkFeatureEnabled(CommandSender sender, String feature) {
        if (!checkFeatureEnabled(feature)) {
            messageUtil.sendMessage(sender, "featureDisabled", feature);
            return false;
        }
        return true;
    }

    protected String formatTime(long seconds) {
        if (seconds < 60) {
            return seconds + "秒";
        } else {
            return (seconds / 60) + "分" + (seconds % 60) + "秒";
        }
    }
}
