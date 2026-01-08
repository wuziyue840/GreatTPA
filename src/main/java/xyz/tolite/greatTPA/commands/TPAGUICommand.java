package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Arrays;
import java.util.List;

public class TPAGUICommand extends BaseCommand {

    public TPAGUICommand(GreatTPA plugin) {
        super(plugin);
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        if (args.length < 1) {
            messageUtil.sendMessage(player, "tpagui.usage");
            return true;
        }

        String guiType = args[0].toLowerCase();

        switch (guiType) {
            case "back":
                plugin.getGuiManager().openBackGUI(player);
                break;
            case "home":
                plugin.getGuiManager().openHomeGUI(player);
                break;
            case "panel":
            case "control":
                plugin.getGuiManager().openControlPanel(player);
                break;
            case "email":
                plugin.getGuiManager().openHomeMailGUI(player);
                break;
            default:
                messageUtil.sendMessage(player, "tpagui.invalid-type");
                break;
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("back", "home", "panel", "email");
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpagui";
    }

    @Override
    public String getDescription() {
        return "打开GUI界面";
    }
}
