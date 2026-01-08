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

        if (!checkFeatureEnabled(sender, "tpagui")) return true;

        if (args.length < 1) {
            messageUtil.sendMessage(player, "tpagui.usage");
            return true;
        }

        String guiType = args[0].toLowerCase();

        switch (guiType) {
            case "back":
                if (!plugin.getConfig().getBoolean("command-settings.tpagui.enable-back", true)) {
                    messageUtil.sendMessage(player, "featureDisabled", "tpagui-back");
                    break;
                }
                plugin.getGuiManager().openBackGUI(player);
                break;
            case "home":
                if (!plugin.getConfig().getBoolean("command-settings.tpagui.enable-home", true)) {
                    messageUtil.sendMessage(player, "featureDisabled", "tpagui-home");
                    break;
                }
                plugin.getGuiManager().openHomeGUI(player);
                break;
            case "panel":
            case "control":
                if (!plugin.getConfig().getBoolean("command-settings.tpagui.enable-panel", true)) {
                    messageUtil.sendMessage(player, "featureDisabled", "tpagui-panel");
                    break;
                }
                plugin.getGuiManager().openControlPanel(player);
                break;
            case "email":
                if (!plugin.getConfig().getBoolean("command-settings.tpagui.enable-email", true)) {
                    messageUtil.sendMessage(player, "featureDisabled", "tpagui-email");
                    break;
                }
                plugin.getGuiManager().openHomeMailGUI(player);
                break;
            case "tpa":
                if (!plugin.getConfig().getBoolean("command-settings.tpagui.enable-tpa", true)) {
                    messageUtil.sendMessage(player, "featureDisabled", "tpagui-tpa");
                    break;
                }
                plugin.getGuiManager().openTpaGUI(player, 1);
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
            return Arrays.asList("back", "home", "panel", "email", "tpa");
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
