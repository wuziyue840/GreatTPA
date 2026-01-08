package xyz.tolite.greatTPA.managers;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.DeathLocation;
import xyz.tolite.greatTPA.database.models.HomeLocation;
import xyz.tolite.greatTPA.gui.BackGUI;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.text.SimpleDateFormat;
import java.util.*;

public class GUIManager {

    private final GreatTPA plugin;
    private final MessageUtil messageUtil;
    private final Map<UUID, Inventory> backGUIs;
    private final Map<UUID, Inventory> homeGUIs;
    private final Map<UUID, Inventory> controlPanels;

    public GUIManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.messageUtil = plugin.getMessageUtil();
        this.backGUIs = new HashMap<>();
        this.homeGUIs = new HashMap<>();
        this.controlPanels = new HashMap<>();
    }

    public void openBackGUI(Player player) {
        List<DeathLocation> deathRecords = plugin.getDeathManager().getDeathRecords(player.getUniqueId());
        Inventory gui = createBackGUI(player, deathRecords);
        player.openInventory(gui);
        backGUIs.put(player.getUniqueId(), gui);
    }

    public void openHomeGUI(Player player) {
        List<HomeLocation> homes = plugin.getHomeManager().getHomes(player);
        Inventory gui = createHomeGUI(player, homes);
        player.openInventory(gui);
        homeGUIs.put(player.getUniqueId(), gui);
    }

    public void openControlPanel(Player player) {
        Inventory gui = createControlPanel(player);
        player.openInventory(gui);
        controlPanels.put(player.getUniqueId(), gui);
    }

    private Inventory createBackGUI(Player player, List<DeathLocation> deathRecords) {
        int rows = plugin.getConfig().getInt("gui.back.rows", 6);
        String title = plugin.getConfig().getString("gui.back.title", "&6死亡记录传送");

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        // 添加死亡记录物品（跳过边框位置）
        int slotIndex = 0;
        for (int i = 0; i < deathRecords.size(); i++) {
            DeathLocation death = deathRecords.get(i);
            ItemStack item = createDeathLocationItem(death, i);
            
            // 跳过边框位置：第一行、最后一行、第一列、最后一列
            while (true) {
                int row = slotIndex / 9;
                int col = slotIndex % 9;
                
                // 检查是否是边框位置
                boolean isBorder = row == 0 || row == rows - 1 || col == 0 || col == 8;
                
                if (!isBorder && slotIndex < gui.getSize()) {
                    break;
                }
                
                slotIndex++;
                
                // 如果超出GUI大小，停止添加
                if (slotIndex >= gui.getSize()) {
                    break;
                }
            }
            
            // 如果超出GUI大小，停止添加
            if (slotIndex >= gui.getSize()) {
                break;
            }
            
            gui.setItem(slotIndex, item);
            slotIndex++;
        }

        // 添加控制按钮
        addControlButtons(gui, player, "back");

        return gui;
    }

    private Inventory createHomeGUI(Player player, List<HomeLocation> homes) {
        int rows = plugin.getConfig().getInt("gui.home.rows", 6);
        String title = plugin.getConfig().getString("gui.home.title", "&6传送点管理");

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        // 添加家园物品
        for (int i = 0; i < homes.size() && i < gui.getSize() - 9; i++) {
            HomeLocation home = homes.get(i);
            ItemStack item = createHomeLocationItem(player, home);
            gui.setItem(i, item);
        }

        // 添加创建新家园按钮
        ItemStack createHomeItem = new ItemStack(Material.ANVIL);
        ItemMeta createMeta = createHomeItem.getItemMeta();
        createMeta.setDisplayName(messageUtil.parseColor("&a创建新传送点"));
        
        // 计算实际创建费用（考虑免费家数量）
        double createCost = plugin.getHomeManager().getCreateCost(player);
        int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
        int currentHomes = plugin.getHomeManager().getHomeCount(player);
        
        String costText;
        if (currentHomes < freeHomes) {
            costText = "&a免费 (&7剩余免费数量: " + (freeHomes - currentHomes) + "&a)";
        } else {
            costText = "&7花费: &6" + plugin.getEconomyManager().format(createCost);
        }
        
        createMeta.setLore(Arrays.asList(
                messageUtil.parseColor("&7点击创建新的传送点"),
                messageUtil.parseColor(costText)
        ));
        createHomeItem.setItemMeta(createMeta);
        gui.setItem(gui.getSize() - 5, createHomeItem);

        addControlButtons(gui, player, "home");

        return gui;
    }

    private Inventory createControlPanel(Player player) {
        int rows = plugin.getConfig().getInt("gui.control-panel.rows", 3);
        String title = plugin.getConfig().getString("gui.control-panel.title", "&6控制面板");

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        // 玩家头颅
        ItemStack playerHead = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) playerHead.getItemMeta();
        skullMeta.setOwningPlayer(player);
        skullMeta.setDisplayName(messageUtil.parseColor("&e" + player.getName()));
        skullMeta.setLore(Arrays.asList(
                messageUtil.parseColor("&7GreatTPA 控制面板"),
                messageUtil.parseColor("&7管理你的传送设置")
        ));
        playerHead.setItemMeta(skullMeta);
        gui.setItem(4, playerHead);

        // 免打扰开关
        boolean toggleEnabled = plugin.getRequestManager().isToggleEnabled(player.getUniqueId());
        ItemStack toggleItem = new ItemStack(toggleEnabled ? Material.REDSTONE_TORCH : Material.LEVER);
        ItemMeta toggleMeta = toggleItem.getItemMeta();
        toggleMeta.setDisplayName(messageUtil.parseColor(toggleEnabled ? "&c免打扰模式 &7(已开启)" : "&a免打扰模式 &7(已关闭)"));
        toggleMeta.setLore(Arrays.asList(
                messageUtil.parseColor("&7开启后自动拒绝所有传送请求"),
                messageUtil.parseColor("&7点击切换状态")
        ));
        toggleItem.setItemMeta(toggleMeta);
        gui.setItem(10, toggleItem);

        // 死亡记录GUI按钮
        ItemStack backItem = new ItemStack(Material.SKELETON_SKULL);
        ItemMeta backMeta = backItem.getItemMeta();
        backMeta.setDisplayName(messageUtil.parseColor("&6死亡记录传送"));
        backMeta.setLore(Arrays.asList(
                messageUtil.parseColor("&7查看和传送至死亡地点"),
                messageUtil.parseColor("&7点击打开")
        ));
        backItem.setItemMeta(backMeta);
        gui.setItem(12, backItem);

        // 传送点GUI按钮
        ItemStack homeItem = new ItemStack(Material.COMPASS);
        ItemMeta homeMeta = homeItem.getItemMeta();
        homeMeta.setDisplayName(messageUtil.parseColor("&b传送点管理"));
        homeMeta.setLore(Arrays.asList(
                messageUtil.parseColor("&7管理你的个人传送点"),
                messageUtil.parseColor("&7点击打开")
        ));
        homeItem.setItemMeta(homeMeta);
        gui.setItem(14, homeItem);

        // 请求列表按钮
        ItemStack listItem = new ItemStack(Material.BOOK);
        ItemMeta listMeta = listItem.getItemMeta();
        listMeta.setDisplayName(messageUtil.parseColor("&e传送请求列表"));
        listMeta.setLore(Arrays.asList(
                messageUtil.parseColor("&7查看待处理的传送请求"),
                messageUtil.parseColor("&7点击打开")
        ));
        listItem.setItemMeta(listMeta);
        gui.setItem(16, listItem);

        return gui;
    }

    private ItemStack createDeathLocationItem(DeathLocation death, int index) {
        ItemStack item = new ItemStack(Material.SKELETON_SKULL);
        ItemMeta meta = item.getItemMeta();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = sdf.format(new Date(death.getDeathTime()));

        // 从配置文件获取花费信息
        FileConfiguration backConfig = plugin.getConfigUtil().getBackGUIConfig();
        List<?> costs = backConfig.getList("costs");
        double cost = 0;
        String costText = null;
        boolean usePoints = false;

        if (costs != null && index < costs.size()) {
            Object costObj = costs.get(index);
            if (costObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> costMap = (Map<String, Object>) costObj;
                
                // 检查是使用金钱还是点券
                if (costMap.containsKey("point")) {
                    cost = ((Number) costMap.getOrDefault("point", 0)).doubleValue();
                    usePoints = true;
                    costText = cost > 0 ? "&c花费: &6" + cost + " 点券" : "&a免费";
                } else {
                    cost = ((Number) costMap.getOrDefault("price", 0)).doubleValue();
                    usePoints = false;
                    costText = cost > 0 ? "&c花费: &6" + plugin.getEconomyManager().format(cost) : "&a免费";
                }
            }
        }
        
        // 如果没有配置花费，默认为免费
        if (costText == null) {
            costText = "&a免费";
        }

        meta.setDisplayName(messageUtil.parseColor("&6死亡记录 #" + (index + 1)));
        meta.setLore(Arrays.asList(
                messageUtil.parseColor("&7时间: &f" + time),
                messageUtil.parseColor("&7世界: &f" + death.getWorld()),
                messageUtil.parseColor("&7坐标: &f" + String.format("%.1f, %.1f, %.1f", death.getX(), death.getY(), death.getZ())),
                messageUtil.parseColor("&7原因: &f" + (death.getDeathReason() != null ? death.getDeathReason() : "未知")),
                messageUtil.parseColor(costText),
                messageUtil.parseColor("&a左键点击传送至此位置"),
                messageUtil.parseColor("&c右键点击删除此记录")
        ));

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createHomeLocationItem(Player player, HomeLocation home) {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = sdf.format(new Date(home.getCreatedAt()));

        // 计算实际传送费用（考虑免费家数量）
        int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
        int currentHomes = plugin.getHomeManager().getHomeCount(player);
        double cost = plugin.getHomeManager().getTeleportCost(player);
        
        String costText;
        if (currentHomes < freeHomes) {
            costText = "&a免费传送 (&7剩余免费数量: " + (freeHomes - currentHomes) + "&a)";
        } else {
            costText = "&c传送花费: &6" + plugin.getEconomyManager().format(cost);
        }

        meta.setDisplayName(messageUtil.parseColor("&b" + home.getHomeName()));
        meta.setLore(Arrays.asList(
                messageUtil.parseColor("&7世界: &f" + home.getWorld()),
                messageUtil.parseColor("&7坐标: &f" + String.format("%.1f, %.1f, %.1f", home.getX(), home.getY(), home.getZ())),
                messageUtil.parseColor("&7创建时间: &f" + time),
                messageUtil.parseColor(costText),
                messageUtil.parseColor("&a左键点击传送"),
                messageUtil.parseColor("&c右键点击删除")
        ));

        item.setItemMeta(meta);
        return item;
    }

    private void addControlButtons(Inventory gui, Player player, String type) {
        // 添加统一的控制按钮
        ItemStack closeItem = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = closeItem.getItemMeta();
        closeMeta.setDisplayName(messageUtil.parseColor("&c关闭"));
        closeItem.setItemMeta(closeMeta);
        gui.setItem(gui.getSize() - 1, closeItem);

        ItemStack panelItem = new ItemStack(Material.NETHER_STAR);
        ItemMeta panelMeta = panelItem.getItemMeta();
        panelMeta.setDisplayName(messageUtil.parseColor("&6控制面板"));
        panelMeta.setLore(Arrays.asList(messageUtil.parseColor("&7返回控制面板")));
        panelItem.setItemMeta(panelMeta);
        gui.setItem(gui.getSize() - 9, panelItem);
    }

    public Inventory getBackGUI(UUID playerUUID) {
        return backGUIs.get(playerUUID);
    }

    public Inventory getHomeGUI(UUID playerUUID) {
        return homeGUIs.get(playerUUID);
    }

    public Inventory getControlPanel(UUID playerUUID) {
        return controlPanels.get(playerUUID);
    }

    public void removeGUI(UUID playerUUID) {
        backGUIs.remove(playerUUID);
        homeGUIs.remove(playerUUID);
        controlPanels.remove(playerUUID);
    }
    
    public BackGUI getBackGUI() {
        return new BackGUI(plugin);
    }
}