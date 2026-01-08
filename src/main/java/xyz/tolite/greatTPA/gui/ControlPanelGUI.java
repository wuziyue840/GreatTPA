package xyz.tolite.greatTPA.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ControlPanelGUI {

    private final GreatTPA plugin;
    private final MessageUtil messageUtil;

    public ControlPanelGUI(GreatTPA plugin) {
        this.plugin = plugin;
        this.messageUtil = plugin.getMessageUtil();
    }

    public Inventory createControlPanel(Player player) {
        FileConfiguration config = plugin.getConfigUtil().getControlPanelGUIConfig();
        int rows = config.getInt("gui.rows", 3);
        String title = config.getString("gui.title", "&6控制面板");

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        // 添加黑色玻璃板边框
        addBorder(gui, config);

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
        Material toggleMaterial = toggleEnabled ?
                Material.valueOf(config.getString("gui.items.toggle.material_enabled", "REDSTONE_TORCH")) :
                Material.valueOf(config.getString("gui.items.toggle.material_disabled", "LEVER"));

        ItemStack toggleItem = new ItemStack(toggleMaterial);
        ItemMeta toggleMeta = toggleItem.getItemMeta();
        String toggleName = toggleEnabled ?
                config.getString("gui.items.toggle.name_enabled", "&c免打扰模式 &7(已开启)") :
                config.getString("gui.items.toggle.name_disabled", "&a免打扰模式 &7(已关闭)");

        toggleMeta.setDisplayName(messageUtil.parseColor(toggleName));
        List<String> toggleLore = config.getStringList("gui.items.toggle.lore");
        List<String> parsedLore = new ArrayList<>();
        for (String line : toggleLore) {
            parsedLore.add(messageUtil.parseColor(line));
        }
        toggleMeta.setLore(parsedLore);
        toggleItem.setItemMeta(toggleMeta);
        gui.setItem(10, toggleItem);

        // 死亡记录GUI按钮
        ItemStack backItem = new ItemStack(Material.valueOf(config.getString("gui.items.back.material", "SKELETON_SKULL")));
        ItemMeta backMeta = backItem.getItemMeta();
        backMeta.setDisplayName(messageUtil.parseColor(config.getString("gui.items.back.name", "&6死亡记录传送")));
        List<String> backLore = config.getStringList("gui.items.back.lore");
        List<String> parsedBackLore = new ArrayList<>();
        for (String line : backLore) {
            parsedBackLore.add(messageUtil.parseColor(line));
        }
        backMeta.setLore(parsedBackLore);
        backItem.setItemMeta(backMeta);
        gui.setItem(12, backItem);

        // 传送点GUI按钮
        ItemStack homeItem = new ItemStack(Material.valueOf(config.getString("gui.items.home.material", "COMPASS")));
        ItemMeta homeMeta = homeItem.getItemMeta();
        homeMeta.setDisplayName(messageUtil.parseColor(config.getString("gui.items.home.name", "&b传送点管理")));
        List<String> homeLore = config.getStringList("gui.items.home.lore");
        List<String> parsedHomeLore = new ArrayList<>();
        for (String line : homeLore) {
            parsedHomeLore.add(messageUtil.parseColor(line));
        }
        homeMeta.setLore(parsedHomeLore);
        homeItem.setItemMeta(homeMeta);
        gui.setItem(14, homeItem);

        ItemStack listItem = new ItemStack(Material.valueOf(config.getString("gui.items.list.material", "BOOK")));
        ItemMeta listMeta = listItem.getItemMeta();
        listMeta.setDisplayName(messageUtil.parseColor(config.getString("gui.items.list.name", "&e传送请求列表")));
        List<String> listLore = config.getStringList("gui.items.list.lore");
        List<String> parsedListLore = new ArrayList<>();
        for (String line : listLore) {
            parsedListLore.add(messageUtil.parseColor(line));
        }
        listMeta.setLore(parsedListLore);
        listItem.setItemMeta(listMeta);
        gui.setItem(16, listItem);

        ItemStack homePermissionItem = new ItemStack(Material.valueOf(config.getString("gui.items.home-permission.material", "EMERALD")));
        ItemMeta homePermissionMeta = homePermissionItem.getItemMeta();
        homePermissionMeta.setDisplayName(messageUtil.parseColor(config.getString("gui.items.home-permission.name", "&b家园传送管理")));
        List<String> homePermissionLore = config.getStringList("gui.items.home-permission.lore");
        List<String> parsedHomePermissionLore = new ArrayList<>();
        for (String line : homePermissionLore) {
            parsedHomePermissionLore.add(messageUtil.parseColor(line));
        }
        homePermissionMeta.setLore(parsedHomePermissionLore);
        homePermissionItem.setItemMeta(homePermissionMeta);
        gui.setItem(22, homePermissionItem);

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
}
