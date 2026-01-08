package xyz.tolite.greatTPA.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TPAUnblockCommand extends BaseCommand {

    public TPAUnblockCommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        if (args.length < 1) {
            messageUtil.sendMessage(player, "tpaunblock.usage");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            messageUtil.sendMessage(player, "player-offline", args[0]);
            return true;
        }

        // 移除阻止
        plugin.getRequestManager().removeBlockedPlayer(player.getUniqueId(), target.getUniqueId());
        messageUtil.sendMessage(player, "tpaunblock.unblocked", target.getName());

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            // 只显示已阻止的玩家
            return plugin.getRequestManager().getPlayerData(((Player) sender).getUniqueId())
                    .getBlockedPlayers().stream()
                    .map(uuid -> Bukkit.getOfflinePlayer(uuid).getName())
                    .filter(name -> name != null && name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpaunblock";
    }

    @Override
    public String getDescription() {
        return "取消阻止玩家";
    }
}