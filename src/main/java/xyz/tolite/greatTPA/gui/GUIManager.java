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
import xyz.tolite.greatTPA.database.models.DeathLocation;
import xyz.tolite.greatTPA.database.models.HomeLocation;
import xyz.tolite.greatTPA.managers.HomeMailManager;
import xyz.tolite.greatTPA.utils.MaterialCompat;
import xyz.tolite.greatTPA.utils.MessageUtil;

import java.text.SimpleDateFormat;
import java.util.*;

public class GUIManager {

    private final GreatTPA plugin;
    private final MessageUtil messageUtil;
    private final Map<UUID, Inventory> backGUIs;
    private final Map<UUID, Inventory> homeGUIs;
    private final Map<UUID, Inventory> controlPanels;
    private final Map<UUID, Inventory> homePermissionGUIs;
    private final Map<UUID, Inventory> homeMailGUIs;
    private final Map<UUID, Inventory> tpaGUIs;
    private final Map<UUID, Integer> tpaPages;

    public GUIManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.messageUtil = plugin.getMessageUtil();
        this.backGUIs = new HashMap<>();
        this.homeGUIs = new HashMap<>();
        this.controlPanels = new HashMap<>();
        this.homePermissionGUIs = new HashMap<>();
        this.homeMailGUIs = new HashMap<>();
        this.tpaGUIs = new HashMap<>();
        this.tpaPages = new HashMap<>();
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

    public void openHomePermissionGUI(Player player) {
        Inventory gui = createHomePermissionGUI(player);
        player.openInventory(gui);
        homePermissionGUIs.put(player.getUniqueId(), gui);
    }

    public void openHomeMailGUI(Player player) {
        Inventory gui = createHomeMailGUI(player);
        player.openInventory(gui);
        homeMailGUIs.put(player.getUniqueId(), gui);
    }

    public void openTpaGUI(Player player, int page) {
        Inventory gui = createTpaGUI(player, page);
        player.openInventory(gui);
        tpaGUIs.put(player.getUniqueId(), gui);
    }

    public Inventory getTpaGUI(UUID uuid) {
        return tpaGUIs.get(uuid);
    }

    public int getTpaPage(UUID uuid) {
        return tpaPages.getOrDefault(uuid, 1);
    }

    private Inventory createTpaGUI(Player player, int page) {
        FileConfiguration config = plugin.getConfigUtil().getTpaGUIConfig();
        int rows = config.getInt("gui.rows", 6);
        String title = config.getString("gui.title", "&6TPA 传送面板");

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        addBorder(gui, config);

        List<Integer> contentSlots = new ArrayList<>();
        for (int row = 0; row < rows - 1; row++) {
            for (int col = 0; col < 9; col++) {
                int index = row * 9 + col;
                if (index >= gui.getSize()) {
                    continue;
                }
                ItemStack existing = gui.getItem(index);
                if (existing != null && existing.getType() != Material.AIR) {
                    continue;
                }
                contentSlots.add(index);
            }
        }

        List<Player> onlinePlayers = new ArrayList<>(Bukkit.getOnlinePlayers());
        onlinePlayers.remove(player);
        onlinePlayers.sort(Comparator.comparing(p -> p.getName().toLowerCase()));
        int pageSize = contentSlots.size();
        int maxPage = pageSize > 0 ? (int) Math.ceil((double) onlinePlayers.size() / pageSize) : 1;
        if (maxPage < 1) {
            maxPage = 1;
        }
        if (page < 1) {
            page = 1;
        }
        if (page > maxPage) {
            page = maxPage;
        }

        tpaPages.put(player.getUniqueId(), page);

        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, onlinePlayers.size());

        for (int i = startIndex; i < endIndex && i - startIndex < contentSlots.size(); i++) {
            Player target = onlinePlayers.get(i);
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(target);
            meta.setDisplayName(messageUtil.parseColor("&e" + target.getName()));
            List<String> lore = new ArrayList<>();
            lore.add(messageUtil.parseColor("&7左键: 发送 /tpa 请求"));
            lore.add(messageUtil.parseColor("&7右键: 发送 /tpahere 请求"));
            meta.setLore(lore);
            head.setItemMeta(meta);
            gui.setItem(contentSlots.get(i - startIndex), head);
        }

