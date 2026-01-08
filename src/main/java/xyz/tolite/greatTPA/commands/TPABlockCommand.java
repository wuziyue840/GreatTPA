package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TPABlockCommand extends BaseCommand {

    public TPABlockCommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        if (args.length < 1) {
            messageUtil.sendMessage(player, "tpablock.usage");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            messageUtil.sendMessage(player, "player-offline", args[0]);
            return true;
        }

        if (target.equals(player)) {
            messageUtil.sendMessage(player, "tpablock.self");
            return true;
        }

        // 添加阻止
        plugin.getRequestManager().addBlockedPlayer(player.getUniqueId(), target.getUniqueId());
        messageUtil.sendMessage(player, "tpablock.blocked", target.getName());

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpablock";
    }

    @Override
    public String getDescription() {
        return "阻止玩家发送传送请求";
    }
}