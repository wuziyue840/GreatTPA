package xyz.tolite.greatTPA.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import xyz.tolite.greatTPA.GreatTPA;
import xyz.tolite.greatTPA.database.models.PlayerData;
import xyz.tolite.greatTPA.database.models.TPARequest;
import xyz.tolite.greatTPA.database.models.DeathLocation;
import xyz.tolite.greatTPA.database.models.HomeLocation;
import xyz.tolite.greatTPA.database.models.HomeTeleportSetting;
import xyz.tolite.greatTPA.database.models.HomeWhitelistEntry;
import xyz.tolite.greatTPA.database.models.HomeAdmin;

import java.sql.*;
import java.util.*;
import java.util.logging.Level;

public class DatabaseManager {

    private final GreatTPA plugin;
    private HikariDataSource dataSource;
    private final String databaseType;

    public DatabaseManager(GreatTPA plugin) {
        this.plugin = plugin;
        this.databaseType = plugin.getConfig().getString("global-settings.database-type", "sqlite");
    }

    public void initialize() {
        try {
            HikariConfig config = new HikariConfig();

            if (databaseType.equalsIgnoreCase("mysql")) {
                setupMySQL(config);
            } else {
                setupSQLite(config);
            }

            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            
            // 减少HikariCP日志输出
            config.setMetricRegistry(null);
            
            dataSource = new HikariDataSource(config);
            createTables();

            plugin.getLogger().info("数据库连接已建立: " + databaseType);
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "数据库初始化失败", e);
        }
    }

    private void setupMySQL(HikariConfig config) {
        String host = plugin.getConfig().getString("database.mysql.host", "localhost");
        int port = plugin.getConfig().getInt("database.mysql.port", 3306);
        String database = plugin.getConfig().getString("database.mysql.database", "greattpa");
        String username = plugin.getConfig().getString("database.mysql.username", "username");
        String password = plugin.getConfig().getString("database.mysql.password", "password");
        boolean useSSL = plugin.getConfig().getBoolean("database.mysql.use-ssl", false);
        String params = "?useSSL=" + useSSL + "&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=utf8";
        config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database + params);
        config.setUsername(username);
        config.setPassword(password);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
    }

    private void setupSQLite(HikariConfig config) {
        String fileName = plugin.getConfig().getString("database.sqlite.file-name", "GreatTPA.db");
        config.setJdbcUrl("jdbc:sqlite:" + plugin.getDataFolder().getAbsolutePath() + "/" + fileName);
        config.setDriverClassName("org.sqlite.JDBC");
    }

    private void createTables() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS player_data (" +
                            "player_uuid VARCHAR(36) PRIMARY KEY, " +
                            "toggle_enabled BOOLEAN DEFAULT FALSE, " +
                            "auto_accept_tpa BOOLEAN DEFAULT FALSE, " +
                            "blocked_players TEXT, " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            try {
                stmt.executeUpdate("ALTER TABLE player_data ADD COLUMN auto_accept_tpa BOOLEAN DEFAULT FALSE");
            } catch (SQLException ignored) {
            }

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS tpa_requests (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "sender_uuid VARCHAR(36), " +
                            "receiver_uuid VARCHAR(36), " +
                            "request_type VARCHAR(20), " +
                            "home_name VARCHAR(255), " +
                            "created_at BIGINT, " +
                            "expires_at BIGINT, " +
                            "status VARCHAR(20) DEFAULT 'PENDING')"
            );

            // 死亡位置表
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS death_locations (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "player_uuid VARCHAR(36), " +
                            "world VARCHAR(255), " +
                            "x DOUBLE, " +
                            "y DOUBLE, " +
                            "z DOUBLE, " +
                            "yaw FLOAT, " +
                            "pitch FLOAT, " +
                            "death_time BIGINT, " +
                            "death_reason VARCHAR(255))"
            );

            // 传送点表
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS home_locations (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "player_uuid VARCHAR(36), " +
                            "home_name VARCHAR(255), " +
                            "world VARCHAR(255), " +
                            "x DOUBLE, " +
                            "y DOUBLE, " +
                            "z DOUBLE, " +
                            "yaw FLOAT, " +
                            "pitch FLOAT, " +
                            "created_at BIGINT)"
            );

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS home_player_settings (" +
                            "player_uuid VARCHAR(36) PRIMARY KEY, " +
                            "language VARCHAR(16), " +
                            "created_at BIGINT, " +
                            "updated_at BIGINT)"
            );

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS home_teleport_settings (" +
                            "player_uuid VARCHAR(36) PRIMARY KEY, " +
                            "enabled BOOLEAN DEFAULT FALSE, " +
                            "cost_type VARCHAR(16) DEFAULT 'money', " +
                            "amount DOUBLE DEFAULT 0)"
            );

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS home_whitelist (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "owner_uuid VARCHAR(36), " +
                            "target_uuid VARCHAR(36), " +
                            "home_name VARCHAR(255), " +
                            "created_at BIGINT)"
            );

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS home_admins (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "owner_uuid VARCHAR(36), " +
                            "admin_uuid VARCHAR(36), " +
                            "created_at BIGINT)"
            );

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS home_mails (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "player_uuid VARCHAR(36), " +
                            "title VARCHAR(255), " +
                            "content TEXT, " +
                            "created_at BIGINT)"
            );

            stmt.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_home_whitelist_owner_home " +
                            "ON home_whitelist(owner_uuid, home_name)"
            );
            stmt.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_home_whitelist_target " +
                            "ON home_whitelist(target_uuid)"
            );
            stmt.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_home_admins_owner " +
                            "ON home_admins(owner_uuid)"
            );
            stmt.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_home_admins_admin " +
                            "ON home_admins(admin_uuid)"
            );

            plugin.getLogger().info("数据库表创建完成");
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "创建数据库表失败", e);
        }
    }

    // 玩家数据操作方法
    public PlayerData getPlayerData(UUID playerUUID) {
        String sql = "SELECT * FROM player_data WHERE player_uuid = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerUUID.toString());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                boolean autoAccept;
                try {
                    autoAccept = rs.getBoolean("auto_accept_tpa");
                } catch (SQLException e) {
                    autoAccept = false;
                }
                return new PlayerData(
                        UUID.fromString(rs.getString("player_uuid")),
                        rs.getBoolean("toggle_enabled"),
                        autoAccept,
                        rs.getString("blocked_players")
                );
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "获取玩家数据失败: " + playerUUID, e);
        }
        return null;
    }

    public void savePlayerData(PlayerData playerData) {
        String sql = "INSERT OR REPLACE INTO player_data (player_uuid, toggle_enabled, auto_accept_tpa, blocked_players, updated_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerData.getPlayerUUID().toString());
            stmt.setBoolean(2, playerData.isToggleEnabled());
            stmt.setBoolean(3, playerData.isAutoAcceptTpa());
            stmt.setString(4, playerData.getBlockedPlayersString());
            stmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));

            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "保存玩家数据失败: " + playerData.getPlayerUUID(), e);
        }
    }

    // 传送请求操作方法
    public void saveTPARequest(TPARequest request) {
        String sql = "INSERT INTO tpa_requests (sender_uuid, receiver_uuid, request_type, home_name, created_at, expires_at, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, request.getSenderUUID().toString());
            stmt.setString(2, request.getReceiverUUID().toString());
            stmt.setString(3, request.getRequestType().name());
            stmt.setString(4, request.getHomeName());
            stmt.setLong(5, request.getCreatedAt());
            stmt.setLong(6, request.getExpiresAt());
            stmt.setString(7, request.getStatus().name());

            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "保存传送请求失败", e);
        }
    }

    // 死亡位置操作方法
    public void saveDeathLocation(DeathLocation deathLocation) {
        String sql = "INSERT INTO death_locations (player_uuid, world, x, y, z, yaw, pitch, death_time, death_reason) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, deathLocation.getPlayerUUID().toString());
            stmt.setString(2, deathLocation.getWorld());
            stmt.setDouble(3, deathLocation.getX());
            stmt.setDouble(4, deathLocation.getY());
            stmt.setDouble(5, deathLocation.getZ());
            stmt.setFloat(6, deathLocation.getYaw());
            stmt.setFloat(7, deathLocation.getPitch());
            stmt.setLong(8, deathLocation.getDeathTime());
            stmt.setString(9, deathLocation.getDeathReason());

            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "保存死亡位置失败", e);
        }
    }

    public List<DeathLocation> getDeathLocations(UUID playerUUID) {
        List<DeathLocation> locations = new ArrayList<>();
        String sql = "SELECT * FROM death_locations WHERE player_uuid = ? ORDER BY death_time DESC LIMIT ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerUUID.toString());
            stmt.setInt(2, plugin.getConfig().getInt("back.max-records", 10));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                DeathLocation location = new DeathLocation(
                        UUID.fromString(rs.getString("player_uuid")),
                        rs.getString("world"),
                        rs.getDouble("x"),
                        rs.getDouble("y"),
                        rs.getDouble("z"),
                        rs.getFloat("yaw"),
                        rs.getFloat("pitch"),
                        rs.getLong("death_time"),
                        rs.getString("death_reason")
                );
                locations.add(location);
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "获取死亡位置失败: " + playerUUID, e);
        }
        return locations;
    }

    public boolean deleteDeathLocation(UUID playerUUID, long deathTime) {
        String sql = "DELETE FROM death_locations WHERE player_uuid = ? AND death_time = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerUUID.toString());
            stmt.setLong(2, deathTime);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "删除死亡记录失败: " + playerUUID, e);
            return false;
        }
    }

    public void cleanupOldDeathRecords(UUID playerUUID, int keepCount) {
        String sql = "DELETE FROM death_locations WHERE player_uuid = ? AND id NOT IN (" +
                "SELECT id FROM death_locations WHERE player_uuid = ? ORDER BY death_time DESC LIMIT ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerUUID.toString());
            stmt.setString(2, playerUUID.toString());
            stmt.setInt(3, keepCount);

            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "清理旧死亡记录失败: " + playerUUID, e);
        }
    }

    public void cleanupAllOldDeathRecords(int keepCount) {
        String sql = "DELETE FROM death_locations WHERE id NOT IN (" +
                "SELECT id FROM (" +
                "SELECT id FROM death_locations ORDER BY death_time DESC LIMIT ?" +
                ") AS latest)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, keepCount);
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "清理所有旧死亡记录失败", e);
        }
    }

    public void addHomeMail(UUID playerUUID, String title, String content, long createdAt) {
        String sql = "INSERT INTO home_mails (player_uuid, title, content, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, playerUUID.toString());
            stmt.setString(2, title);
            stmt.setString(3, content);
            stmt.setLong(4, createdAt);
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "保存家园邮件失败: " + playerUUID, e);
        }
    }

    public List<String[]> getHomeMails(UUID playerUUID) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT title, content FROM home_mails WHERE player_uuid = ? ORDER BY created_at DESC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, playerUUID.toString());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String title = rs.getString("title");
                String content = rs.getString("content");
                list.add(new String[]{title, content});
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "获取家园邮件失败: " + playerUUID, e);
        }
        return list;
    }

    public void clearHomeMails(UUID playerUUID) {
        String sql = "DELETE FROM home_mails WHERE player_uuid = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, playerUUID.toString());
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "清空家园邮件失败: " + playerUUID, e);
        }
    }

    public void clearAllHomeMails() {
        String sql = "DELETE FROM home_mails";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "清空所有家园邮件失败", e);
        }
    }

    public HomeTeleportSetting getHomeTeleportSetting(UUID playerUUID) {
        String sql = "SELECT enabled, cost_type, amount FROM home_teleport_settings WHERE player_uuid = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, playerUUID.toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                boolean enabled = rs.getBoolean("enabled");
                String costType = rs.getString("cost_type");
                double amount = rs.getDouble("amount");
                return new HomeTeleportSetting(playerUUID, enabled, costType, amount);
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "获取家园传送费用设置失败: " + playerUUID, e);
        }
        return null;
    }

    public void saveHomeTeleportSetting(HomeTeleportSetting setting) {
        String sql = "INSERT OR REPLACE INTO home_teleport_settings (player_uuid, enabled, cost_type, amount) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, setting.getPlayerUUID().toString());
            stmt.setBoolean(2, setting.isEnabled());
            stmt.setString(3, setting.getCostType());
            stmt.setDouble(4, setting.getAmount());
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "保存家园传送费用设置失败: " + setting.getPlayerUUID(), e);
        }
    }

    public List<HomeWhitelistEntry> getHomeWhitelist(UUID ownerUUID) {
        List<HomeWhitelistEntry> entries = new ArrayList<>();
        String sql = "SELECT id, owner_uuid, target_uuid, home_name, created_at FROM home_whitelist WHERE owner_uuid = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ownerUUID.toString());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                UUID owner = UUID.fromString(rs.getString("owner_uuid"));
                UUID target = UUID.fromString(rs.getString("target_uuid"));
                String homeName = rs.getString("home_name");
                long createdAt = rs.getLong("created_at");
                entries.add(new HomeWhitelistEntry(id, owner, target, homeName, createdAt));
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "获取家园白名单失败: " + ownerUUID, e);
        }
        return entries;
    }

    public void addHomeWhitelist(UUID ownerUUID, UUID targetUUID, String homeName) {
        String sql = "INSERT INTO home_whitelist (owner_uuid, target_uuid, home_name, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ownerUUID.toString());
            stmt.setString(2, targetUUID.toString());
            stmt.setString(3, homeName);
            stmt.setLong(4, System.currentTimeMillis());
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "添加家园白名单失败: " + ownerUUID + " -> " + targetUUID, e);
        }
    }

    public boolean removeHomeWhitelist(UUID ownerUUID, UUID targetUUID, String homeName) {
        String sql = "DELETE FROM home_whitelist WHERE owner_uuid = ? AND target_uuid = ? AND home_name = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ownerUUID.toString());
            stmt.setString(2, targetUUID.toString());
            stmt.setString(3, homeName);
            int affected = stmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "移除家园白名单失败: " + ownerUUID + " -> " + targetUUID, e);
            return false;
        }
    }

    public List<HomeAdmin> getHomeAdmins(UUID ownerUUID) {
        List<HomeAdmin> admins = new ArrayList<>();
        String sql = "SELECT id, owner_uuid, admin_uuid, created_at FROM home_admins WHERE owner_uuid = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ownerUUID.toString());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                UUID owner = UUID.fromString(rs.getString("owner_uuid"));
                UUID admin = UUID.fromString(rs.getString("admin_uuid"));
                long createdAt = rs.getLong("created_at");
                admins.add(new HomeAdmin(id, owner, admin, createdAt));
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "获取家园管理员失败: " + ownerUUID, e);
        }
        return admins;
    }

    public void addHomeAdmin(UUID ownerUUID, UUID adminUUID) {
        String sql = "INSERT INTO home_admins (owner_uuid, admin_uuid, created_at) VALUES (?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ownerUUID.toString());
            stmt.setString(2, adminUUID.toString());
            stmt.setLong(3, System.currentTimeMillis());
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "添加家园管理员失败: " + ownerUUID + " -> " + adminUUID, e);
        }
    }

    public boolean removeHomeAdmin(UUID ownerUUID, UUID adminUUID) {
        String sql = "DELETE FROM home_admins WHERE owner_uuid = ? AND admin_uuid = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ownerUUID.toString());
            stmt.setString(2, adminUUID.toString());
            int affected = stmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "移除家园管理员失败: " + ownerUUID + " -> " + adminUUID, e);
            return false;
        }
    }

    // 传送点操作方法
    public void saveHomeLocation(HomeLocation home) {
        String sql = "INSERT OR REPLACE INTO home_locations (player_uuid, home_name, world, x, y, z, yaw, pitch, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, home.getPlayerUUID().toString());
            stmt.setString(2, home.getHomeName());
            stmt.setString(3, home.getWorld());
            stmt.setDouble(4, home.getX());
            stmt.setDouble(5, home.getY());
            stmt.setDouble(6, home.getZ());
            stmt.setFloat(7, home.getYaw());
            stmt.setFloat(8, home.getPitch());
            stmt.setLong(9, home.getCreatedAt());

            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "保存传送点失败", e);
        }
    }

    public List<HomeLocation> getHomeLocations(UUID playerUUID) {
        List<HomeLocation> homes = new ArrayList<>();
        String sql = "SELECT * FROM home_locations WHERE player_uuid = ? ORDER BY created_at DESC";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerUUID.toString());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                HomeLocation home = new HomeLocation(
                        UUID.fromString(rs.getString("player_uuid")),
                        rs.getString("home_name"),
                        rs.getString("world"),
                        rs.getDouble("x"),
                        rs.getDouble("y"),
                        rs.getDouble("z"),
                        rs.getFloat("yaw"),
                        rs.getFloat("pitch"),
                        rs.getLong("created_at")
                );
                homes.add(home);
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "获取传送点失败: " + playerUUID, e);
        }
        return homes;
    }

    public void deleteHomeLocation(UUID playerUUID, String homeName) {
        String sql = "DELETE FROM home_locations WHERE player_uuid = ? AND home_name = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, playerUUID.toString());
            stmt.setString(2, homeName);

            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "删除传送点失败: " + playerUUID + " - " + homeName, e);
        }
    }

    public List<TPARequest> getPendingRequests(UUID receiverUUID) {
        List<TPARequest> requests = new ArrayList<>();
        String sql = "SELECT id, sender_uuid, receiver_uuid, request_type, home_name, created_at, expires_at, status FROM tpa_requests WHERE receiver_uuid = ? AND status = 'PENDING' AND expires_at > ? ORDER BY created_at DESC";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, receiverUUID.toString());
            stmt.setLong(2, System.currentTimeMillis());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                TPARequest request = new TPARequest(
                        UUID.fromString(rs.getString("sender_uuid")),
                        UUID.fromString(rs.getString("receiver_uuid")),
                        TPARequest.RequestType.valueOf(rs.getString("request_type")),
                        rs.getLong("created_at")
                );
                request.setId(rs.getInt("id"));
                request.setHomeName(rs.getString("home_name"));
                request.setExpiresAt(rs.getLong("expires_at"));
                requests.add(request);
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "获取待处理请求失败: " + receiverUUID, e);
        }
        return requests;
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    public void cleanupExpiredRequests() {
        String sql = "DELETE FROM tpa_requests WHERE expires_at < ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, System.currentTimeMillis());
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "清理过期请求失败", e);
        }
        plugin.getLogger().info("清理过期请求成功");
    }

    public void cleanupExpiredData() {
        String sql = "DELETE FROM tpa_requests WHERE expires_at < ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, System.currentTimeMillis());
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "清理过期数据失败", e);
        }
        plugin.getLogger().info("清理过期数据成功");
    }
}
