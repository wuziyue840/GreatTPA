package xyz.tolite.greatTPA.managers;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.DatabaseManager;
import xyz.tolite.greatTPA.database.models.HomeLocation;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class HomeManager {

    private final GreatTPA plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, Map<String, HomeLocation>> playerHomes;

    public HomeManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.databaseManager = plugin.getDatabaseManager();
        this.playerHomes = new ConcurrentHashMap<>();
    }

    public boolean createHome(Player player, String homeName, Location location) {
        UUID playerUUID = player.getUniqueId();

        // 检查家园数量限制
        int maxHomes = plugin.getConfig().getInt("homes.max-homes", 15);
        Map<String, HomeLocation> homes = getPlayerHomes(playerUUID);

        if (homes.size() >= maxHomes && !homes.containsKey(homeName.toLowerCase())) {
            return false; // 达到上限且不是替换现有家园
        }

        HomeLocation home = new HomeLocation(
                playerUUID,
                homeName,
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch(),
                System.currentTimeMillis()
        );

        // 保存到数据库
        databaseManager.saveHomeLocation(home);

        // 更新内存缓存
        homes.put(homeName.toLowerCase(), home);

        // 如果超过限制，删除最旧的家园
        if (homes.size() > maxHomes) {
            removeOldestHome(playerUUID, homes, maxHomes);
        }

        return true;
    }

    public boolean deleteHome(Player player, String homeName) {
        UUID playerUUID = player.getUniqueId();
        Map<String, HomeLocation> homes = getPlayerHomes(playerUUID);

        // 使用小写键名查找
        String lowerHomeName = homeName.toLowerCase();
        if (homes.containsKey(lowerHomeName)) {
            HomeLocation home = homes.remove(lowerHomeName);
            databaseManager.deleteHomeLocation(playerUUID, home.getHomeName()); // 使用原始名称删除
            return true;
        }

        return false;
    }

    public HomeLocation getHome(Player player, String homeName) {
        return getPlayerHomes(player.getUniqueId()).get(homeName.toLowerCase());
    }

    public List<HomeLocation> getHomes(Player player) {
        return new ArrayList<>(getPlayerHomes(player.getUniqueId()).values());
    }

    public int getHomeCount(Player player) {
        return getPlayerHomes(player.getUniqueId()).size();
    }

    public int getMaxHomes(Player player) {
        return plugin.getConfig().getInt("homes.max-homes", 15);
    }

    public double getCreateCost(Player player) {
        int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
        int freeHomesPer = plugin.getConfig().getInt("homes.free-homes-per", 3);
        int currentHomes = getHomeCount(player);
        
        // 如果当前家数量小于免费家数量，则创建费用为0
        if (currentHomes < freeHomes) {
            return 0;
        }
        
        // 检查是否可以使用金币创建家园
        int paidHomesCount = currentHomes - freeHomes;
        if (freeHomesPer > 0 && paidHomesCount < freeHomesPer) {
            // 使用金币创建家园
            return getMoneyHomeCost(paidHomesCount);
        }
        
        // 超过金币创建限制，使用点券
        return plugin.getConfig().getDouble("homes.cost-per-home", 100);
    }
    
    /**
     * 获取金币创建家园的费用
     * @param index 第几个付费家园（从0开始）
     * @return 创建费用
     */
    private double getMoneyHomeCost(int index) {
        // 获取级数价格配置
        List<Integer> priceList = plugin.getConfig().getIntegerList("homes.free-homes-per-price");
        
        if (priceList.isEmpty()) {
            // 如果没有配置价格列表，使用默认价格
            return plugin.getConfig().getDouble("homes.cost-per-home", 100);
        }
        
        // 根据索引获取价格，如果索引超出范围，循环使用价格列表
        int priceIndex = index % priceList.size();
        return priceList.get(priceIndex);
    }
    
    /**
     * 获取创建家园的货币类型
     * @param player 玩家
     * @return 货币类型 ("money" 或 "points")
     */
    public String getCreateCurrencyType(Player player) {
        int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
        int freeHomesPer = plugin.getConfig().getInt("homes.free-homes-per", 3);
        int currentHomes = getHomeCount(player);
        
        // 如果当前家数量小于免费家数量，则不需要货币
        if (currentHomes < freeHomes) {
            return "free";
        }
        
        // 检查是否可以使用金币创建家园
        int paidHomesCount = currentHomes - freeHomes;
        if (freeHomesPer > 0 && paidHomesCount < freeHomesPer) {
            // 使用金币创建家园
            return "money";
        }
        
        // 超过金币创建限制，使用点券
        return "points";
    }

    public double getTeleportCost(Player player) {
        int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
        int freeHomesPer = plugin.getConfig().getInt("homes.free-homes-per", 3);
        int currentHomes = getHomeCount(player);
        
        // 如果当前家数量小于免费家数量，则传送费用为0
        if (currentHomes < freeHomes) {
            return 0;
        }
        
        // 检查是否可以使用金币创建家园
        int paidHomesCount = currentHomes - freeHomes;
        if (freeHomesPer > 0 && paidHomesCount < freeHomesPer) {
            // 使用金币创建家园
            return getMoneyHomeCost(paidHomesCount);
        }
        
        // 超过金币创建限制，使用点券
        return plugin.getConfig().getDouble("homes.cost-per-home", 100);
    }

    private Map<String, HomeLocation> getPlayerHomes(UUID playerUUID) {
        return playerHomes.computeIfAbsent(playerUUID, k -> {
            Map<String, HomeLocation> homes = new HashMap<>();
            List<HomeLocation> homeList = databaseManager.getHomeLocations(playerUUID);
            for (HomeLocation home : homeList) {
                homes.put(home.getHomeName().toLowerCase(), home);
            }
            return homes;
        });
    }

    private void removeOldestHome(UUID playerUUID, Map<String, HomeLocation> homes, int maxHomes) {
        // 找到最旧的家园
        HomeLocation oldest = null;
        for (HomeLocation home : homes.values()) {
            if (oldest == null || home.getCreatedAt() < oldest.getCreatedAt()) {
                oldest = home;
            }
        }

        if (oldest != null) {
            homes.remove(oldest.getHomeName().toLowerCase());
            databaseManager.deleteHomeLocation(playerUUID, oldest.getHomeName());
        }
    }

    public void loadPlayerHomes(UUID playerUUID) {
        // 预加载玩家家园数据
        getPlayerHomes(playerUUID);
    }
}