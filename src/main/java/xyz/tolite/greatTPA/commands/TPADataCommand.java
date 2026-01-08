package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.DataConverter;

import java.util.Arrays;
import java.util.List;

public class TPADataCommand extends BaseCommand {

    private final DataConverter dataConverter;

    public TPADataCommand(GreatTPA plugin) {
        super(plugin);
        this.dataConverter = new DataConverter(plugin, plugin.getDatabaseManager());
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission("greattpa.admin")) {
            messageUtil.sendMessage(sender, "noPermission");
            return true;
        }

        if (args.length < 1) {
            messageUtil.sendMessage(sender, "tpadata.usage");
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "convert":
                if (args.length < 2) {
                    messageUtil.sendMessage(sender, "tpadata.convertUsage");
                    return true;
                }
                String targetType = args[1].toLowerCase();
                if (dataConverter.convertDatabase(targetType)) {
                    messageUtil.sendMessage(sender, "tpadata.convertSuccess", targetType);
                } else {
                    messageUtil.sendMessage(sender, "tpadata.convertFailed", targetType);
                }
                break;

            case "import":
                if (args.length < 2) {
                    messageUtil.sendMessage(sender, "tpadata.importUsage");
                    return true;
                }
                String importConfig = args[1];
                if (plugin.getConfigUtil().importConfig(importConfig)) {
                    messageUtil.sendMessage(sender, "tpadata.importSuccess", importConfig);
                } else {
                    messageUtil.sendMessage(sender, "tpadata.importFailed", importConfig);
                }
                break;

            case "export":
                if (args.length < 2) {
                    messageUtil.sendMessage(sender, "tpadata.exportUsage");
                    return true;
                }
                String exportConfig = args[1];
                if (plugin.getConfigUtil().exportConfig(exportConfig)) {
                    messageUtil.sendMessage(sender, "tpadata.exportSuccess", exportConfig);
                } else {
                    messageUtil.sendMessage(sender, "tpadata.exportFailed", exportConfig);
                }
                break;

            case "clean":
                if (dataConverter.cleanDatabase()) {
                    messageUtil.sendMessage(sender, "tpadata.cleanSuccess");
                } else {
                    messageUtil.sendMessage(sender, "tpadata.cleanFailed");
                }
                break;

            default:
                messageUtil.sendMessage(sender, "tpadata.invalidSubcommand");
                break;
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("convert", "import", "export", "clean");
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("convert")) {
                return Arrays.asList("mysql", "sqlite");
            } else if (args[0].equalsIgnoreCase("import") || args[0].equalsIgnoreCase("export")) {
                return Arrays.asList("config", "messages", "back", "home", "control_panel");
            }
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.admin";
    }

    @Override
    public String getDescription() {
        return "数据管理命令";
    }

    @Override
    public boolean isPlayerOnly() {
        return false;
    }
}