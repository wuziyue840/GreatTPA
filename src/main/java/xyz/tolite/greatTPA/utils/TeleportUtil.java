package xyz.tolite.greatTPA.utils;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.Random;
import java.util.logging.Level;

public class TeleportUtil {

    private final GreatTPA plugin;
    private final Random random;

    public TeleportUtil(GreatTPA plugin) {
        this.plugin = plugin;
        this.random = new Random();
    }

    /**
     * 检查两个位置是否在同一维度
     */
    public boolean isSameDimension(Location loc1, Location loc2) {
        if (loc1 == null || loc2 == null) return false;
        return loc1.getWorld() != null && loc2.getWorld() != null &&
                loc1.getWorld().getUID().equals(loc2.getWorld().getUID());
    }

    /**
     * 检查两个玩家是否在同一维度
     */
    public boolean isSameDimension(Player player1, Player player2) {
        return isSameDimension(player1.getLocation(), player2.getLocation());
    }

    /**
     * 生成安全的随机传送位置
     */
    public Location generateRandomLocation(Player player, int minDistance, int maxDistance) {
        if (player == null || !player.isOnline()) return null;

        Location currentLoc = player.getLocation();
        World world = currentLoc.getWorld();

        if (world == null) return null;

        int attempts = 0;
        int maxAttempts = 50;

        while (attempts < maxAttempts) {
            attempts++;

            // 生成随机角度和距离
            double angle = random.nextDouble() * 2 * Math.PI;
            double distance = minDistance + random.nextDouble() * (maxDistance - minDistance);

            // 计算新位置
            double x = currentLoc.getX() + Math.cos(angle) * distance;
            double z = currentLoc.getZ() + Math.sin(angle) * distance;

            // 获取地面高度
            int y = getSafeY(world, (int) x, (int) z);

            if (y != -1) {
                Location newLoc = new Location(world, x + 0.5, y, z + 0.5);

                // 检查位置是否安全
                if (isSafeLocation(newLoc)) {
                    return newLoc;
                }
            }
        }

        plugin.getLogger().warning("无法为玩家 " + player.getName() + " 找到安全的随机传送位置");
        return null;
    }

    /**
     * 获取安全的地面高度
     */
    private int getSafeY(World world, int x, int z) {
        // 获取世界最高建筑高度
        int maxHeight = world.getMaxHeight();

        // 从最高点向下搜索安全位置
        for (int y = maxHeight - 1; y > 0; y--) {
            Location checkLoc = new Location(world, x, y, z);

            // 检查当前位置是否可站立
            if (isSolid(checkLoc) &&
                    !isSolid(checkLoc.clone().add(0, 1, 0)) &&
                    !isSolid(checkLoc.clone().add(0, 2, 0))) {
                return y + 1; // 返回脚部位置
            }
        }

        return -1; // 未找到安全位置
    }

    /**
     * 检查位置是否安全（非液体、非危险方块等）
     */
    public boolean isSafeLocation(Location location) {
        if (location == null) return false;

        World world = location.getWorld();
        if (world == null) return false;

        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        // 检查脚部方块
        Location feet = new Location(world, x, y, z);
        if (isDangerous(feet)) return false;

        // 检查头部方块
        Location head = new Location(world, x, y + 1, z);
        if (isDangerous(head)) return false;

        // 检查站立方块
        Location ground = new Location(world, x, y - 1, z);
        if (!isSolid(ground)) return false;

        return true;
    }

    /**
     * 检查方块是否是危险的（液体、岩浆、仙人掌等）
     */
    private boolean isDangerous(Location location) {
        String materialName = location.getBlock().getType().name();

        // 危险方块列表
        return materialName.contains("LAVA") ||
                materialName.contains("WATER") ||
                materialName.contains("CACTUS") ||
                materialName.contains("FIRE") ||
                materialName.contains("MAGMA") ||
                materialName.contains("CAMPFIRE") ||
                materialName.contains("SWEET_BERRY_BUSH") ||
                materialName.contains("WITHER_ROSE");
    }

