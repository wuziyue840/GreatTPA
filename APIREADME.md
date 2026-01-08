# GreatTPA API 使用指南

本文件说明如何在**其他插件**中将 GreatTPA 作为依赖，并通过 `GreatTPAApi` 调用和修改插件的各项功能。

当前 API 入口类：

`xyz.tolite.greatTPA.api.GreatTPAApi`

---

## 1. 作为依赖引入

### 1.1 把 GreatTPA JAR 放进本地 libs 目录

这是在没有公共仓库时最简单稳定的方式。

1. 将已构建好的 `GreatTPA-1.0.8.jar` 复制到你的插件工程目录下的 `libs/` 目录（路径示例：`your-plugin/libs/GreatTPA-1.0.8.jar`）。
2. 在你的插件 `pom.xml` 中添加：

```xml
<dependencies>
    <dependency>
        <groupId>xyz.tolite</groupId>
        <artifactId>GreatTPA</artifactId>
        <version>1.0.8</version>
        <scope>system</scope>
        <systemPath>${project.basedir}/libs/GreatTPA-1.0.8.jar</systemPath>
    </dependency>
</dependencies>
```

如果你使用的是 Gradle，也可以直接把 JAR 加到 `libs` 然后：

```kotlin
dependencies {
    compileOnly(files("libs/GreatTPA-1.0.8.jar"))
}
```

### 1.2 在 plugin.yml 中声明依赖

在你的插件 `plugin.yml` 中，增加 `depend` 或 `softdepend`：

```yaml
name: YourPlugin
main: your.package.YourPlugin
version: 1.0.0
api-version: 1.20

depend:
  - GreatTPA
# 或者
# softdepend:
#   - GreatTPA
```

`depend` 表示你的插件 **必须** 在 GreatTPA 之后加载；  
`softdepend` 表示 GreatTPA 不存在也能加载，你需要在代码里自己判断。

---

## 2. API 入口总览

`GreatTPAApi` 对应到 `GreatTPA` 插件中的各个核心组件：

```java
GreatTPAApi.isAvailable()                 // 插件是否已加载且启用
GreatTPAApi.getPlugin()                   // 原始 GreatTPA 插件实例
GreatTPAApi.getVersion()                  // 插件版本号（plugin.yml 中的 version）

GreatTPAApi.getDatabaseManager()          // DatabaseManager
GreatTPAApi.getRequestManager()           // RequestManager（TPA 请求系统）
GreatTPAApi.getCooldownManager()          // CooldownManager（冷却）
GreatTPAApi.getEconomyManager()           // EconomyManager（金钱 / 点券）
GreatTPAApi.getDeathManager()             // DeathManager（死亡点）
GreatTPAApi.getHomeManager()              // HomeManager（家园 / 传送点）
GreatTPAApi.getHomePermissionManager()    // HomePermissionManager（家园访客费用 / 白名单 / 管理员）
GreatTPAApi.getHomeMailManager()          // HomeMailManager（家园邮件 / 申请记录）
GreatTPAApi.getGuiManager()               // GUIManager（控制面板 / Back / Home / Email / TPA GUI）

GreatTPAApi.getConfigUtil()               // ConfigUtil（配置工具）
GreatTPAApi.getMessageUtil()              // MessageUtil（多语言文本工具）
GreatTPAApi.getParticleEffectManager()    // ParticleEffectManager（粒子效果）
GreatTPAApi.getTeleportUtil()             // TeleportUtil（安全传送工具）
GreatTPAApi.getPlaceholderAPI()           // PlaceholderAPIUtil（PAPI 变量）
GreatTPAApi.getGuiListener()              // GUIListener（GUI 事件监听器）
```

### 2.1 家园邮件系统 HomeMailManager 概览

`HomeMailManager` 用于管理“家园传送请求邮件”，包括：

- 通过 `/tpatphome` 发起的请求，在家园主人与管理员处生成的邮件记录
- 离线期间的请求记录（上线后可在 GUI 中查看）
- 管理员命令清空单个玩家或所有玩家邮件

