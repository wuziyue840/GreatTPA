package xyz.tolite.greatTPA.tasks;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.utils.MessageUtil;

public class TeleportTask extends BukkitRunnable {

    private final GreatTPA plugin;
    private final Player player;
    private final Location targetLocation;
    private final Location startLocation;
    private final int castTime;
    private final int waitTime;
    private final double maxMoveDistance;
    private final String teleportType;
    private final MessageUtil messageUtil;

    private int currentTime;
    private boolean inCastPhase;
    private boolean particlesActive;

    public TeleportTask(GreatTPA plugin, Player player, Location targetLocation, int castTime, int waitTime, double maxMoveDistance, String teleportType) {
        this.plugin = plugin;
        this.player = player;
        this.targetLocation = targetLocation;
        this.startLocation = player.getLocation().clone();
        this.castTime = castTime;
        this.waitTime = waitTime;
        this.maxMoveDistance = maxMoveDistance;
        this.teleportType = teleportType;
        this.messageUtil = plugin.getMessageUtil();
        this.currentTime = 0;
        this.inCastPhase = castTime > 0;
        this.particlesActive = false;
    }

    public void start() {
        if (castTime <= 0 && waitTime <= 0) {
            // 立即传送
            performTeleport();
        } else {
            // 开始计时任务
            this.runTaskTimer(plugin, 0L, 20L); // 每秒执行一次

            if (inCastPhase) {
                messageUtil.sendMessage(player, "casting-start", String.valueOf(castTime));
                startParticleEffects(true);
            } else {
                messageUtil.sendMessage(player, "teleport-waiting", String.valueOf(waitTime));
                startParticleEffects(false);
            }
        }
    }

    @Override
    public void run() {
        if (!player.isOnline()) {
            cancel();
            return;
        }

        // 检查移动距离
        if (hasMovedTooFar()) {
            messageUtil.sendMessage(player, "casting-cancelled-move");
            cancel();
            return;
        }

        currentTime++;

        if (inCastPhase) {
            // 施法阶段
            int remaining = castTime - currentTime;

            if (remaining > 0) {
                messageUtil.sendMessage(player, "teleport-waiting", String.valueOf(remaining));
            } else {
                // 施法结束，进入等待阶段
                inCastPhase = false;
                currentTime = 0;
                messageUtil.sendMessage(player, "casting-complete");

                if (waitTime > 0) {
                    messageUtil.sendMessage(player, "teleport-waiting", String.valueOf(waitTime));
                    startParticleEffects(false);
                } else {
                    // 没有等待时间，直接传送
                    performTeleport();
                    cancel();
                }
            }
        } else {
            // 等待阶段
            int remaining = waitTime - currentTime;

            if (remaining > 0) {
                if (remaining <= 3) {
                    messageUtil.sendMessage(player, "teleport-waiting", String.valueOf(remaining));
                }
            } else {
                // 等待结束，执行传送
                performTeleport();
                cancel();
            }
        }
    }

    private void performTeleport() {
        if (player.isOnline()) {
            // 停止粒子效果
            stopParticleEffects();

            // 执行传送
            if (plugin.getTeleportUtil().safeTeleport(player, targetLocation)) {
                messageUtil.sendMessage(player, "teleport-success");

                // 记录传送日志
                plugin.getLogger().info(player.getName() + " 使用 " + teleportType + " 传送到 " +
                        targetLocation.getWorld().getName() + " " +
                        targetLocation.getBlockX() + "," + targetLocation.getBlockY() + "," + targetLocation.getBlockZ());
            } else {
                messageUtil.sendMessage(player, "teleport-failed");
            }
        }
    }

    private boolean hasMovedTooFar() {
        if (maxMoveDistance <= 0) return false;
        return startLocation.distance(player.getLocation()) > maxMoveDistance;
    }

    /**
     * 启动粒子效果
     */
    private void startParticleEffects(boolean isCastPhase) {
        boolean showInCast = plugin.getConfig().getBoolean("particle-effects.show-in-cast", true);
        boolean showInWait = plugin.getConfig().getBoolean("particle-effects.show-in-wait", true);

        if ((isCastPhase && !showInCast) || (!isCastPhase && !showInWait)) {
            return;
        }

        String particleType = plugin.getConfig().getString("particle-effects.type", "CIRCLE");
        int duration = isCastPhase ? castTime : waitTime;

        plugin.getParticleEffectManager().startParticleEffect(player, particleType, duration);
        particlesActive = true;
    }

    /**
     * 停止粒子效果
     */
    private void stopParticleEffects() {
        if (particlesActive) {
            plugin.getParticleEffectManager().stopParticleEffect(player);
            particlesActive = false;
        }
    }

    @Override
    public synchronized void cancel() throws IllegalStateException {
        stopParticleEffects();
        super.cancel();
        if (player.isOnline() && (inCastPhase || currentTime < waitTime)) {
            messageUtil.sendMessage(player, "teleport-cancelled");
        }
    }
}