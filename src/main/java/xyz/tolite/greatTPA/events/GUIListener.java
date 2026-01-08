package xyz.tolite.greatTPA.events;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.DeathLocation;
import xyz.tolite.greatTPA.database.models.HomeLocation;
import xyz.tolite.greatTPA.gui.GUIManager;
import xyz.tolite.greatTPA.managers.EconomyManager;
import xyz.tolite.greatTPA.managers.HomeManager;
import xyz.tolite.greatTPA.tasks.TeleportTask;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GUIListener implements Listener {

    private final GreatTPA plugin;
    private final GUIManager guiManager;
    private final MessageUtil messageUtil;
    private final EconomyManager economyManager;
    private final HomeManager homeManager;

    // 存储等待输入家园名称的玩家
    private final Map<UUID, Boolean> awaitingHomeName;

    public GUIListener(GreatTPA plugin) {
        this.plugin = plugin;
        this.guiManager = plugin.getGuiManager();
        this.messageUtil = plugin.getMessageUtil();
        this.economyManager = plugin.getEconomyManager();
        this.homeManager = plugin.getHomeManager();
        this.awaitingHomeName = new ConcurrentHashMap<>();
    }

    // 添加公共方法供其他类调用
    public boolean isAwaitingHomeName(UUID playerUUID) {
        return awaitingHomeName.containsKey(playerUUID);
    }

    public void processHomeName(Player player, String homeName) {
        awaitingHomeName.remove(player.getUniqueId());

        // 检查家园名称是否合法
        if (!isValidHomeName(homeName)) {
            messageUtil.sendMessage(player, "tpasethome.invalidName");
            return;
        }

        // 检查家园数量限制
        int currentHomes = homeManager.getHomeCount(player);
        int maxHomes = homeManager.getMaxHomes(player);

        if (currentHomes >= maxHomes) {
            messageUtil.sendMessage(player, "tpasethome.maxHomes", String.valueOf(maxHomes));
            return;
        }

        // 检查经济
        double cost = homeManager.getCreateCost(player);
        String currencyType = homeManager.getCreateCurrencyType(player);
        
        if (cost > 0 && !currencyType.equals("free") && !economyManager.hasEnough(player, cost, currencyType)) {
            messageUtil.sendMessage(player, "economy.insufficientFunds", economyManager.format(cost, currencyType));
            return;
        }

        // 扣除费用
        if (cost > 0 && !currencyType.equals("free")) {
            if (!economyManager.withdraw(player, cost, currencyType)) {
                messageUtil.sendMessage(player, "economy.transactionFailed");
                return;
            }
            messageUtil.sendMessage(player, "economy.paid", economyManager.format(cost, currencyType));
        }

        // 创建家园
        if (homeManager.createHome(player, homeName, player.getLocation())) {
            messageUtil.sendMessage(player, "tpasethome.created", homeName);
            // 重新打开家园GUI显示新创建的家园
            Bukkit.getScheduler().runTaskLater(plugin, () -> guiManager.openHomeGUI(player), 1L);
        } else {
            messageUtil.sendMessage(player, "tpasethome.failed", homeName);
        }
    }

    public void cancelHomeNameInput(UUID playerUUID) {
        awaitingHomeName.remove(playerUUID);
    }

    // 其他方法保持不变...
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedInventory == null || clickedItem == null) return;

        // 检查是否是黑色玻璃板边框
        if (isBorderItem(clickedItem)) {
            event.setCancelled(true);
            return;
        }

        // 检查是否是插件的GUI
        Inventory backGUI = guiManager.getBackGUI(player.getUniqueId());
        Inventory homeGUI = guiManager.getHomeGUI(player.getUniqueId());
        Inventory controlPanel = guiManager.getControlPanel(player.getUniqueId());
        Inventory homePermissionGUI = guiManager.getHomePermissionGUI(player.getUniqueId());
        Inventory homeMailGUI = guiManager.getHomeMailGUI(player.getUniqueId());
        Inventory tpaGUI = guiManager.getTpaGUI(player.getUniqueId());

        if (clickedInventory.equals(backGUI)) {
            event.setCancelled(true);
            handleBackGUIClick(player, event.getSlot(), clickedItem, event.getClick());
        } else if (clickedInventory.equals(homeGUI)) {
            event.setCancelled(true);
            handleHomeGUIClick(player, event.getSlot(), clickedItem, event.getClick());
        } else if (clickedInventory.equals(controlPanel)) {
            event.setCancelled(true);
            handleControlPanelClick(player, event.getSlot(), clickedItem);
        } else if (clickedInventory.equals(homePermissionGUI)) {
            event.setCancelled(true);
            handleHomePermissionGUIClick(player, event.getSlot(), clickedItem);
        } else if (clickedInventory.equals(homeMailGUI)) {
            event.setCancelled(true);
            handleHomeMailGUIClick(player, event.getSlot(), clickedItem);
        } else if (clickedInventory.equals(tpaGUI)) {
            event.setCancelled(true);
            handleTpaGUIClick(player, event.getSlot(), clickedItem, event.getClick());
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        guiManager.removeGUI(player.getUniqueId());
    }

    private boolean isValidHomeName(String name) {
        return name.matches("[a-zA-Z0-9_\\-]{1,16}");
    }

    private boolean isBorderItem(ItemStack item) {
        if (item == null) return false;

        Material type = item.getType();
        String typeName = type.name();

        // 检查是否是染色玻璃板（新版本和旧版本）
        return (typeName.contains("STAINED_GLASS_PANE") || typeName.equals("STAINED_GLASS_PANE")) &&
                item.getItemMeta() != null &&
                item.getItemMeta().getDisplayName().equals(" ");
    }

    private boolean isSkeletonSkull(ItemStack item) {
        if (item == null) return false;

        Material type = item.getType();
        String typeName = type.name();

        // 检查是否是骷髅头颅（新版本和旧版本）
        if (typeName.equals("SKELETON_SKULL")) {
            return true;
        }

        // 旧版本检查
        if (typeName.equals("SKULL_ITEM")) {
            return item.getDurability() == 0; // 骷髅头颅的耐久值为0
        }

        return false;
    }

    private boolean isCompass(ItemStack item) {
        if (item == null) return false;

        Material type = item.getType();
        return type.name().equals("COMPASS");
    }

    private boolean isAnvil(ItemStack item) {
        if (item == null) return false;

        Material type = item.getType();
        return type.name().equals("ANVIL");
    }

    private boolean isBarrier(ItemStack item) {
        if (item == null) return false;

        Material type = item.getType();
        return type.name().equals("BARRIER");
    }

    private boolean isNetherStar(ItemStack item) {
        if (item == null) return false;

        Material type = item.getType();
        return type.name().equals("NETHER_STAR");
    }

    private boolean isEndCrystal(ItemStack item) {
        if (item == null) return false;

        Material type = item.getType();
        String typeName = type.name();
        return typeName.equals("END_CRYSTAL") || typeName.equals("ENDER_CRYSTAL");
    }

    private boolean isPlayerHead(ItemStack item) {
        if (item == null) return false;

        Material type = item.getType();
        String typeName = type.name();
        return typeName.equals("PLAYER_HEAD") || typeName.equals("SKULL_ITEM");
    }

    private void handleBackGUIClick(Player player, int slot, ItemStack item, ClickType clickType) {
        if (isBarrier(item)) {
            player.closeInventory();
            return;
        }

        if (isNetherStar(item)) {
            guiManager.openControlPanel(player);
            return;
        }

        if (isSkeletonSkull(item)) {
            // 处理死亡记录传送和删除
            List<DeathLocation> deathRecords = plugin.getDeathManager().getDeathRecords(player.getUniqueId());
            int row = slot / 9;
            int col = slot % 9;
            if (row < 1 || row > 4 || col < 1 || col > 7) {
                return;
            }
            int recordIndex = (row - 1) * 7 + (col - 1);

            if (recordIndex >= 0 && recordIndex < deathRecords.size()) {
                DeathLocation death = deathRecords.get(recordIndex);

                if (clickType == ClickType.RIGHT) {
                    // 右键删除死亡记录
                    if (plugin.getDeathManager().deleteDeathRecord(player.getUniqueId(), recordIndex)) {
                        messageUtil.sendMessage(player, "back.death-deleted", String.valueOf(recordIndex + 1));
                        // 刷新GUI
                        player.closeInventory();
                        Bukkit.getScheduler().runTaskLater(plugin, () -> guiManager.openBackGUI(player), 1L);
                    } else {
                        messageUtil.sendMessage(player, "back.death-delete-failed");
                    }
                } else {
                    // 左键传送
                    // 获取花费配置
                    double cost = plugin.getGuiManager().getBackGUI().getBackCost(recordIndex);
                    String costType = plugin.getGuiManager().getBackGUI().getBackCostType(recordIndex);
                    boolean usePoints = "points".equals(costType);

                    // 检查经济
                    if (cost > 0) {
                        if (usePoints) {
                            if (!economyManager.hasEnoughPoints(player, (int)cost)) {
                                messageUtil.sendMessage(player, "economy.insufficientPoints", String.valueOf((int)cost));
                                return;
                            }
                        } else {
                            if (!economyManager.hasEnough(player, cost, "money")) {
                                messageUtil.sendMessage(player, "economy.insufficientFunds", economyManager.format(cost, "money"));
                                return;
                            }
                        }
                    }

                    // 扣除费用
                    if (cost > 0) {
                        boolean success;
                        if (usePoints) {
                            success = economyManager.withdrawPoints(player, (int)cost);
                            if (success) {
                                messageUtil.sendMessage(player, "economy.paidPoints", String.valueOf((int)cost));
                            } else {
                                messageUtil.sendMessage(player, "economy.transactionFailed");
                                return;
                            }
                        } else {
                            success = economyManager.withdraw(player, cost, "money");
                            if (success) {
                                messageUtil.sendMessage(player, "economy.paid", economyManager.format(cost, "money"));
                            } else {
                                messageUtil.sendMessage(player, "economy.transactionFailed");
                                return;
                            }
                        }
                    }

                    // 执行传送
                    int castTime = plugin.getConfig().getInt("back.cast-time", 0);
                    int waitTime = plugin.getConfig().getInt("back.wait-time", 0);
                    double maxMoveDistance = plugin.getConfig().getDouble("back.max-move-distance", 0);

                    new TeleportTask(plugin, player, death.toLocation(), castTime, waitTime, maxMoveDistance, "back").start();
                    player.closeInventory();
                }
            }
        }
    }

    private void handleTpaGUIClick(Player player, int slot, ItemStack item, ClickType clickType) {
        if (isBarrier(item)) {
            player.closeInventory();
            return;
        }

        if (item.getType() == Material.ARROW) {
            String name = item.getItemMeta() != null ? item.getItemMeta().getDisplayName() : "";
            int currentPage = plugin.getGuiManager().getTpaPage(player.getUniqueId());
            int targetPage = currentPage;
            if (name.contains("上一页")) {
                targetPage = currentPage - 1;
                if (targetPage < 1) {
                    targetPage = 1;
                }
            } else if (name.contains("下一页")) {
                targetPage = currentPage + 1;
            }
            plugin.getGuiManager().openTpaGUI(player, targetPage);
            return;
        }

        if (!isPlayerHead(item)) {
            return;
        }

        String targetName = item.getItemMeta() != null ? item.getItemMeta().getDisplayName() : null;
        if (targetName == null) {
            return;
        }
        targetName = ChatColor.stripColor(targetName).trim();

        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null || !target.isOnline()) {
            messageUtil.sendMessage(player, "playerOffline", targetName);
            return;
        }

        if (clickType == ClickType.LEFT) {
            player.performCommand("tpa " + target.getName());
        } else if (clickType == ClickType.RIGHT) {
            player.performCommand("tpahere " + target.getName());
        }
    }

    private void handleHomeGUIClick(Player player, int slot, ItemStack item, ClickType clickType) {
        if (isBarrier(item)) {
            player.closeInventory();
            return;
        }

        if (isNetherStar(item)) {
            guiManager.openControlPanel(player);
            return;
        }

        if (isEndCrystal(item)) {
            guiManager.openHomeMailGUI(player);
            return;
        }

        if (isAnvil(item)) {
            // 创建新传送点 - 改为等待玩家输入名称
            player.closeInventory();

            // 标记玩家正在等待输入家园名称
            awaitingHomeName.put(player.getUniqueId(), true);

            // 发送提示消息
            messageUtil.sendMessage(player, "home.enter-name");
            return;
        }

        if (isCompass(item)) {
            // 处理传送点：仅当点击的是内容区域（红框）中的指南针时
            List<HomeLocation> homes = homeManager.getHomes(player);

            int row = slot / 9;
            int col = slot % 9;
            // 内容区域为行1-4，列1-7（排除边框）
            if (row < 1 || row > 4 || col < 1 || col > 7) {
                return;
            }
            // 将行/列转换为索引：每行7列
            int homeIndex = (row - 1) * 7 + (col - 1);

            if (homeIndex >= 0 && homeIndex < homes.size()) {
                HomeLocation home = homes.get(homeIndex);

                if (clickType == ClickType.LEFT) {
                    // 传送到家园
                    double cost = homeManager.getTeleportCost(player);
                    String currencyType = homeManager.getCreateCurrencyType(player); // 使用相同的货币类型逻辑

                    // 检查经济
                    if (cost > 0 && !currencyType.equals("free") && !economyManager.hasEnough(player, cost, currencyType)) {
                        String currencyName = currencyType.equals("points") ? "点券" : "金钱";
                        messageUtil.sendMessage(player, "economy.insufficientFunds", economyManager.format(cost, currencyType) + " " + currencyName);
                        return;
                    }

                    // 扣除费用
                    if (cost > 0 && !currencyType.equals("free")) {
                        if (!economyManager.withdraw(player, cost, currencyType)) {
                            messageUtil.sendMessage(player, "economy.transactionFailed");
                            return;
                        }
                        String currencyName = currencyType.equals("points") ? "点券" : "金钱";
                        messageUtil.sendMessage(player, "economy.paid", economyManager.format(cost, currencyType) + " " + currencyName);
                    }

                    // 执行传送
                    int castTime = plugin.getConfig().getInt("command-settings.tpahome.cast-time", 0);
                    int waitTime = plugin.getConfig().getInt("command-settings.tpahome.wait-time", 3);
                    double maxMoveDistance = plugin.getConfig().getDouble("command-settings.tpahome.max-move-distance", 3.0);

                    new TeleportTask(plugin, player, home.toLocation(), castTime, waitTime, maxMoveDistance, "home").start();
                    player.closeInventory();

                } else if (clickType == ClickType.RIGHT) {
                    // 删除家园
                    if (homeManager.deleteHome(player, home.getHomeName())) {
                        messageUtil.sendMessage(player, "tpadelhome.deleted", home.getHomeName());
                        // 刷新GUI
                        player.closeInventory();
                        Bukkit.getScheduler().runTaskLater(plugin, () -> guiManager.openHomeGUI(player), 1L);
                    } else {
                        messageUtil.sendMessage(player, "tpadelhome.notFound", home.getHomeName());
                    }
                }
            }
        }
    }

    private void handleControlPanelClick(Player player, int slot, ItemStack item) {
        switch (slot) {
            case 10: // 免打扰开关
                boolean currentToggle = plugin.getRequestManager().isToggleEnabled(player.getUniqueId());
                plugin.getRequestManager().setToggleEnabled(player.getUniqueId(), !currentToggle);
                messageUtil.sendMessage(player, !currentToggle ? "toggle.enabled" : "toggle.disabled");
                Bukkit.getScheduler().runTaskLater(plugin, () -> guiManager.openControlPanel(player), 1L);
                break;

            case 12: // 死亡记录GUI
                guiManager.openBackGUI(player);
                break;

            case 14: // 传送点GUI
                guiManager.openHomeGUI(player);
                break;

            case 16: // 请求列表
                player.closeInventory();
                player.performCommand("tpalist");
                break;

            case 22:
                player.closeInventory();
                guiManager.openHomePermissionGUI(player);
                break;

            default:
                break;
        }
    }

    private void handleHomePermissionGUIClick(Player player, int slot, ItemStack item) {
        if (isBarrier(item)) {
            player.closeInventory();
            return;
        }

        org.bukkit.configuration.file.FileConfiguration config = plugin.getConfigUtil().getHomePermissionGUIConfig();
        if (config != null) {
            int emailSlot = config.getInt("gui.items.email.slot", 11);
            if (slot == emailSlot) {
                guiManager.openHomeMailGUI(player);
                return;
            }
        }

        if (isNetherStar(item)) {
            guiManager.openControlPanel(player);
            return;
        }

        if (slot == 22 && isBarrier(item)) {
            player.closeInventory();
        }
    }

    private void handleHomeMailGUIClick(Player player, int slot, ItemStack item) {
        if (isBarrier(item)) {
            player.closeInventory();
            return;
        }

        org.bukkit.configuration.file.FileConfiguration emailConfig = plugin.getConfigUtil().getEmailGUIConfig();
        if (emailConfig != null) {
            int clearSlot = emailConfig.getInt("gui.items.clear.slot", 8);
            if (slot == clearSlot) {
                plugin.getHomeMailManager().clearMails(player.getUniqueId());
                messageUtil.sendMessage(player, "homemail.cleared");
                Bukkit.getScheduler().runTaskLater(plugin, () -> guiManager.openHomeMailGUI(player), 1L);
                return;
            }
        }

        if (isNetherStar(item)) {
            guiManager.openControlPanel(player);
        }
    }
}
