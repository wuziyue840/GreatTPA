package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Arrays;
import java.util.List;

public class TPAAutoAcceptCommand extends BaseCommand {

    public TPAAutoAcceptCommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) {
            return true;
        }

        Player player = getPlayer(sender);

        if (args.length < 1) {
            messageUtil.sendMessage(player, "tpaautoaccept.usage");
            return true;
        }

        String option = args[0].toLowerCase();
        boolean enable;
        if (option.equals("on")) {
            enable = true;
        } else if (option.equals("off")) {
            enable = false;
        } else {
            messageUtil.sendMessage(player, "tpaautoaccept.usage");
            return true;
        }

        plugin.getRequestManager().setAutoAcceptEnabled(player.getUniqueId(), enable);

        if (enable) {
            messageUtil.sendMessage(player, "tpaautoaccept.enabled");
        } else {
            messageUtil.sendMessage(player, "tpaautoaccept.disabled");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("on", "off");
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpaautoaccept";
    }

    @Override
    public String getDescription() {
        return "设置是否自动同意 /tpa 请求";
    }
}

