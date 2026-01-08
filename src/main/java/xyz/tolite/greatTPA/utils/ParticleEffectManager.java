package xyz.tolite.greatTPA.utils;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.tolite.greatTPA.GreatTPA;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class ParticleEffectManager {

    private final GreatTPA plugin;
    private final Random random;
    private final Map<UUID, BukkitRunnable> activeEffects;

    public ParticleEffectManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.random = new Random();
        this.activeEffects = new HashMap<>();
    }

    /**
     * 开始粒子效果
     */
    public void startParticleEffect(Player player, String effectType, int duration) {
        stopParticleEffect(player);

        if (!plugin.getConfig().getBoolean("particle-effects.enabled", true)) {
            return;
        }

        String configuredType = plugin.getConfig().getString("particle-effects.type", "CIRCLE");
        if (!effectType.equalsIgnoreCase(configuredType)) {
            return;
        }

        BukkitRunnable effectTask = createEffectTask(player, effectType, duration);
        if (effectTask != null) {
            effectTask.runTaskTimer(plugin, 0L,
                    plugin.getConfig().getLong("particle-effects.frequency", 2L));
            activeEffects.put(player.getUniqueId(), effectTask);
        }
    }

    /**
     * 停止粒子效果
     */
    public void stopParticleEffect(Player player) {
        BukkitRunnable existingTask = activeEffects.remove(player.getUniqueId());
        if (existingTask != null) {
            existingTask.cancel();
        }
    }

    /**
     * 停止所有粒子效果
     */
    public void stopAllEffects() {
        for (BukkitRunnable task : activeEffects.values()) {
            task.cancel();
        }
        activeEffects.clear();
    }

    private BukkitRunnable createEffectTask(Player player, String effectType, int duration) {
        switch (effectType.toUpperCase()) {
            case "CIRCLE":
                return createCircleEffect(player, duration);
            case "FALLING":
                return createFallingEffect(player, duration);
            case "HALO":
                return createHaloEffect(player, duration);
            default:
                return null;
        }
    }

    /**
     * 类型1: 两个点前后围绕玩家转圈
     */
    private BukkitRunnable createCircleEffect(Player player, int duration) {
        return new BukkitRunnable() {
            double angle = 0;
            final double radius = 5.0;
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || ticks >= duration * 20) {
                    cancel();
                    activeEffects.remove(player.getUniqueId());
                    return;
                }

                Location center = player.getLocation();
                Particle particle = getParticleForVersion("FLAME");

                // 第一个点
                double x1 = center.getX() + radius * Math.cos(angle);
                double z1 = center.getZ() + radius * Math.sin(angle);
                Location loc1 = new Location(center.getWorld(), x1, center.getY() + 0.5, z1);
                spawnParticle(player, particle, loc1);

                // 第二个点 (相反位置)
                double x2 = center.getX() + radius * Math.cos(angle + Math.PI);
                double z2 = center.getZ() + radius * Math.sin(angle + Math.PI);
                Location loc2 = new Location(center.getWorld(), x2, center.getY() + 0.5, z2);
                spawnParticle(player, particle, loc2);

                angle += Math.PI / 16; // 控制旋转速度
                if (angle >= 2 * Math.PI) {
                    angle = 0;
                }

                ticks++;
            }
        };
    }

    /**
     * 类型2: 随机位置从上往下慢慢降落
     */
    private BukkitRunnable createFallingEffect(Player player, int duration) {
        return new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || ticks >= duration * 20) {
                    cancel();
                    activeEffects.remove(player.getUniqueId());
                    return;
                }

                Location center = player.getLocation();
                Particle particle = getParticleForVersion("WATER_DROP");

                // 生成随机位置
                double radius = 4 + random.nextDouble() * 3; // 4-7范围
                double angle = random.nextDouble() * 2 * Math.PI;

                double x = center.getX() + radius * Math.cos(angle);
                double z = center.getZ() + radius * Math.sin(angle);
                double startY = center.getY() + 2.5; // 从头顶开始

                // 创建降落轨迹
                for (int i = 0; i < 3; i++) {
                    double fallY = startY - (i * 0.3);
                    Location particleLoc = new Location(center.getWorld(), x, fallY, z);
                    spawnParticle(player, particle, particleLoc);
                }

                ticks++;
            }
        };
    }

    /**
     * 类型3: 魂环效果，半径随时间增加
     */
    private BukkitRunnable createHaloEffect(Player player, int duration) {
        return new BukkitRunnable() {
            double radius = 5.0;
            int ticks = 0;
            int seconds = 0;

            @Override
            public void run() {
                if (!player.isOnline() || ticks >= duration * 20) {
                    cancel();
                    activeEffects.remove(player.getUniqueId());
                    return;
                }

                Location center = player.getLocation();
                Particle particle = getParticleForVersion("SPELL_WITCH");

                // 绘制圆环
                for (double angle = 0; angle < 2 * Math.PI; angle += Math.PI / 12) {
                    double x = center.getX() + radius * Math.cos(angle);
                    double z = center.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(center.getWorld(), x, center.getY(), z);
                    spawnParticle(player, particle, particleLoc);
                }

                // 每秒增加半径
                if (ticks % 20 == 0) {
                    seconds++;
                    radius = 5.0 + (seconds * 10);
                    // 限制最大半径
                    if (radius > 50) {
                        radius = 50;
                    }
                }

                ticks++;
            }
        };
    }

    /**
     * 版本兼容的粒子获取
     */
    private Particle getParticleForVersion(String modernParticle) {
        try {
            String version = plugin.getServer().getVersion();

            // 1.8-1.12 兼容处理
            if (version.contains("1.8") || version.contains("1.9") ||
                    version.contains("1.10") || version.contains("1.11") ||
                    version.contains("1.12")) {

                switch (modernParticle) {
                    case "FLAME":
                        return Particle.valueOf("FLAME");
                    case "WATER_DROP":
                        return Particle.valueOf("WATER_DROP");
                    case "SPELL_WITCH":
                        return Particle.valueOf("SPELL_WITCH");
                    default:
                        return Particle.valueOf("VILLAGER_HAPPY");
                }
            } else {
                // 1.13+ 版本
                return Particle.valueOf(modernParticle);
            }
        } catch (IllegalArgumentException e) {
            // 如果粒子不存在，使用默认粒子
            try {
                return Particle.valueOf("VILLAGER_HAPPY");
            } catch (IllegalArgumentException ex) {
                return Particle.FLAME;
            }
        }
    }

    /**
     * 版本兼容的粒子生成
     */
    private void spawnParticle(Player player, Particle particle, Location location) {
        try {
            // 1.8-1.12 使用旧API
            String version = plugin.getServer().getVersion();
            if (version.contains("1.8") || version.contains("1.9") ||
                    version.contains("1.10") || version.contains("1.11") ||
                    version.contains("1.12")) {

                player.getWorld().spawnParticle(particle, location, 1, 0, 0, 0, 0);
            } else {
                // 1.13+ 使用新API
                player.spawnParticle(particle, location, 1, 0, 0, 0, 0);
            }
        } catch (Exception e) {
            // 忽略粒子生成错误
        }
    }

    /**
     * 检查玩家是否有活跃的粒子效果
     */
    public boolean hasActiveEffect(Player player) {
        return activeEffects.containsKey(player.getUniqueId());
    }
}