package xyz.tolite.greatTPA.utils;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class MaterialCompat {

    // 获取玩家头颅材质（完全避免编译时引用）
    public static ItemStack getPlayerHead() {
        try {
            // 使用反射来避免编译时检查
            Material material = getMaterialByReflection("PLAYER_HEAD", "SKULL_ITEM");
            ItemStack item = new ItemStack(material);
            if (material.name().equals("SKULL_ITEM")) {
                item.setDurability((short) 3); // 3代表玩家头颅
            }
            return item;
        } catch (Exception e) {
            return new ItemStack(Material.STONE);
        }
    }

    // 获取骷髅头颅材质
    public static ItemStack getSkeletonSkull() {
        try {
            Material material = getMaterialByReflection("SKELETON_SKULL", "SKULL_ITEM");
            ItemStack item = new ItemStack(material);
            if (material.name().equals("SKULL_ITEM")) {
                item.setDurability((short) 0); // 0代表骷髅头颅
            }
            return item;
        } catch (Exception e) {
            return new ItemStack(Material.STONE);
        }
    }

    // 通用的材质获取方法
    public static Material getMaterial(String modernName, String legacyName) {
        try {
            return getMaterialByReflection(modernName, legacyName);
        } catch (Exception e) {
            return Material.STONE;
        }
    }

    // 使用反射获取材质，避免编译时检查
    private static Material getMaterialByReflection(String modernName, String legacyName) throws Exception {
        try {
            // 首先尝试现代名称
            return Material.valueOf(modernName);
        } catch (IllegalArgumentException e) {
            // 如果现代名称不存在，尝试传统名称
            return Material.valueOf(legacyName);
        }
    }

    // 获取染色玻璃板材质
    public static Material getStainedGlassPane(String color) {
        String modernName = color + "_STAINED_GLASS_PANE";
        String legacyName = "STAINED_GLASS_PANE";

        try {
            return getMaterialByReflection(modernName, legacyName);
        } catch (Exception e) {
            return Material.GLASS_PANE;
        }
    }

    // 检查是否是染色玻璃板
    public static boolean isStainedGlassPane(Material material) {
        String name = material.name();
        return name.contains("STAINED_GLASS_PANE") || name.equals("STAINED_GLASS_PANE");
    }

    // 检查是否是头颅物品
    public static boolean isSkullItem(ItemStack item) {
        if (item == null) return false;
        String name = item.getType().name();
        return name.equals("PLAYER_HEAD") || name.equals("SKELETON_SKULL") || name.equals("SKULL_ITEM");
    }

    // 检查是否是玩家头颅
    public static boolean isPlayerHead(ItemStack item) {
        if (!isSkullItem(item)) return false;

        String name = item.getType().name();
        if (name.equals("PLAYER_HEAD")) return true;
        if (name.equals("SKULL_ITEM")) {
            return item.getDurability() == 3;
        }
        return false;
    }

    // 检查是否是骷髅头颅
    public static boolean isSkeletonSkull(ItemStack item) {
        if (!isSkullItem(item)) return false;

        String name = item.getType().name();
        if (name.equals("SKELETON_SKULL")) return true;
        if (name.equals("SKULL_ITEM")) {
            return item.getDurability() == 0;
        }
        return false;
    }
}