package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Collections;
import java.util.List;

public class TPAReloadCommand extends BaseCommand {

    public TPAReloadCommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("greattpa.admin")) {
            messageUtil.sendMessage(sender, "noPermission");
            return true;
        }

        plugin.getConfigUtil().reloadConfigs();
        messageUtil.loadMessages();

        messageUtil.sendMessage(sender, "tpareload.reloaded");
        plugin.getLogger().info("配置已重新加载");

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getPermission() {
        return "greattpa.reload";
    }

    @Override
    public String getDescription() {
        return "重载插件配置";
    }

    @Override
    public boolean isPlayerOnly() {
        return false;
    }
}