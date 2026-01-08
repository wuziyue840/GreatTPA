package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Collections;
import java.util.List;

public class TPAHomeMailGUICommand extends BaseCommand {

    public TPAHomeMailGUICommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) {
            return true;
        }
        Player player = getPlayer(sender);
        plugin.getGuiManager().openHomeMailGUI(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpahomemail";
    }

    @Override
    public String getDescription() {
        return "打开家园传送消息界面";
    }
}

