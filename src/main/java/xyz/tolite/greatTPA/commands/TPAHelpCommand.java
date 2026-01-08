package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Arrays;
import java.util.List;

public class TPAHelpCommand extends BaseCommand {

    public TPAHelpCommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        // 发送帮助信息
        messageUtil.sendMessage(sender, "help.header");

        // 基础命令
        if (sender.hasPermission("greattpa.tpa")) {
            messageUtil.sendMessage(sender, "help.tpa");
        }
        if (sender.hasPermission("greattpa.tpahere")) {
            messageUtil.sendMessage(sender, "help.tpahere");
        }
        if (sender.hasPermission("greattpa.tpaaccept")) {
            messageUtil.sendMessage(sender, "help.tpaaccept");
        }
        if (sender.hasPermission("greattpa.tpadeny")) {
            messageUtil.sendMessage(sender, "help.tpadeny");
        }
        if (sender.hasPermission("greattpa.tpacancel")) {
            messageUtil.sendMessage(sender, "help.tpacancel");
        }
        if (sender.hasPermission("greattpa.back")) {
            messageUtil.sendMessage(sender, "help.back");
        }
        if (sender.hasPermission("greattpa.tpahome")) {
            messageUtil.sendMessage(sender, "help.tpahome");
        }
        if (sender.hasPermission("greattpa.tpasethome")) {
            messageUtil.sendMessage(sender, "help.tpasethome");
        }

        // 高级命令
        if (sender.hasPermission("greattpa.tpatoggle")) {
            messageUtil.sendMessage(sender, "help.tpatoggle");
        }
        if (sender.hasPermission("greattpa.tpalist")) {
            messageUtil.sendMessage(sender, "help.tpalist");
        }
        if (sender.hasPermission("greattpa.tpablock")) {
            messageUtil.sendMessage(sender, "help.tpablock");
        }
        if (sender.hasPermission("greattpa.tpaunblock")) {
            messageUtil.sendMessage(sender, "help.tpaunblock");
        }
        if (sender.hasPermission("greattpa.tpagui")) {
            messageUtil.sendMessage(sender, "help.tpagui");
        }

        // 管理员命令
        if (sender.hasPermission("greattpa.admin")) {
            messageUtil.sendMessage(sender, "help.adminHeader");
            messageUtil.sendMessage(sender, "help.tpareload");
            messageUtil.sendMessage(sender, "help.tpadata");
        }

        messageUtil.sendMessage(sender, "help.footer");

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpahelp";
    }

    @Override
    public String getDescription() {
        return "显示帮助信息";
    }

    @Override
    public boolean isPlayerOnly() {
        return false;
    }
}