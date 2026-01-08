package xyz.tolite.greatTPA.managers;

import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.logging.Level;
import java.util.UUID;

public class EconomyManager {

    private final GreatTPA plugin;
    private Economy vaultEconomy;
    private PlayerPointsAPI playerPointsAPI;
    private boolean economyEnabled;
    private String currencyType;

    public EconomyManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.economyEnabled = true;
        // 读取默认显示的货币类型（仅用于无类型方法的回退格式化）
        Object usePointsObj = plugin.getConfig().get("homes.use-points");
        if (usePointsObj instanceof Boolean) {
            this.currencyType = ((Boolean) usePointsObj) ? "points" : "money";
        } else {
            this.currencyType = "points".equals(plugin.getConfig().getString("homes.use-points", "points")) ? "points" : "money";
        }
        setupEconomy();
    }

    private void setupEconomy() {
        boolean hookedVault = setupVault();
        boolean hookedPoints = setupPlayerPoints();
        if (hookedVault) {
            plugin.getLogger().info("已成功挂钩 Vault 经济系统");
        }
        if (hookedPoints) {
            plugin.getLogger().info("已成功挂钩 PlayerPoints 经济系统");
        }
        if (!hookedVault && !hookedPoints) {
            plugin.getLogger().warning("未找到可用的经济系统 (Vault/PlayerPoints)，经济功能将禁用");
            economyEnabled = false;
        }
    }

    private boolean setupVault() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return false;
        }

        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }

        vaultEconomy = rsp.getProvider();
        return vaultEconomy != null;
    }

    private boolean setupPlayerPoints() {
        if (Bukkit.getPluginManager().getPlugin("PlayerPoints") == null) {
            return false;
        }

        PlayerPoints playerPoints = (PlayerPoints) Bukkit.getPluginManager().getPlugin("PlayerPoints");
        if (playerPoints == null) {
            return false;
        }

        playerPointsAPI = playerPoints.getAPI();
        return playerPointsAPI != null;
    }

    public boolean hasEnough(Player player, double amount) {
        if (!economyEnabled) return true;

        if (currencyType.equalsIgnoreCase("money")) {
            return vaultEconomy != null && vaultEconomy.has(player, amount);
        } else if (currencyType.equalsIgnoreCase("points")) {
            return playerPointsAPI != null && playerPointsAPI.look(player.getUniqueId()) >= (int) amount;
        }

        return true;
    }
    
    /**
     * 检查玩家是否有足够的指定类型货币
     * @param player 玩家
     * @param amount 金额
     * @param currencyType 货币类型 ("money" 或 "points")
     * @return 是否有足够的货币
     */
    public boolean hasEnough(Player player, double amount, String currencyType) {
        if (!economyEnabled) return true;

        if (currencyType.equalsIgnoreCase("money")) {
            return vaultEconomy != null && vaultEconomy.has(player, amount);
        } else if (currencyType.equalsIgnoreCase("points")) {
            return playerPointsAPI != null && playerPointsAPI.look(player.getUniqueId()) >= (int) amount;
        }

        return true;
    }

    public boolean withdraw(Player player, double amount) {
        if (!economyEnabled) return true;

        if (currencyType.equalsIgnoreCase("money")) {
            return vaultEconomy != null && vaultEconomy.withdrawPlayer(player, amount).transactionSuccess();
        } else if (currencyType.equalsIgnoreCase("points")) {
            return playerPointsAPI != null && playerPointsAPI.take(player.getUniqueId(), (int) amount);
        }

        return true;
    }
    
    /**
     * 从玩家账户扣除指定类型的货币
     * @param player 玩家
     * @param amount 金额
     * @param currencyType 货币类型 ("money" 或 "points")
     * @return 是否成功扣除
     */
    public boolean withdraw(Player player, double amount, String currencyType) {
        if (!economyEnabled) return true;

        if (currencyType.equalsIgnoreCase("money")) {
            return vaultEconomy != null && vaultEconomy.withdrawPlayer(player, amount).transactionSuccess();
        } else if (currencyType.equalsIgnoreCase("points")) {
            return playerPointsAPI != null && playerPointsAPI.take(player.getUniqueId(), (int) amount);
        }

        return true;
    }

    public boolean deposit(UUID playerUUID, double amount, String currencyType) {
        if (!economyEnabled) return true;

        if (currencyType.equalsIgnoreCase("money")) {
            return vaultEconomy != null && vaultEconomy.depositPlayer(Bukkit.getOfflinePlayer(playerUUID), amount).transactionSuccess();
        } else if (currencyType.equalsIgnoreCase("points")) {
            return playerPointsAPI != null && playerPointsAPI.give(playerUUID, (int) amount);
        }

        return true;
    }

    public double getBalance(Player player) {
        if (!economyEnabled) return 0;

        if (currencyType.equalsIgnoreCase("money")) {
            return vaultEconomy != null ? vaultEconomy.getBalance(player) : 0;
        } else if (currencyType.equalsIgnoreCase("points")) {
            return playerPointsAPI != null ? playerPointsAPI.look(player.getUniqueId()) : 0;
        }

        return 0;
    }

    public boolean isEconomyEnabled() {
        return economyEnabled;
    }

    public String getCurrencyType() {
        return currencyType;
    }

    public String format(double amount) {
        if (currencyType.equalsIgnoreCase("money")) {
            return vaultEconomy != null ? vaultEconomy.format(amount) : String.valueOf(amount);
        } else if (currencyType.equalsIgnoreCase("points")) {
            return (int) amount + " 点券";
        }

        return String.valueOf(amount);
    }
    
    /**
     * 格式化指定类型的货币金额
     * @param amount 金额
     * @param currencyType 货币类型 ("money" 或 "points")
     * @return 格式化后的金额字符串
     */
    public String format(double amount, String currencyType) {
        // 确保只处理money和points两种货币类型
        if (currencyType.equalsIgnoreCase("money")) {
            return vaultEconomy != null ? vaultEconomy.format(amount) : String.valueOf(amount);
        } else if (currencyType.equalsIgnoreCase("points")) {
            return (int) amount + " 点券";
        }

        return String.valueOf(amount);
    }
    
    /**
     * 检查玩家是否有足够的点券
     * @param player 玩家
     * @param points 点券数量
     * @return 是否有足够的点券
     */
    public boolean hasEnoughPoints(Player player, int points) {
        if (!economyEnabled) return true;
        return playerPointsAPI != null && playerPointsAPI.look(player.getUniqueId()) >= points;
    }
    
    /**
     * 扣除玩家点券
     * @param player 玩家
     * @param points 点券数量
     * @return 是否成功扣除
     */
    public boolean withdrawPoints(Player player, int points) {
        if (!economyEnabled) return true;
        return playerPointsAPI != null && playerPointsAPI.take(player.getUniqueId(), points);
    }
}