主要方法（通过 `GreatTPAApi.getHomeMailManager()` 获取）：

```java
List<HomeMailManager.HomeMail> getMails(UUID playerUUID);
void setMails(UUID playerUUID, List<HomeMailManager.HomeMail> mails);
void clearMails(UUID playerUUID);
void clearAllMails();
```

通过这些方法，你可以**读取并修改** GreatTPA 的全部运行时数据（请求、家园、冷却、死亡记录、经济消耗等）。

---

## 3. 基本调用示例

### 3.1 启动时检查 GreatTPA 是否可用

```java
import org.bukkit.plugin.java.JavaPlugin;
import xyz.tolite.greatTPA.api.GreatTPAApi;

public class YourPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        if (!GreatTPAApi.isAvailable()) {
            getLogger().warning("GreatTPA 未加载或未启用，相关功能将被禁用");
            return;
        }

        getLogger().info("已检测到 GreatTPA，开始注册自定义逻辑");
    }
}
```

### 3.9 使用 PlaceholderAPI 变量

GreatTPA 内置了 PlaceholderAPI 扩展，标识符为 `greattpa`，可直接在 PlaceholderAPI 支持的任意位置使用：

- `%greattpa_pendingrequests%`：待处理传送请求数量
- `%greattpa_toggle%`：免打扰状态文本（开启/关闭）
- `%greattpa_togglebool%`：免打扰状态布尔值（true/false）
- `%greattpa_homes%`：玩家当前家园数量
- `%greattpa_maxhomes%`：玩家最大家园数量
- `%greattpa_freehomesleft%`：玩家剩余免费家园数量
- `%greattpa_cooldown_<command>%`：指定命令的剩余冷却秒数（如 `%greattpa_cooldown_tpa%`）
- `%greattpa_deaths%`：当前保存的死亡记录数量
- `%greattpa_lastdeath_world%`：最近一次死亡所在世界名
- `%greattpa_lastdeath_x%`：最近一次死亡 X 坐标（保留一位小数）
- `%greattpa_lastdeath_y%`：最近一次死亡 Y 坐标（保留一位小数）
- `%greattpa_lastdeath_z%`：最近一次死亡 Z 坐标（保留一位小数）
- `%greattpa_lastdeath_reason%`：最近一次死亡原因
- `%greattpa_lastdeath_time%`：最近一次死亡时间（yyyy-MM-dd HH:mm:ss）
- `%greattpa_homemail_unread%`：玩家当前家园邮件数量
- `%greattpa_homevisitor_enabled%`：家园访客收费是否开启（开启/关闭）
- `%greattpa_homevisitor_cost%`：家园访客传送费用（格式化文本，自动根据币种）
- `%greattpa_homevisitor_currency%`：家园访客费用币种（money/points）
- `%greattpa_homevisitor_taxpercent%`：系统抽税百分比
- `%greattpa_version%`：GreatTPA 插件版本号
- `%greattpa_language%`：当前配置语言（global-settings.language）

如果你需要在自己的插件中通过 `GreatTPAApi` 手动调用这些变量，可以直接使用 `PlaceholderAPIUtil`：

```java
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.utils.PlaceholderAPIUtil;

public class PlaceholderApiExample {

    public String getPendingRequests(Player player) {
        PlaceholderAPIUtil placeholder = GreatTPAApi.getPlaceholderAPI();
        if (placeholder == null) {
            return "0";
        }
        return placeholder.onRequest(player, "pendingrequests");
    }
}
```

### 3.2 通过 HomeManager 读写家园

