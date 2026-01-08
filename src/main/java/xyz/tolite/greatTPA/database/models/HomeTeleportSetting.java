package xyz.tolite.greatTPA.database.models;

import java.util.UUID;

public class HomeTeleportSetting {
    private final UUID playerUUID;
    private boolean enabled;
    private String costType;
    private double amount;

    public HomeTeleportSetting(UUID playerUUID, boolean enabled, String costType, double amount) {
        this.playerUUID = playerUUID;
        this.enabled = enabled;
        this.costType = costType;
        this.amount = amount;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getCostType() {
        return costType;
    }

    public void setCostType(String costType) {
        this.costType = costType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}

