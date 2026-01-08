package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.managers.EconomyManager;
import xyz.tolite.greatTPA.managers.HomeManager;

import java.util.Arrays;
import java.util.List;

public class SetHomeCommand extends BaseCommand {

    private final HomeManager homeManager;
    private final EconomyManager economyManager;

    public SetHomeCommand(GreatTPA plugin) {
        super(plugin);
        this.homeManager = plugin.getHomeManager();
        this.economyManager = plugin.getEconomyManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        // 检查功能是否启用
        if (!checkFeatureEnabled(sender, "tpasethome")) return true;

        if (args.length < 1) {
            messageUtil.sendMessage(player, "tpasethome.usage");
            return true;
        }

        String homeName = args[0];

        // 检查家园名称是否合法
        if (!isValidHomeName(homeName)) {
            messageUtil.sendMessage(player, "tpasethome.invalidName");
            return true;
        }

        // 检查家园数量限制
        int currentHomes = homeManager.getHomeCount(player);
        int maxHomes = homeManager.getMaxHomes(player);

        if (currentHomes >= maxHomes && !homeManager.getHomes(player).stream()
                .anyMatch(home -> home.getHomeName().equalsIgnoreCase(homeName))) {
            messageUtil.sendMessage(player, "tpasethome.maxHomes", String.valueOf(maxHomes));
            return true;
        }

        // 检查经济
        double cost = homeManager.getCreateCost(player);
        String currencyType = homeManager.getCreateCurrencyType(player);
        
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
            if (currentHomes < freeHomes) {
                messageUtil.sendMessage(player, "economy.free", String.valueOf(freeHomes - currentHomes));
            }
        }

        // 创建家园
        if (homeManager.createHome(player, homeName, player.getLocation())) {
            messageUtil.sendMessage(player, "tpasethome.created", homeName);
        } else {
            messageUtil.sendMessage(player, "tpasethome.failed", homeName);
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
                    .toList();
        }
        return Arrays.asList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpasethome";
    }

    @Override
    public String getDescription() {
        return "设置传送点";
    }

    private boolean isValidHomeName(String name) {
        return name.matches("[a-zA-Z0-9_\\-]{1,16}");
    }
}