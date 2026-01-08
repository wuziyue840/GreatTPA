package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Collections;
import java.util.List;

public class ToggleCommand extends BaseCommand {

    public ToggleCommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);
        boolean currentState = plugin.getRequestManager().isToggleEnabled(player.getUniqueId());
        boolean newState = !currentState;

        plugin.getRequestManager().setToggleEnabled(player.getUniqueId(), newState);

        if (newState) {
            messageUtil.sendMessage(player, "toggle.enabled");
        } else {
            messageUtil.sendMessage(player, "toggle.disabled");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpatoggle";
    }

    @Override
    public String getDescription() {
        return "切换免打扰模式";
    }
}