```java
import org.bukkit.Location;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.managers.HomeManager;
import xyz.tolite.greatTPA.database.models.HomeLocation;

public class HomeApiExample {

    public void createHome(Player player, String name) {
        HomeManager homeManager = GreatTPAApi.getHomeManager();
        Location loc = player.getLocation();

        boolean success = homeManager.createHome(player, name, loc);

        if (success) {
            player.sendMessage("已为你创建家园: " + name);
        } else {
            player.sendMessage("创建家园失败（可能达到上限）");
        }
    }

    public void teleportToHome(Player player, String name) {
        HomeManager homeManager = GreatTPAApi.getHomeManager();
        HomeLocation home = homeManager.getHome(player, name);

        if (home == null) {
            player.sendMessage("未找到家园: " + name);
            return;
        }

        GreatTPAApi.getTeleportUtil().safeTeleport(player, home.toLocation());
    }
}
```

### 3.3 调整 TPA 冷却 / 自定义冷却

```java
import java.util.UUID;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.managers.CooldownManager;

public class CooldownApiExample {

    public void setCustomCooldown(Player player, String key, int seconds) {
        CooldownManager cooldownManager = GreatTPAApi.getCooldownManager();
        cooldownManager.setCooldown(player, key, seconds);
    }

    public boolean checkCooldown(Player player, String key) {
        CooldownManager cooldownManager = GreatTPAApi.getCooldownManager();
        if (cooldownManager.hasCooldown(player, key)) {
            long remain = cooldownManager.getCooldown(player, key);
            player.sendMessage("冷却中，还需 " + remain + " 秒");
            return true;
        }
        return false;
    }

    public void clearPlayerAllCooldowns(UUID uuid) {
        GreatTPAApi.getCooldownManager().clearPlayerCooldowns(uuid);
    }
}
```

### 3.4 访问 / 修改玩家 TPA 设置和黑名单

```java
import java.util.UUID;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.managers.RequestManager;

public class RequestApiExample {

    public void toggleTPA(UUID uuid, boolean enabled) {
        RequestManager requestManager = GreatTPAApi.getRequestManager();
        requestManager.setToggleEnabled(uuid, enabled);
    }

    public void blockPlayer(UUID player, UUID blocked) {
        GreatTPAApi.getRequestManager().addBlockedPlayer(player, blocked);
    }

    public void unblockPlayer(UUID player, UUID blocked) {
        GreatTPAApi.getRequestManager().removeBlockedPlayer(player, blocked);
    }

    public boolean isAutoAcceptEnabled(UUID uuid) {
        RequestManager requestManager = GreatTPAApi.getRequestManager();
        return requestManager.isAutoAcceptEnabled(uuid);
    }

    public void setAutoAccept(UUID uuid, boolean enabled) {
        RequestManager requestManager = GreatTPAApi.getRequestManager();
        requestManager.setAutoAcceptEnabled(uuid, enabled);
    }
}
```

### 3.5 使用经济系统（金币 / 点券）

```java
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.managers.EconomyManager;

public class EconomyApiExample {

    public boolean charge(Player player, double amount) {
        EconomyManager economy = GreatTPAApi.getEconomyManager();

        if (!economy.isEconomyEnabled()) {
            return true;
        }

        if (!economy.hasEnough(player, amount)) {
            player.sendMessage("余额不足，需要 " + economy.format(amount));
            return false;
        }

        if (!economy.withdraw(player, amount)) {
            player.sendMessage("扣费失败，请联系管理员");
            return false;
        }

        player.sendMessage("已扣除 " + economy.format(amount));
        return true;
    }
}
```

### 3.6 使用家园访客权限 / 收费设置

```java
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.managers.HomePermissionManager;

public class HomePermissionApiExample {

    public void enablePaidTeleport(Player owner, String currencyType, int amount) {
        HomePermissionManager permissionManager = GreatTPAApi.getHomePermissionManager();
        UUID ownerId = owner.getUniqueId();

        String type = currencyType.equalsIgnoreCase("points") ? "points" : "money";
        permissionManager.updateTeleportSetting(ownerId, true, type, amount);
    }

    public void addWhitelist(Player owner, String homeName, Player target) {
        HomePermissionManager permissionManager = GreatTPAApi.getHomePermissionManager();
        permissionManager.addWhitelist(owner.getUniqueId(), homeName, target.getUniqueId());
    }

    public void listWhitelist(Player owner) {
        HomePermissionManager permissionManager = GreatTPAApi.getHomePermissionManager();
        Map<String, Set<UUID>> whitelist = permissionManager.listWhitelist(owner.getUniqueId());
        owner.sendMessage("当前白名单家园数: " + whitelist.size());
    }
}
```

