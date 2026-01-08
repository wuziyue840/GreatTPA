package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.HomeLocation;
import xyz.tolite.greatTPA.managers.EconomyManager;
import xyz.tolite.greatTPA.managers.HomeManager;
import xyz.tolite.greatTPA.tasks.TeleportTask;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TPAHomeCommand extends BaseCommand {

    private final HomeManager homeManager;
    private final EconomyManager economyManager;

    public TPAHomeCommand(GreatTPA plugin) {
        super(plugin);
        this.homeManager = plugin.getHomeManager();
        this.economyManager = plugin.getEconomyManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        // 如果没有参数，打开GUI
        if (args.length == 0) {
            plugin.getGuiManager().openHomeGUI(player);
            return true;
        }

        String homeName = args[0];
        HomeLocation home = homeManager.getHome(player, homeName);

        if (home == null) {
            messageUtil.sendMessage(player, "tpahome.not-found", homeName);
            return true;
        }

        // 检查经济
        double cost = homeManager.getTeleportCost(player);
        String currencyType = homeManager.getCreateCurrencyType(player); // 使用相同的货币类型逻辑
        
        if (cost > 0 && !currencyType.equals("free") && !economyManager.hasEnough(player, cost, currencyType)) {
            String currencyName = currencyType.equals("points") ? "点券" : "金钱";
            messageUtil.sendMessage(player, "economy.insufficientFunds", economyManager.format(cost, currencyType) + " " + currencyName);
            return true;
        }

        // 扣除费用
        if (cost > 0 && !currencyType.equals("free")) {
            if (!economyManager.withdraw(player, cost, currencyType)) {
                messageUtil.sendMessage(player, "economy.transactionFailed");
                return true;
            }
            String currencyName = currencyType.equals("points") ? "点券" : "金钱";
            messageUtil.sendMessage(player, "economy.paid", economyManager.format(cost, currencyType) + " " + currencyName);
        } else {
            int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
            int currentHomes = homeManager.getHomeCount(player);
            if (currentHomes < freeHomes) {
                messageUtil.sendMessage(player, "economy.free", String.valueOf(freeHomes - currentHomes));
            }
        }

        // 执行传送
        int castTime = plugin.getConfig().getInt("command-settings.tpahome.cast-time", 0);
        int waitTime = plugin.getConfig().getInt("command-settings.tpahome.wait-time", 3);
        double maxMoveDistance = plugin.getConfig().getDouble("command-settings.tpahome.max-move-distance", 3.0);

        new TeleportTask(plugin, player, home.toLocation(), castTime, waitTime, maxMoveDistance, "home").start();

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1 && sender instanceof Player) {
            Player player = (Player) sender;
            return homeManager.getHomes(player).stream()
                    .map(HomeLocation::getHomeName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpahome";
    }

    @Override
    public String getDescription() {
        return "传送到传送点";
    }
}