        if (config.isConfigurationSection("gui.items")) {
            org.bukkit.configuration.ConfigurationSection itemsSection = config.getConfigurationSection("gui.items");
            for (String key : itemsSection.getKeys(false)) {
                org.bukkit.configuration.ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
                if (itemSection == null) {
                    continue;
                }
                int slot = itemSection.getInt("slot", -1);
                if (slot < 0 || slot >= gui.getSize()) {
                    continue;
                }
                String materialName = itemSection.getString("material", "PAPER");
                String name = itemSection.getString("name", "&f");
                List<String> loreLines = itemSection.getStringList("lore");

                Material material;
                try {
                    material = Material.valueOf(materialName);
                } catch (IllegalArgumentException e) {
                    material = Material.PAPER;
                }

                ItemStack item = new ItemStack(material);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(messageUtil.parseColor(name.replace("{page}", String.valueOf(page)).replace("{maxPage}", String.valueOf(maxPage))));
                List<String> parsedLore = new ArrayList<>();
                for (String line : loreLines) {
                    parsedLore.add(messageUtil.parseColor(line.replace("{page}", String.valueOf(page)).replace("{maxPage}", String.valueOf(maxPage))));
                }
                meta.setLore(parsedLore);
                item.setItemMeta(meta);
                gui.setItem(slot, item);
            }
        }