### 3.7 通过 TeleportUtil 安全传送

```java
import org.bukkit.Location;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.utils.TeleportUtil;

public class TeleportApiExample {

    public void safeTeleport(Player player, Location target) {
        TeleportUtil teleportUtil = GreatTPAApi.getTeleportUtil();
        if (!teleportUtil.safeTeleport(player, target)) {
            player.sendMessage("传送失败，目标点可能不安全");
        }
    }
}
```

### 3.8 使用死亡记录 / Back 系统

```java
import java.util.List;
import java.util.UUID;
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.database.models.DeathLocation;
import xyz.tolite.greatTPA.managers.DeathManager;

public class BackApiExample {

    public void showLastDeath(Player player) {
        DeathManager deathManager = GreatTPAApi.getDeathManager();
        UUID uuid = player.getUniqueId();

        DeathLocation last = deathManager.getLastDeathLocation(uuid);
        if (last == null) {
            player.sendMessage("暂时没有死亡记录");
            return;
        }

        player.sendMessage("你上次死在世界 " + last.getWorld()
                + " 坐标 " + last.getX() + " " + last.getY() + " " + last.getZ());
    }
}
```

---

## 4. 修改 GUI / 文本 / 配置

### 4.1 获取并重新打开 GUI

```java
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.gui.GUIManager;

public class GuiApiExample {

    public void openHomeGui(Player player) {
        GUIManager guiManager = GreatTPAApi.getGuiManager();
        guiManager.openHomeGUI(player);
    }

    public void openBackGui(Player player) {
        GreatTPAApi.getGuiManager().openBackGUI(player);
    }

    public void openTpaGui(Player player) {
        GUIManager guiManager = GreatTPAApi.getGuiManager();
        guiManager.openTpaGUI(player, 1);
    }
}
```

### 4.2 使用 MessageUtil 发送多语言消息

```java
import org.bukkit.entity.Player;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.utils.MessageUtil;

public class MessageApiExample {

    public void sendTpaMessage(Player player) {
        MessageUtil messageUtil = GreatTPAApi.getMessageUtil();
        messageUtil.sendMessage(player, "tpa.sent", "目标玩家名");
    }
}
```

### 4.3 直接访问配置

```java
import org.bukkit.configuration.file.FileConfiguration;
import xyz.tolite.greatTPA.api.GreatTPAApi;
import xyz.tolite.greatTPA.utils.ConfigUtil;

public class ConfigApiExample {

    public void printMaxHomes() {
        ConfigUtil configUtil = GreatTPAApi.getConfigUtil();
        FileConfiguration mainConfig = GreatTPAApi.getPlugin().getConfig();

        int maxHomes = mainConfig.getInt("homes.max-homes", 15);
        GreatTPAApi.getPlugin().getLogger().info("当前配置 homes.max-homes = " + maxHomes);
    }
}
```

---

## 5. 注意事项与建议

- GreatTPA 使用数据库和缓存，请尽量使用 Manager 提供的方法，不要绕过它们直接操作数据库。
- 你可以通过这些 API **修改所有数据**（包括家园、请求、冷却、死亡记录等），请注意与原插件逻辑保持一致，避免产生“脏数据”。
- 如果你的逻辑会大量读写数据，建议在自己的插件中做一层封装，避免在项目到处直接依赖具体 Manager。

如需更多更高级的封装（例如“一行代码创建付费家园并传送”），可以在 `GreatTPAApi` 之外再约定更高层的 Helper 类，或在此基础上继续扩展。  
