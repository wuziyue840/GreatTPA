package xyz.tolite.greatTPA.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.DeathLocation;
import xyz.tolite.greatTPA.managers.EconomyManager;
import xyz.tolite.greatTPA.tasks.TeleportTask;

import java.util.Collections;
import java.util.List;

public class BackCommand extends BaseCommand {

    private final EconomyManager economyManager;

    public BackCommand(GreatTPA plugin) {
        super(plugin);
        this.economyManager = plugin.getEconomyManager();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        // 检查功能是否启用
        if (!checkFeatureEnabled(sender, "back")) return true;

        // 获取最后死亡位置
        DeathLocation lastDeath = plugin.getDeathManager().getLastDeathLocation(player.getUniqueId());
        if (lastDeath == null) {
            messageUtil.sendMessage(player, "noDeathLocation");
            return true;
        }

        // 检查经济 - 回到上次死亡点总是免费
        double cost = 0;

        if (cost > 0 && !economyManager.hasEnough(player, cost)) {
            messageUtil.sendMessage(player, "economy.insufficientFunds", economyManager.format(cost));
            return true;
        }

        // 扣除费用
        if (cost > 0) {
            if (!economyManager.withdraw(player, cost)) {
                messageUtil.sendMessage(player, "economy.transactionFailed");
                return true;
            }
            messageUtil.sendMessage(player, "economy.paid", economyManager.format(cost));
        }

        // 执行传送
        int castTime = plugin.getConfig().getInt("back.cast-time", 0);
        int waitTime = plugin.getConfig().getInt("back.wait-time", 0);
        double maxMoveDistance = plugin.getConfig().getDouble("back.max-move-distance", 0);

        new TeleportTask(plugin, player, lastDeath.toLocation(), castTime, waitTime, maxMoveDistance, "back").start();
        messageUtil.sendMessage(player, "back.success");

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getPermission() {
        return "greattpa.back";
    }

    @Override
    public String getDescription() {
        return "传送到最后死亡地点";
    }
}