        return gui;
    }



    private Inventory createBackGUI(Player player, List<DeathLocation> deathRecords) {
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
        addControlButtons(gui, player, "back", config);

        return gui;
    }

    private Inventory createHomeGUI(Player player, List<HomeLocation> homes) {
        FileConfiguration config = plugin.getConfigUtil().getHomeGUIConfig();
        int rows = config.getInt("gui.rows", 6);
        String title = config.getString("gui.title", "&6传送点管理");

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        // 添加黑色玻璃板边框
        // 添加黑色玻璃板边框
        // 添加黑色玻璃板边框
        // 添加黑色玻璃板边框
        addBorder(gui, config);

        // 添加家园物品：只放在内容区域（红框）内
        List<Integer> contentSlots = new ArrayList<>();
        for (int row = 1; row < 5; row++) {
            for (int col = 1; col < 8; col++) {
                contentSlots.add(row * 9 + col);
            }
        }

        int maxHomeSlots = contentSlots.size() - 1;
        for (int i = 0; i < homes.size() && i < maxHomeSlots; i++) {
            HomeLocation home = homes.get(i);
            ItemStack item = createHomeLocationItem(player, home);
            gui.setItem(contentSlots.get(i), item);
        }

        if (!contentSlots.isEmpty()) {
            int crystalSlot = contentSlots.get(contentSlots.size() - 1);
            ItemStack mailItem = new ItemStack(MaterialCompat.getMaterial("END_CRYSTAL", "ENDER_CRYSTAL"));
            ItemMeta mailMeta = mailItem.getItemMeta();
            mailMeta.setDisplayName(messageUtil.parseColor("&d家园传送消息"));
            mailMeta.setLore(Arrays.asList(
                    messageUtil.parseColor("&7查看通过邮件收到的家园传送消息"),
                    messageUtil.parseColor("&7只显示 GreatTPA 家园相关邮件")
            ));
            mailItem.setItemMeta(mailMeta);
            gui.setItem(crystalSlot, mailItem);
        }

        ItemStack createHomeItem = new ItemStack(MaterialCompat.getMaterial("ANVIL", "ANVIL"));
        ItemMeta createMeta = createHomeItem.getItemMeta();
        createMeta.setDisplayName(messageUtil.parseColor("&a创建新传送点"));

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

        addControlButtons(gui, player, "home", config);

        return gui;
    }

    private Inventory createHomeMailGUI(Player player) {
        FileConfiguration config = plugin.getConfigUtil().getEmailGUIConfig();
        int rows = config != null ? config.getInt("gui.rows", 6) : 6;
        String title = config != null ? config.getString("gui.title", "&6家园传送消息") : "&6家园传送消息";

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        if (config != null) {
            addBorder(gui, config);

            if (config.isConfigurationSection("gui.background")) {
                String materialName = config.getString("gui.background.material", "NETHER_STAR");
                String name = config.getString("gui.background.name", " ");
                org.bukkit.Material backgroundMaterial;
                try {
                    backgroundMaterial = org.bukkit.Material.valueOf(materialName);
                } catch (IllegalArgumentException e) {
                    backgroundMaterial = org.bukkit.Material.PAPER;
                }
                ItemStack backgroundItem = new ItemStack(backgroundMaterial);
                ItemMeta backgroundMeta = backgroundItem.getItemMeta();
                backgroundMeta.setDisplayName(messageUtil.parseColor(name));
                backgroundItem.setItemMeta(backgroundMeta);

                for (int i = 0; i < gui.getSize(); i++) {
                    if (gui.getItem(i) == null) {
                        gui.setItem(i, backgroundItem);
                    }
                }
            }

            if (config.isConfigurationSection("gui.items")) {
                org.bukkit.configuration.ConfigurationSection itemsSection = config.getConfigurationSection("gui.items");
                for (String key : itemsSection.getKeys(false)) {
                    org.bukkit.configuration.ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
                    if (itemSection == null) {
                        continue;
                    }
                    int slot = itemSection.getInt("slot", -1);
                    if (slot < 0 || slot >= gui.getSize()) {
                        continue;
                    }
                    String materialName = itemSection.getString("material", "PAPER");
                    String name = itemSection.getString("name", "&f");
                    List<String> loreLines = itemSection.getStringList("lore");

                    org.bukkit.Material material;
                    try {
                        material = org.bukkit.Material.valueOf(materialName);
                    } catch (IllegalArgumentException e) {
                        material = org.bukkit.Material.PAPER;
                    }

                    ItemStack item = new ItemStack(material);
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName(messageUtil.parseColor(name));
                    List<String> parsedLore = new ArrayList<>();
                    for (String line : loreLines) {
                        parsedLore.add(messageUtil.parseColor(line));
                    }
                    meta.setLore(parsedLore);
                    item.setItemMeta(meta);
                    gui.setItem(slot, item);
                }
            }
        }

        List<Integer> contentSlots = new ArrayList<>();
        org.bukkit.Material borderMaterial = MaterialCompat.getStainedGlassPane("BLACK");
        for (int row = 1; row < 5; row++) {
            for (int col = 2; col < 8; col++) {
                int index = row * 9 + col;
                if (index >= gui.getSize()) {
                    continue;
                }
                ItemStack existing = gui.getItem(index);
                if (existing != null && existing.getType() == borderMaterial) {
                    continue;
                }
                contentSlots.add(index);
            }
        }

        List<HomeMailManager.HomeMail> mails = plugin.getHomeMailManager().getMails(player.getUniqueId());
        for (int i = 0; i < mails.size() && i < contentSlots.size(); i++) {
            HomeMailManager.HomeMail mail = mails.get(i);
            ItemStack item = createHomeMailItem(mail);
            gui.setItem(contentSlots.get(i), item);
        }

        return gui;
    }

    private Inventory createControlPanel(Player player) {
        FileConfiguration config = plugin.getConfigUtil().getControlPanelGUIConfig();
        int rows = config.getInt("gui.rows", 3);
        String title = config.getString("gui.title", "&6控制面板");

        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        // 添加黑色玻璃板边框
        addBorder(gui, config);

        // 玩家头颅 - 使用兼容方法
        ItemStack playerHead = MaterialCompat.getPlayerHead();
        if (playerHead.getItemMeta() instanceof SkullMeta) {
            SkullMeta skullMeta = (SkullMeta) playerHead.getItemMeta();
            try {
                // 尝试设置玩家头颅所有者
                skullMeta.setOwningPlayer(player);
            } catch (Exception e) {
                // 如果失败，使用旧方法
                try {
                    skullMeta.setOwner(player.getName());
                } catch (Exception e2) {
                    // 如果还是失败，使用默认显示名
                }
            }
            skullMeta.setDisplayName(messageUtil.parseColor("&e" + player.getName()));
            skullMeta.setLore(Arrays.asList(
                    messageUtil.parseColor("&7GreatTPA 控制面板"),
                    messageUtil.parseColor("&7管理你的传送设置")
            ));
            playerHead.setItemMeta(skullMeta);
        }
        gui.setItem(4, playerHead);

        // 免打扰开关
        boolean toggleEnabled = plugin.getRequestManager().isToggleEnabled(player.getUniqueId());
        Material toggleMaterial = toggleEnabled ?
                MaterialCompat.getMaterial(config.getString("gui.items.toggle.material_enabled", "REDSTONE_TORCH"), "REDSTONE_TORCH") :
                MaterialCompat.getMaterial(config.getString("gui.items.toggle.material_disabled", "LEVER"), "LEVER");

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

        // 死亡记录GUI按钮 - 使用兼容的骷髅头颅
        ItemStack backItem = MaterialCompat.getSkeletonSkull();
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
        ItemStack homeItem = new ItemStack(MaterialCompat.getMaterial(config.getString("gui.items.home.material", "COMPASS"), "COMPASS"));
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

        // 请求列表按钮
        ItemStack listItem = new ItemStack(MaterialCompat.getMaterial(config.getString("gui.items.list.material", "BOOK"), "BOOK"));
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

        ItemStack homePermissionItem = new ItemStack(MaterialCompat.getMaterial(config.getString("gui.items.home-permission.material", "EMERALD"), "EMERALD"));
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

        Material borderMaterial = MaterialCompat.getStainedGlassPane("BLACK");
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

    private Inventory createHomePermissionGUI(Player player) {
        FileConfiguration config = plugin.getConfigUtil().getHomePermissionGUIConfig();
        int rows = config != null ? config.getInt("gui.rows", 3) : 3;
        String title = config != null ? config.getString("gui.title", "&6家园传送管理") : "&6家园传送管理";
        Inventory gui = Bukkit.createInventory(null, rows * 9, messageUtil.parseColor(title));

        if (config != null) {
            addBorder(gui, config);
        }

        FileConfiguration usedConfig = config != null ? config : plugin.getConfigUtil().getControlPanelGUIConfig();

        int costSlot = usedConfig != null ? usedConfig.getInt("gui.items.cost.slot", 10) : 10;
        String costMaterial = usedConfig != null ? usedConfig.getString("gui.items.cost.material", "GOLD_INGOT") : "GOLD_INGOT";
        String costName = usedConfig != null ? usedConfig.getString("gui.items.cost.name", "&e传送费用设置") : "&e传送费用设置";

        ItemStack costItem = new ItemStack(MaterialCompat.getMaterial(costMaterial, "GOLD_INGOT"));
        ItemMeta costMeta = costItem.getItemMeta();
        costMeta.setDisplayName(messageUtil.parseColor(costName));
        List<String> costLore = new ArrayList<>();
        double amount = plugin.getHomePermissionManager().getTeleportCost(player.getUniqueId());
        String type = plugin.getHomePermissionManager().getTeleportCurrencyType(player.getUniqueId());
        boolean enabled = plugin.getHomePermissionManager().isTeleportCostEnabled(player.getUniqueId());
        String currencyName = type.equals("points") ? "点券" : "金币";
        costLore.add(messageUtil.parseColor("&7当前状态: " + (enabled ? "&a已开启" : "&c已关闭")));
        costLore.add(messageUtil.parseColor("&7当前费用: &e" + (int) amount + " " + currencyName));
        costLore.add(messageUtil.parseColor("&7使用命令 /tpahomeset cost 进行修改"));
        costMeta.setLore(costLore);
        costItem.setItemMeta(costMeta);
        gui.setItem(costSlot, costItem);

        int emailSlot = usedConfig != null ? usedConfig.getInt("gui.items.email.slot", 11) : 11;
        String emailMaterial = usedConfig != null ? usedConfig.getString("gui.items.email.material", "NETHER_STAR") : "NETHER_STAR";
        String emailName = usedConfig != null ? usedConfig.getString("gui.items.email.name", "&d家园邮件") : "&d家园邮件";
        List<String> emailLoreConfig = usedConfig != null ? usedConfig.getStringList("gui.items.email.lore") : new ArrayList<>();

        org.bukkit.Material emailMat;
        try {
            emailMat = org.bukkit.Material.valueOf(emailMaterial);
        } catch (IllegalArgumentException e) {
            emailMat = org.bukkit.Material.NETHER_STAR;
        }

        ItemStack emailItem = new ItemStack(emailMat);
        ItemMeta emailMeta = emailItem.getItemMeta();
        emailMeta.setDisplayName(messageUtil.parseColor(emailName));
        List<String> emailLore = new ArrayList<>();
        for (String line : emailLoreConfig) {
            emailLore.add(messageUtil.parseColor(line));
        }
        emailMeta.setLore(emailLore);
        emailItem.setItemMeta(emailMeta);
        gui.setItem(emailSlot, emailItem);

        int whitelistSlot = usedConfig != null ? usedConfig.getInt("gui.items.whitelist.slot", 13) : 13;
        String whitelistMaterial = usedConfig != null ? usedConfig.getString("gui.items.whitelist.material", "PAPER") : "PAPER";
        String whitelistName = usedConfig != null ? usedConfig.getString("gui.items.whitelist.name", "&b白名单管理") : "&b白名单管理";
        List<String> whitelistLoreConfig = usedConfig != null ? usedConfig.getStringList("gui.items.whitelist.lore") : new ArrayList<>();

        ItemStack whitelistItem = new ItemStack(MaterialCompat.getMaterial(whitelistMaterial, "PAPER"));
        ItemMeta whitelistMeta = whitelistItem.getItemMeta();
        whitelistMeta.setDisplayName(messageUtil.parseColor(whitelistName));
        List<String> whitelistLore = new ArrayList<>();
        if (whitelistLoreConfig.isEmpty()) {
            whitelistLore.add(messageUtil.parseColor("&7使用命令 /tpahomeset permission"));
        } else {
            for (String line : whitelistLoreConfig) {
                whitelistLore.add(messageUtil.parseColor(line));
            }
        }
        whitelistMeta.setLore(whitelistLore);
        whitelistItem.setItemMeta(whitelistMeta);
        gui.setItem(whitelistSlot, whitelistItem);

        int adminSlot = usedConfig != null ? usedConfig.getInt("gui.items.admin.slot", 16) : 16;
        String adminMaterial = usedConfig != null ? usedConfig.getString("gui.items.admin.material", "PLAYER_HEAD") : "PLAYER_HEAD";
        String adminName = usedConfig != null ? usedConfig.getString("gui.items.admin.name", "&d领地管理员管理") : "&d领地管理员管理";
        List<String> adminLoreConfig = usedConfig != null ? usedConfig.getStringList("gui.items.admin.lore") : new ArrayList<>();

        ItemStack adminItem = new ItemStack(MaterialCompat.getMaterial(adminMaterial, "SKULL_ITEM"));
        ItemMeta adminMeta = adminItem.getItemMeta();
        adminMeta.setDisplayName(messageUtil.parseColor(adminName));
        List<String> adminLore = new ArrayList<>();
        if (adminLoreConfig.isEmpty()) {
            adminLore.add(messageUtil.parseColor("&7使用命令 /tpahomeset admin"));
        } else {
            for (String line : adminLoreConfig) {
                adminLore.add(messageUtil.parseColor(line));
            }
        }
        adminMeta.setLore(adminLore);
        adminItem.setItemMeta(adminMeta);
        gui.setItem(adminSlot, adminItem);

        int closeSlot = usedConfig != null ? usedConfig.getInt("gui.items.close.slot", 22) : 22;
        String closeMaterial = usedConfig != null ? usedConfig.getString("gui.items.close.material", "BARRIER") : "BARRIER";
        String closeName = usedConfig != null ? usedConfig.getString("gui.items.close.name", "&c关闭") : "&c关闭";

        ItemStack closeItem = new ItemStack(MaterialCompat.getMaterial(closeMaterial, "BARRIER"));
        ItemMeta closeMeta = closeItem.getItemMeta();
        closeMeta.setDisplayName(messageUtil.parseColor(closeName));
        closeItem.setItemMeta(closeMeta);
        gui.setItem(closeSlot, closeItem);

        return gui;
    }

    private ItemStack createDeathLocationItem(DeathLocation death, int index) {
        ItemStack item = MaterialCompat.getSkeletonSkull();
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
        ItemStack item = new ItemStack(MaterialCompat.getMaterial("COMPASS", "COMPASS"));
        ItemMeta meta = item.getItemMeta();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = sdf.format(new Date(home.getCreatedAt()));

        // 计算实际传送费用（考虑免费家数量和货币类型）
        int freeHomes = plugin.getConfig().getInt("homes.free-homes", 5);
        int currentHomes = plugin.getHomeManager().getHomeCount(player);
        double teleportCost = plugin.getHomeManager().getTeleportCost(player);
        String currencyType = plugin.getHomeManager().getCreateCurrencyType(player);
        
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

    private void addControlButtons(Inventory gui, Player player, String type, FileConfiguration config) {
        // 添加关闭按钮
        ItemStack closeItem = new ItemStack(MaterialCompat.getMaterial("BARRIER", "BARRIER"));
        ItemMeta closeMeta = closeItem.getItemMeta();
        closeMeta.setDisplayName(messageUtil.parseColor("&c关闭"));
        closeItem.setItemMeta(closeMeta);
        gui.setItem(53, closeItem);

        // 添加控制面板按钮
        ItemStack panelItem = new ItemStack(MaterialCompat.getMaterial("NETHER_STAR", "NETHER_STAR"));
        ItemMeta panelMeta = panelItem.getItemMeta();
        panelMeta.setDisplayName(messageUtil.parseColor("&6控制面板"));
        panelMeta.setLore(Arrays.asList(messageUtil.parseColor("&7返回控制面板")));
        panelItem.setItemMeta(panelMeta);
        gui.setItem(45, panelItem);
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

    public Inventory getHomePermissionGUI(UUID playerUUID) {
        return homePermissionGUIs.get(playerUUID);
    }

    public Inventory getHomeMailGUI(UUID playerUUID) {
        return homeMailGUIs.get(playerUUID);
    }

    public void removeGUI(UUID playerUUID) {
        backGUIs.remove(playerUUID);
        homeGUIs.remove(playerUUID);
        controlPanels.remove(playerUUID);
        homePermissionGUIs.remove(playerUUID);
        homeMailGUIs.remove(playerUUID);
        tpaGUIs.remove(playerUUID);
        tpaPages.remove(playerUUID);
    }
    
    public BackGUI getBackGUI() {
        return new BackGUI(plugin);
    }

    private ItemStack createHomeMailItem(HomeMailManager.HomeMail mail) {
        ItemStack item = new ItemStack(MaterialCompat.getMaterial("PAPER", "PAPER"));
        ItemMeta meta = item.getItemMeta();
        String title = mail.getTitle() != null && !mail.getTitle().isEmpty() ? mail.getTitle() : "&f家园传送通知";
        meta.setDisplayName(messageUtil.parseColor(title));
        List<String> lore = new ArrayList<>();
        for (String line : mail.getLore()) {
            lore.add(messageUtil.parseColor(line));
            if (lore.size() >= 6) {
                break;
            }
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
}
