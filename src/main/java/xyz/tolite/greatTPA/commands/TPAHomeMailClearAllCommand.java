package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Arrays;
import java.util.List;

public class TPAHomeMailClearAllCommand extends BaseCommand {

    public TPAHomeMailClearAllCommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean isPlayerOnly() {
        return false;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        plugin.getHomeMailManager().clearAllMails();
        messageUtil.sendMessage(sender, "homemail.admin.cleared-all");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpahomemail.admin";
    }

    @Override
    public String getDescription() {
        return "清空所有玩家的家园邮件";
    }
}

