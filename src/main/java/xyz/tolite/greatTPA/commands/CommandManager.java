package xyz.tolite.greatTPA.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.util.*;

public class CommandManager implements CommandExecutor, TabCompleter {

    private final GreatTPA plugin;
    private final Map<String, BaseCommand> commands;
    private final MessageUtil messageUtil;

    public CommandManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.commands = new HashMap<>();
        this.messageUtil = plugin.getMessageUtil();
    }

    public void registerCommands() {
        // 注册所有命令
        registerCommand("tpa", new TPACommand(plugin));
        registerCommand("tpahere", new TPAHereCommand(plugin));
        registerCommand("tpaaccept", new TPAAcceptCommand(plugin));
        registerCommand("tpadeny", new TPADenyCommand(plugin));
        registerCommand("tpacancel", new TPACancelCommand(plugin));
        registerCommand("tpatoggle", new ToggleCommand(plugin));
        registerCommand("tpaautoaccept", new TPAAutoAcceptCommand(plugin));
        registerCommand("back", new BackCommand(plugin));
        registerCommand("tpartp", new TPARTPCommand(plugin));
        registerCommand("tpahelp", new TPAHelpCommand(plugin));
        registerCommand("tpalist", new TPAListCommand(plugin));
        registerCommand("tpablock", new TPABlockCommand(plugin));
        registerCommand("tpaunblock", new TPAUnblockCommand(plugin));
        registerCommand("tpareload", new TPAReloadCommand(plugin));
        registerCommand("tpasethome", new SetHomeCommand(plugin));
        registerCommand("tpahome", new TPAHomeCommand(plugin));
        registerCommand("tpadelhome", new DelHomeCommand(plugin));
        registerCommand("tpagui", new TPAGUICommand(plugin));
        registerCommand("tpadata", new TPADataCommand(plugin));
        registerCommand("tpatphome", new TPATPHomeCommand(plugin));
        registerCommand("tpahomeset", new TPAHomeSetCommand(plugin));
        registerCommand("tpahomemailclear", new TPAHomeMailClearCommand(plugin));
        registerCommand("tpahomemailclearall", new TPAHomeMailClearAllCommand(plugin));
    }

    private void registerCommand(String name, BaseCommand command) {
        commands.put(name, command);
        plugin.getCommand(name).setExecutor(this);
        plugin.getCommand(name).setTabCompleter(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        BaseCommand cmd = commands.get(command.getName().toLowerCase());
        if (cmd != null) {
            // 检查权限
            String configuredPerm = plugin.getConfig().getString("permissions." + command.getName().toLowerCase(), cmd.getPermission());
            if (!sender.hasPermission(configuredPerm)) {
                messageUtil.sendMessage(sender, "no-permission");
                return true;
            }

            // 检查是否是玩家命令
            if (cmd.isPlayerOnly() && !(sender instanceof Player)) {
                sender.sendMessage("§c该命令只能由玩家执行!");
                return true;
            }

            // 执行命令
            return cmd.execute(sender, args);
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        BaseCommand cmd = commands.get(command.getName().toLowerCase());
        if (cmd != null && sender.hasPermission(cmd.getPermission())) {
            return cmd.onTabComplete(sender, args);
        }
        return Collections.emptyList();
    }
}
