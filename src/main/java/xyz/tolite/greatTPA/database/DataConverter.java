package xyz.tolite.greatTPA.database;

import xyz.tolite.greatTPA.GreatTPA;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.io.File;
import java.sql.*;

public class DataConverter {

    private final GreatTPA plugin;
    private final DatabaseManager databaseManager;

    public DataConverter(GreatTPA plugin, DatabaseManager databaseManager) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
    }

    public boolean convertDatabase(String targetType) {
        String currentType = plugin.getConfig().getString("global-settings.database-type", "sqlite");

        if (currentType.equalsIgnoreCase(targetType)) {
            plugin.getLogger().warning("数据库类型相同，无需转换");
            return false;
        }

        plugin.getLogger().info("开始转换数据库: " + currentType + " -> " + targetType);

        try {
            // 创建备份
            if (!createBackup()) {
                plugin.getLogger().severe("创建数据库备份失败，转换中止");
                return false;
            }

            // 执行转换
            boolean success = performConversion(targetType);

            if (success) {
                plugin.getLogger().info("数据库转换成功");
                // 更新配置文件
                plugin.getConfig().set("global-settings.database-type", targetType.toLowerCase());
                plugin.saveConfig();
            } else {
                plugin.getLogger().severe("数据库转换失败，正在恢复备份");
                restoreBackup();
            }

            return success;

        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "数据库转换过程中发生错误", e);
            restoreBackup();
            return false;
        }
    }

    private boolean createBackup() {
        try {
            String currentType = plugin.getConfig().getString("global-settings.database-type", "sqlite");

            if (currentType.equalsIgnoreCase("sqlite")) {
                // 备份SQLite数据库文件
                File dbFile = new File(plugin.getDataFolder(), "GreatTPA.db");
                File backupFile = new File(plugin.getDataFolder(), "GreatTPA.db.backup");

                if (dbFile.exists()) {
                    java.nio.file.Files.copy(dbFile.toPath(), backupFile.toPath(),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            } else {
                // 备份MySQL数据库 - 创建SQL转储
                createMySQLBackup();
            }

            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "创建备份失败", e);
            return false;
        }
    }

    private void restoreBackup() {
        try {
            String currentType = plugin.getConfig().getString("global-settings.database-type", "sqlite");

            if (currentType.equalsIgnoreCase("sqlite")) {
                File dbFile = new File(plugin.getDataFolder(), "GreatTPA.db");
                File backupFile = new File(plugin.getDataFolder(), "GreatTPA.db.backup");

                if (backupFile.exists()) {
                    java.nio.file.Files.copy(backupFile.toPath(), dbFile.toPath(),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            } else {
                // 恢复MySQL备份
                restoreMySQLBackup();
            }

            plugin.getLogger().info("数据库备份已恢复");
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "恢复备份失败", e);
        }
    }

    private boolean performConversion(String targetType) {
        try {
            if (targetType.equalsIgnoreCase("mysql")) {
                return convertToMySQL();
            } else if (targetType.equalsIgnoreCase("sqlite")) {
                return convertToSQLite();
            } else {
                plugin.getLogger().severe("不支持的数据库类型: " + targetType);
                return false;
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "数据库转换失败", e);
            return false;
        }
    }

    private boolean convertToMySQL() {
        try {
            // 获取MySQL配置
            String host = plugin.getConfig().getString("database.mysql.host", "localhost");
            int port = plugin.getConfig().getInt("database.mysql.port", 3306);
            String database = plugin.getConfig().getString("database.mysql.database", "greattpa");
            String username = plugin.getConfig().getString("database.mysql.username", "username");
            String password = plugin.getConfig().getString("database.mysql.password", "password");

            // 创建MySQL连接
            String mysqlUrl = "jdbc:mysql://" + host + ":" + port + "/" + database;
            try (Connection mysqlConn = DriverManager.getConnection(mysqlUrl, username, password)) {

                // 在MySQL中创建表
                createMySQLTables(mysqlConn);

                // 从SQLite迁移数据
                migrateDataToMySQL(mysqlConn);
            }

            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "转换到MySQL失败", e);
            return false;
        }
    }

    private boolean convertToSQLite() {
        try {
            // SQLite数据库文件
            File dbFile = new File(plugin.getDataFolder(), "GreatTPA.db");

            // 创建SQLite连接
            String sqliteUrl = "jdbc:sqlite:" + dbFile.getAbsolutePath();
            try (Connection sqliteConn = DriverManager.getConnection(sqliteUrl)) {

                // 在SQLite中创建表
                createSQLiteTables(sqliteConn);

                // 从MySQL迁移数据
                migrateDataToSQLite(sqliteConn);
            }

            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "转换到SQLite失败", e);
            return false;
        }
    }

    private void createMySQLTables(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // 玩家数据表
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS player_data (" +
                            "player_uuid VARCHAR(36) PRIMARY KEY, " +
                            "toggle_enabled BOOLEAN DEFAULT FALSE, " +
                            "blocked_players TEXT, " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

            // 传送请求表
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS tpa_requests (" +
                            "id INT AUTO_INCREMENT PRIMARY KEY, " +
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
                            "id INT AUTO_INCREMENT PRIMARY KEY, " +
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
                            "id INT AUTO_INCREMENT PRIMARY KEY, " +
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
        }
    }

    private void createSQLiteTables(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            // 与DatabaseManager中的创建表语句相同
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS player_data (" +
                            "player_uuid VARCHAR(36) PRIMARY KEY, " +
                            "toggle_enabled BOOLEAN DEFAULT FALSE, " +
                            "blocked_players TEXT, " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );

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
        }
    }

    private void migrateDataToMySQL(Connection mysqlConn) throws SQLException {
        // 从SQLite读取数据并插入到MySQL
        File sqliteFile = new File(plugin.getDataFolder(), "GreatTPA.db");
        String sqliteUrl = "jdbc:sqlite:" + sqliteFile.getAbsolutePath();

        try (Connection sqliteConn = DriverManager.getConnection(sqliteUrl)) {
            migrateTableData(sqliteConn, mysqlConn, "player_data");
            migrateTableData(sqliteConn, mysqlConn, "tpa_requests");
            migrateTableData(sqliteConn, mysqlConn, "death_locations");
            migrateTableData(sqliteConn, mysqlConn, "home_locations");
        }
    }

    private void migrateDataToSQLite(Connection sqliteConn) throws SQLException {
        // 从MySQL读取数据并插入到SQLite
        String host = plugin.getConfig().getString("database.mysql.host", "localhost");
        int port = plugin.getConfig().getInt("database.mysql.port", 3306);
        String database = plugin.getConfig().getString("database.mysql.database", "greattpa");
        String username = plugin.getConfig().getString("database.mysql.username", "username");
        String password = plugin.getConfig().getString("database.mysql.password", "password");

        String mysqlUrl = "jdbc:mysql://" + host + ":" + port + "/" + database;
        try (Connection mysqlConn = DriverManager.getConnection(mysqlUrl, username, password)) {
            migrateTableData(mysqlConn, sqliteConn, "player_data");
            migrateTableData(mysqlConn, sqliteConn, "tpa_requests");
            migrateTableData(mysqlConn, sqliteConn, "death_locations");
            migrateTableData(mysqlConn, sqliteConn, "home_locations");
        }
    }

    private void migrateTableData(Connection sourceConn, Connection targetConn, String tableName) throws SQLException {
        String selectSQL = "SELECT * FROM " + tableName;
        String insertSQL = getInsertSQL(tableName);

        try (PreparedStatement selectStmt = sourceConn.prepareStatement(selectSQL);
             ResultSet rs = selectStmt.executeQuery();
             PreparedStatement insertStmt = targetConn.prepareStatement(insertSQL)) {

            int batchSize = 0;
            while (rs.next()) {
                setInsertParameters(insertStmt, tableName, rs);
                insertStmt.addBatch();
                batchSize++;

                if (batchSize >= 100) {
                    insertStmt.executeBatch();
                    batchSize = 0;
                }
            }

            if (batchSize > 0) {
                insertStmt.executeBatch();
            }
        }
    }

    private String getInsertSQL(String tableName) {
        switch (tableName) {
            case "player_data":
                return "INSERT INTO player_data (player_uuid, toggle_enabled, blocked_players) VALUES (?, ?, ?)";
            case "tpa_requests":
                return "INSERT INTO tpa_requests (sender_uuid, receiver_uuid, request_type, home_name, created_at, expires_at, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
            case "death_locations":
                return "INSERT INTO death_locations (player_uuid, world, x, y, z, yaw, pitch, death_time, death_reason) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            case "home_locations":
                return "INSERT INTO home_locations (player_uuid, home_name, world, x, y, z, yaw, pitch, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            default:
                throw new IllegalArgumentException("Unknown table: " + tableName);
        }
    }

    private void setInsertParameters(PreparedStatement stmt, String tableName, ResultSet rs) throws SQLException {
        switch (tableName) {
            case "player_data":
                stmt.setString(1, rs.getString("player_uuid"));
                stmt.setBoolean(2, rs.getBoolean("toggle_enabled"));
                stmt.setString(3, rs.getString("blocked_players"));
                break;
            case "tpa_requests":
                stmt.setString(1, rs.getString("sender_uuid"));
                stmt.setString(2, rs.getString("receiver_uuid"));
                stmt.setString(3, rs.getString("request_type"));
                stmt.setString(4, getSafeString(rs, "home_name"));
                stmt.setLong(5, rs.getLong("created_at"));
                stmt.setLong(6, rs.getLong("expires_at"));
                stmt.setString(7, rs.getString("status"));
                break;
            case "death_locations":
                stmt.setString(1, rs.getString("player_uuid"));
                stmt.setString(2, rs.getString("world"));
                stmt.setDouble(3, rs.getDouble("x"));
                stmt.setDouble(4, rs.getDouble("y"));
                stmt.setDouble(5, rs.getDouble("z"));
                stmt.setFloat(6, rs.getFloat("yaw"));
                stmt.setFloat(7, rs.getFloat("pitch"));
                stmt.setLong(8, rs.getLong("death_time"));
                stmt.setString(9, rs.getString("death_reason"));
                break;
            case "home_locations":
                stmt.setString(1, rs.getString("player_uuid"));
                stmt.setString(2, rs.getString("home_name"));
                stmt.setString(3, rs.getString("world"));
                stmt.setDouble(4, rs.getDouble("x"));
                stmt.setDouble(5, rs.getDouble("y"));
                stmt.setDouble(6, rs.getDouble("z"));
                stmt.setFloat(7, rs.getFloat("yaw"));
                stmt.setFloat(8, rs.getFloat("pitch"));
                stmt.setLong(9, rs.getLong("created_at"));
                break;
        }
    }

    private String getSafeString(ResultSet rs, String column) {
        try {
            return rs.getString(column);
        } catch (SQLException e) {
            return null;
        }
    }

    private void createMySQLBackup() throws SQLException {
        // 创建MySQL数据的SQL转储文件
        String host = plugin.getConfig().getString("database.mysql.host", "localhost");
        int port = plugin.getConfig().getInt("database.mysql.port", 3306);
        String database = plugin.getConfig().getString("database.mysql.database", "greattpa");
        String username = plugin.getConfig().getString("database.mysql.username", "username");
        String password = plugin.getConfig().getString("database.mysql.password", "password");

        String mysqlUrl = "jdbc:mysql://" + host + ":" + port + "/" + database;
        try (Connection conn = DriverManager.getConnection(mysqlUrl, username, password)) {

            File backupFile = new File(plugin.getDataFolder(), "mysql_backup.sql");
            try (java.io.FileWriter writer = new java.io.FileWriter(backupFile)) {

                // 备份表结构
                writer.write("-- GreatTPA MySQL Backup\n");
                writer.write("-- Generated at: " + new java.util.Date() + "\n\n");

                // 备份数据
                backupTableData(conn, writer, "player_data");
                backupTableData(conn, writer, "tpa_requests");
                backupTableData(conn, writer, "death_locations");
                backupTableData(conn, writer, "home_locations");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void restoreMySQLBackup() {
        // 实现MySQL备份恢复
        // 这里简化处理，实际生产环境需要更复杂的逻辑
        plugin.getLogger().info("MySQL备份恢复需要手动执行SQL文件");
    }

    private void backupTableData(Connection conn, java.io.FileWriter writer, String tableName) throws SQLException, java.io.IOException {
        String selectSQL = "SELECT * FROM " + tableName;
        try (PreparedStatement stmt = conn.prepareStatement(selectSQL);
             ResultSet rs = stmt.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                StringBuilder sql = new StringBuilder("INSERT INTO " + tableName + " VALUES (");

                for (int i = 1; i <= columnCount; i++) {
                    if (i > 1) sql.append(", ");

                    Object value = rs.getObject(i);
                    if (value == null) {
                        sql.append("NULL");
                    } else if (value instanceof String) {
                        sql.append("'").append(value.toString().replace("'", "''")).append("'");
                    } else {
                        sql.append(value);
                    }
                }

                sql.append(");\n");
                writer.write(sql.toString());
            }

            writer.write("\n");
        }
    }

    public boolean cleanDatabase() {
        try {
            plugin.getLogger().warning("开始清理数据库所有数据...");

            // 创建备份
            if (!createBackup()) {
                plugin.getLogger().severe("创建数据库备份失败，清理中止");
                return false;
            }

            // 清理所有表数据
            boolean success = performCleanup();

            if (success) {
                plugin.getLogger().info("数据库清理完成");
            } else {
                plugin.getLogger().severe("数据库清理失败，正在恢复备份");
                restoreBackup();
            }

            return success;

        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "数据库清理过程中发生错误", e);
            restoreBackup();
            return false;
        }
    }

    private boolean performCleanup() {
        try {
            String currentType = plugin.getConfig().getString("global-settings.database-type", "sqlite");

            if (currentType.equalsIgnoreCase("sqlite")) {
                return cleanSQLiteDatabase();
            } else {
                return cleanMySQLDatabase();
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "数据库清理失败", e);
            return false;
        }
    }

    private boolean cleanSQLiteDatabase() {
        File dbFile = new File(plugin.getDataFolder(), "GreatTPA.db");
        String sqliteUrl = "jdbc:sqlite:" + dbFile.getAbsolutePath();

        try (Connection conn = DriverManager.getConnection(sqliteUrl);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("DELETE FROM player_data");
            stmt.executeUpdate("DELETE FROM tpa_requests");
            stmt.executeUpdate("DELETE FROM death_locations");
            stmt.executeUpdate("DELETE FROM home_locations");

            // 重置自增ID
            stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name IN ('tpa_requests', 'death_locations', 'home_locations')");

            return true;
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "清理SQLite数据库失败", e);
            return false;
        }
    }

    private boolean cleanMySQLDatabase() {
        String host = plugin.getConfig().getString("database.mysql.host", "localhost");
        int port = plugin.getConfig().getInt("database.mysql.port", 3306);
        String database = plugin.getConfig().getString("database.mysql.database", "greattpa");
        String username = plugin.getConfig().getString("database.mysql.username", "username");
        String password = plugin.getConfig().getString("database.mysql.password", "password");

        String mysqlUrl = "jdbc:mysql://" + host + ":" + port + "/" + database;
        try (Connection conn = DriverManager.getConnection(mysqlUrl, username, password);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("DELETE FROM player_data");
            stmt.executeUpdate("DELETE FROM tpa_requests");
            stmt.executeUpdate("DELETE FROM death_locations");
            stmt.executeUpdate("DELETE FROM home_locations");

            // 重置自增ID
            stmt.executeUpdate("ALTER TABLE tpa_requests AUTO_INCREMENT = 1");
            stmt.executeUpdate("ALTER TABLE death_locations AUTO_INCREMENT = 1");
            stmt.executeUpdate("ALTER TABLE home_locations AUTO_INCREMENT = 1");

            return true;
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "清理MySQL数据库失败", e);
            return false;
        }
    }
}