    /**
     * 检查方块是否是固体（可站立）
     */
    private boolean isSolid(Location location) {
        String materialName = location.getBlock().getType().name();

        // 非固体方块列表
        return !materialName.contains("AIR") &&
                !materialName.contains("WATER") &&
                !materialName.contains("LAVA") &&
                !materialName.contains("GRASS") &&
                !materialName.contains("TALL_GRASS") &&
                !materialName.contains("FLOWER") &&
                !materialName.contains("SAPLING") &&
                !materialName.contains("LEAVES") &&
                !materialName.contains("VINE") &&
                !materialName.contains("SNOW");
    }

    /**
     * 执行安全的传送
     */
    public boolean safeTeleport(Player player, Location target) {
        if (player == null || !player.isOnline() || target == null) {
            return false;
        }

        try {
            // 检查维度
            if (!isSameDimension(player.getLocation(), target)) {
                World targetWorld = target.getWorld();
                if (targetWorld == null) {
                    plugin.getLogger().warning("目标世界不存在: " + target.getWorld());
                    return false;
                }

                // 跨维度传送
                player.teleport(target);
                plugin.getLogger().info(player.getName() + " 跨维度传送到 " + targetWorld.getName());
            } else {
                // 同维度传送
                player.teleport(target);
            }

            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "传送玩家 " + player.getName() + " 时发生错误", e);
            return false;
        }
    }

    /**
     * 检查玩家是否可以传送（不在战斗中、不在载具中等）
     */
    public boolean canTeleport(Player player) {
        if (player == null || !player.isOnline()) return false;

        // 检查玩家是否在载具中
        if (player.isInsideVehicle()) {
            return false;
        }

        // 检查玩家是否在飞行中（可选）
        if (player.isFlying() && !player.hasPermission("greattpa.bypass.flying")) {
            return false;
        }

        // 这里可以添加更多检查，如战斗标签等

        return true;
    }

    /**
     * 获取玩家间的距离
     */
    public double getDistance(Player player1, Player player2) {
        if (player1 == null || player2 == null) return Double.MAX_VALUE;

        if (!isSameDimension(player1, player2)) {
            return Double.MAX_VALUE;
        }

        return player1.getLocation().distance(player2.getLocation());
    }

    /**
     * 计算传送方向（用于粒子效果等）
     */
    public String getDirection(Location from, Location to) {
        if (from == null || to == null || !isSameDimension(from, to)) {
            return "未知";
        }

        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();

        double angle = Math.atan2(dz, dx);
        double degrees = Math.toDegrees(angle);

        if (degrees < 0) {
            degrees += 360;
        }

        if (degrees >= 337.5 || degrees < 22.5) {
            return "东";
        } else if (degrees >= 22.5 && degrees < 67.5) {
            return "东北";
        } else if (degrees >= 67.5 && degrees < 112.5) {
            return "北";
        } else if (degrees >= 112.5 && degrees < 157.5) {
            return "西北";
        } else if (degrees >= 157.5 && degrees < 202.5) {
            return "西";
        } else if (degrees >= 202.5 && degrees < 247.5) {
            return "西南";
        } else if (degrees >= 247.5 && degrees < 292.5) {
            return "南";
        } else {
            return "东南";
        }
    }

    /**
     * 格式化位置信息
     */
    public String formatLocation(Location location) {
        if (location == null) return "未知位置";

        String worldName = location.getWorld() != null ? location.getWorld().getName() : "未知世界";
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        return String.format("%s (%d, %d, %d)", worldName, x, y, z);
    }

    /**
     * 检查位置是否在世界边界内
     */
    public boolean isWithinWorldBorder(Location location) {
        if (location == null || location.getWorld() == null) return false;

        World world = location.getWorld();
        WorldBorder border = world.getWorldBorder();

        double borderSize = border.getSize() / 2;
        Location center = border.getCenter();

        double minX = center.getX() - borderSize;
        double maxX = center.getX() + borderSize;
        double minZ = center.getZ() - borderSize;
        double maxZ = center.getZ() + borderSize;

        double x = location.getX();
        double z = location.getZ();

        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }
}