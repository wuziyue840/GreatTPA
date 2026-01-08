package xyz.tolite.greatTPA.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.DeathLocation;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.text.SimpleDateFormat;
import java.util.*;

public class BackGUI {

    private final GreatTPA plugin;
    private final MessageUtil messageUtil;

    public BackGUI(GreatTPA plugin) {
        this.plugin = plugin;
        this.messageUtil = plugin.getMessageUtil();
    }

    public Inventory createBackGUI(Player player) {
        List<DeathLocation> deathRecords = plugin.getDeathManager().getDeathRecords(player.getUniqueId());
        return createBackGUI(player, deathRecords);
    }

    public Inventory createBackGUI(Player player, List<DeathLocation> deathRecords) {
        FileConfiguration config = plugin.getConfigUtil().getBackGUIConfig();
        int rows = config.getInt("gui.rows", 6);
        String title = config.getString("gui.title", "&6死亡记录传送");

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        // 添加黑色玻璃板边框
        addBorder(gui, config);

        // 添加死亡记录物品 (只在内容区域内放置)
        List<Integer> contentSlots = new ArrayList<>();
        // 内容区域：行1-4，列1-7（排除边框位置）
        for (int row = 1; row < 5; row++) {
            for (int col = 1; col < 8; col++) {
                contentSlots.add(row * 9 + col);
            }
        }
        
        for (int i = 0; i < deathRecords.size() && i < contentSlots.size(); i++) {
            DeathLocation death = deathRecords.get(i);
            ItemStack item = createDeathLocationItem(death, i);
            gui.setItem(contentSlots.get(i), item);
        }

        // 添加控制按钮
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

    private ItemStack createDeathLocationItem(DeathLocation death, int index) {
        ItemStack item = new ItemStack(Material.SKELETON_SKULL);
        ItemMeta meta = item.getItemMeta();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = sdf.format(new Date(death.getDeathTime()));

        FileConfiguration backConfig = plugin.getConfigUtil().getBackGUIConfig();
        List<?> costs = backConfig.getList("costs");
        double cost = 0;

        String costText = null;
        if (costs != null && index < costs.size()) {
            Object costObj = costs.get(index);
            if (costObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> costMap = (Map<String, Object>) costObj;
                
                // 检查是使用金钱还是点券
                if (costMap.containsKey("point")) {
                    cost = ((Number) costMap.getOrDefault("point", 0)).doubleValue();
                    costText = cost > 0 ? "&c花费: &6" + cost + " 点券" : "&a免费";
                } else {
                    cost = ((Number) costMap.getOrDefault("price", 0)).doubleValue();
                    costText = cost > 0 ? "&c花费: &6" + plugin.getEconomyManager().format(cost, "money") : "&a免费";
                }
            }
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

    public double getBackCost(int index) {
        FileConfiguration backConfig = plugin.getConfigUtil().getBackGUIConfig();
        List<?> costs = backConfig.getList("costs");

        if (costs != null && index < costs.size()) {
            Object costObj = costs.get(index);
            if (costObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> costMap = (Map<String, Object>) costObj;
                if (costMap.containsKey("point")) {
                    return ((Number) costMap.getOrDefault("point", 0)).doubleValue();
                }
                return ((Number) costMap.getOrDefault("price", 0)).doubleValue();
            }
        }

        return 0;
    }
    
    public String getBackCostType(int index) {
        FileConfiguration backConfig = plugin.getConfigUtil().getBackGUIConfig();
        List<?> costs = backConfig.getList("costs");
        if (costs != null && index < costs.size()) {
            Object costObj = costs.get(index);
            if (costObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> costMap = (Map<String, Object>) costObj;
                if (((Number) costMap.getOrDefault("point", 0)).doubleValue() > 0) {
                    return "points";
                }
                if (((Number) costMap.getOrDefault("price", 0)).doubleValue() > 0) {
                    return "money";
                }
            }
        }
        return "free";
    }
}
