package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Arrays;
import java.util.List;

public class TPAHomeMailClearCommand extends BaseCommand {

    public TPAHomeMailClearCommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean isPlayerOnly() {
        return false;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length < 1) {
            messageUtil.sendMessage(sender, "tpahomemailclear.usage");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (target == null || target.getUniqueId() == null) {
            messageUtil.sendMessage(sender, "playerOffline", args[0]);
            return true;
        }

        plugin.getHomeMailManager().clearMails(target.getUniqueId());
        messageUtil.sendMessage(sender, "homemail.admin.cleared-player", target.getName() == null ? args[0] : target.getName());

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(player -> player.getName())
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpahomemail.admin";
    }

    @Override
    public String getDescription() {
        return "清空指定玩家的家园邮件";
    }
}

