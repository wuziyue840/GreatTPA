package xyz.tolite.greatTPA.commands;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.tasks.TeleportTask;

import java.util.Collections;
import java.util.List;
import java.util.Random;

public class TPARTPCommand extends BaseCommand {

    private final Random random;

    public TPARTPCommand(GreatTPA plugin) {
        super(plugin);
        this.random = new Random();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!checkPlayer(sender)) return true;

        Player player = getPlayer(sender);

        // 检查功能是否启用
        if (!checkFeatureEnabled(sender, "tpartp")) {
            return true;
        }

        // 检查冷却时间
        if (plugin.getCooldownManager().hasCooldown(player, "tpartp")) {
            long cooldown = plugin.getCooldownManager().getCooldown(player, "tpartp");
            messageUtil.sendMessage(player, "cooldown", formatTime(cooldown));
            return true;
        }

        // 获取配置参数
        int minDistance = plugin.getConfig().getInt("command-settings.tpartp.min-distance", 100);
        int maxDistance = plugin.getConfig().getInt("command-settings.tpartp.max-distance", 500);
        int cooldownTime = plugin.getConfig().getInt("command-settings.tpartp.cooldowns", 30);
        int castTime = plugin.getConfig().getInt("command-settings.tpartp.cast-time", 3);
        int waitTime = plugin.getConfig().getInt("command-settings.tpartp.wait-time", 3);
        double maxMoveDistance = plugin.getConfig().getDouble("command-settings.tpartp.max-move-distance", 2.0);

        // 寻找安全位置
        Location safeLocation = findSafeLocation(player.getLocation(), minDistance, maxDistance);
        if (safeLocation == null) {
            messageUtil.sendMessage(player, "tpartp.no-safe-location");
            return true;
        }

        // 设置冷却时间
        plugin.getCooldownManager().setCooldown(player, "tpartp", cooldownTime);

        // 执行传送
        new TeleportTask(plugin, player, safeLocation, castTime, waitTime, maxMoveDistance, "tpartp").start();

        return true;
    }

    private Location findSafeLocation(Location center, int minDistance, int maxDistance) {
        World world = center.getWorld();
        int attempts = 0;
        int maxAttempts = 50;

        while (attempts < maxAttempts) {
            attempts++;

            // 随机角度和距离
            double angle = random.nextDouble() * 2 * Math.PI;
            double distance = minDistance + random.nextDouble() * (maxDistance - minDistance);
            double x = center.getX() + Math.cos(angle) * distance;
            double z = center.getZ() + Math.sin(angle) * distance;

            // 获取世界最高点
            int y = world.getHighestBlockYAt((int) x, (int) z);
            Location location = new Location(world, x, y, z);

            // 检查是否安全（站在固体方块上，且不是液体或危险方块）
            Block block = location.getBlock();
            Block below = block.getRelative(0, -1, 0);
            Block above = block.getRelative(0, 1, 0);

            if (below.getType().isSolid() && !block.isLiquid() && !above.isLiquid() && above.getType() == Material.AIR) {
                // 调整位置到方块上方
                location.setY(y + 1);
                return location;
            }
        }

        return null;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getPermission() {
        return "greattpa.tpartp";
    }

    @Override
    public String getDescription() {
        return "随机传送";
    }

    public String formatTime(long seconds) {
        if (seconds < 60) {
            return seconds + "秒";
        } else {
            return (seconds / 60) + "分" + (seconds % 60) + "秒";
        }
    }
}