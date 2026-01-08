package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.managers.HomeManager;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DelHomeCommand extends BaseCommand {

    private final HomeManager homeManager;

    public DelHomeCommand(GreatTPA plugin) {
        super(plugin);
        this.homeManager = plugin.getHomeManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        // 检查功能是否启用
        if (!checkFeatureEnabled(sender, "tpadelhome")) return true;

        if (args.length < 1) {
            messageUtil.sendMessage(player, "tpadelhome.usage");
            return true;
        }

        String homeName = args[0];

        if (homeManager.deleteHome(player, homeName)) {
            messageUtil.sendMessage(player, "tpadelhome.deleted", homeName);
        } else {
            messageUtil.sendMessage(player, "tpadelhome.notFound", homeName);
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1 && sender instanceof Player) {
            Player player = (Player) sender;
            return homeManager.getHomes(player).stream()
                    .map(home -> home.getHomeName())
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpadelhome";
    }

    @Override
    public String getDescription() {
        return "删除传送点";
    }
}