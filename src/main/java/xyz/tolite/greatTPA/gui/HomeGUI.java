package xyz.tolite.greatTPA.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.HomeLocation;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.text.SimpleDateFormat;
import java.util.*;

public class HomeGUI {

    private final GreatTPA plugin;
    private final MessageUtil messageUtil;

    public HomeGUI(GreatTPA plugin) {
        this.plugin = plugin;
        this.messageUtil = plugin.getMessageUtil();
    }

    public Inventory createHomeGUI(Player player) {
        List<HomeLocation> homes = plugin.getHomeManager().getHomes(player);
        return createHomeGUI(player, homes);
    }

    public Inventory createHomeGUI(Player player, List<HomeLocation> homes) {
        FileConfiguration config = plugin.getConfigUtil().getHomeGUIConfig();
        int rows = config.getInt("gui.rows", 6);
        String title = config.getString("gui.title", "&6传送点管理");

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        // 添加黑色玻璃板边框
        addBorder(gui, config);

        // 添加家园物品 (位置10-43)
        for (int i = 0; i < homes.size() && i < 34; i++) {
            HomeLocation home = homes.get(i);
            ItemStack item = createHomeLocationItem(player, home);
            gui.setItem(10 + i, item); // 从第10格开始
        }

        // 添加创建新家园按钮
        ItemStack createHomeItem = new ItemStack(Material.ANVIL);
        ItemMeta createMeta = createHomeItem.getItemMeta();
        createMeta.setDisplayName(messageUtil.parseColor("&a创建新传送点"));

        // 计算实际创建费用（考虑免费家数量和货币类型）
        double createCost = plugin.getHomeManager().getCreateCost(player);
        String currencyType = plugin.getHomeManager().getCreateCurrencyType(player);
        int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
        int currentHomes = plugin.getHomeManager().getHomeCount(player);
        
        String costText;
        if (currencyType.equals("free")) {
            costText = "&a免费 (&7剩余免费数量: " + (freeHomes - currentHomes) + "&a)";
        } else {
            String currencyName = currencyType.equals("money") ? "金币" : "点券";
            costText = "&7花费: &6" + plugin.getEconomyManager().format(createCost, currencyType) + " &7(" + currencyName + ")";
        }

        createMeta.setLore(Arrays.asList(
                messageUtil.parseColor("&7点击创建新的传送点"),
                messageUtil.parseColor(costText)
        ));
        createHomeItem.setItemMeta(createMeta);
        gui.setItem(49, createHomeItem);

        addControlButtons(gui, player, config);

        return gui;
    }

    private void addBorder(Inventory gui, FileConfiguration config) {
        if (!config.getBoolean("gui.border.enabled", true)) {
            return;
        }

        Material borderMaterial = Material.valueOf(config.getString("gui.border.material", "BLACK_STAINED_GLASS_PANE"));
        String borderName = config.getString("gui.border.name", " ");

        List<Integer> borderSlots = new ArrayList<>();
        List<String> slotStrings = config.getStringList("gui.border.slots");

        for (String slotString : slotStrings) {
            String[] ranges = slotString.split(",");
            for (String range : ranges) {
                if (range.contains("-")) {
                    // 处理范围
                    String[] rangeParts = range.split("-");
                    int start = Integer.parseInt(rangeParts[0].trim());
                    int end = Integer.parseInt(rangeParts[1].trim());
                    for (int i = start; i <= end; i++) {
                        borderSlots.add(i);
                    }
                } else {
                    // 处理单个槽位
                    borderSlots.add(Integer.parseInt(range.trim()));
                }
            }
        }

        ItemStack borderItem = new ItemStack(borderMaterial);
        ItemMeta borderMeta = borderItem.getItemMeta();
        borderMeta.setDisplayName(messageUtil.parseColor(borderName));
        borderItem.setItemMeta(borderMeta);

        for (int slot : borderSlots) {
            if (slot >= 0 && slot < gui.getSize()) {
                gui.setItem(slot, borderItem);
            }
        }
    }

    private ItemStack createHomeLocationItem(Player player, HomeLocation home) {
        ItemStack item = new ItemStack(Material.COMPASS);
        ItemMeta meta = item.getItemMeta();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = sdf.format(new Date(home.getCreatedAt()));

        // 计算实际传送费用（考虑免费家数量和货币类型）
        int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
        int currentHomes = plugin.getHomeManager().getHomeCount(player);
        double teleportCost = plugin.getHomeManager().getTeleportCost(player);
        String currencyType = plugin.getHomeManager().getCreateCurrencyType(player); // 使用相同的货币类型逻辑
        
        String costText;
        if (currentHomes < freeHomes) {
            costText = "&a免费传送 (&7剩余免费数量: " + (freeHomes - currentHomes) + "&a)";
        } else {
            String currencyName = currencyType.equals("money") ? "金币" : "点券";
            costText = "&c传送花费: &6" + plugin.getEconomyManager().format(teleportCost, currencyType) + " &7(" + currencyName + ")";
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

    private void addControlButtons(Inventory gui, Player player, FileConfiguration config) {
        // 添加关闭按钮
        ItemStack closeItem = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = closeItem.getItemMeta();
        closeMeta.setDisplayName(messageUtil.parseColor("&c关闭"));
        closeItem.setItemMeta(closeMeta);
        gui.setItem(53, closeItem);

        // 添加控制面板按钮
        ItemStack panelItem = new ItemStack(Material.NETHER_STAR);
        ItemMeta panelMeta = panelItem.getItemMeta();
        panelMeta.setDisplayName(messageUtil.parseColor("&6控制面板"));
        panelMeta.setLore(Arrays.asList(messageUtil.parseColor("&7返回控制面板")));
        panelItem.setItemMeta(panelMeta);
        gui.setItem(45, panelItem);
    }

    public double getCreateCost(Player player) {
        return plugin.getHomeManager().getCreateCost(player);
    }

    public double getTeleportCost(Player player) {
        return plugin.getHomeManager().getTeleportCost(player);
    }
}