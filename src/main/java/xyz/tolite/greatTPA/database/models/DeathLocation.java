package xyz.tolite.greatTPA.database.models;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.UUID;

public class DeathLocation {
    private final UUID playerUUID;
    private final String world;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;
    private final long deathTime;
    private final String deathReason;

    public DeathLocation(UUID playerUUID, String world, double x, double y, double z, float yaw, float pitch, long deathTime, String deathReason) {
        this.playerUUID = playerUUID;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.deathTime = deathTime;
        this.deathReason = deathReason;
    }

    // Getter 方法
    public UUID getPlayerUUID() { return playerUUID; }
    public String getWorld() { return world; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }
    public long getDeathTime() { return deathTime; }
    public String getDeathReason() { return deathReason; }

    public Location toLocation() {
        World bukkitWorld = Bukkit.getWorld(world);
        if (bukkitWorld == null) {
            return null;
        }
        return new Location(bukkitWorld, x, y, z, yaw, pitch);
    }
}