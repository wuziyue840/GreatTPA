# GreatTPA

[![Version](https://img.shields.io/badge/Version-1.0.8-brightgreen.svg)](https://github.com/yourusername/GreatTPA/releases)
[![Java](https://img.shields.io/badge/Java-21+-orange.svg)](https://www.oracle.com/java/technologies/javase-jdk21-downloads.html)
[![Bukkit](https://img.shields.io/badge/Bukkit-1.21+-green.svg)](https://www.spigotmc.org/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Folia](https://img.shields.io/badge/Folia-Compatible-blue.svg)](https://papermc.io/software/folia)

## 项目概述

GreatTPA 是一个为Paper 服务器以及旗下分支打造的全能传送插件。它覆盖了几乎所有常见的传送场景：玩家互传、家园点、死亡点返回、随机传送，并提供完整的图形界面管理、经济系统对接、消息按钮、占位符支持、跨服跳转、数据库工具与丰富的可配置项。

### 功能总览

- 传送请求系统：`/tpa`、`/tpahere`、接受/拒绝/取消、免打扰、屏蔽名单、请求列表与超时机制
- 家园系统：设置/删除/传送到家园点，支持免费家园数量与货币类型（金钱/点券/免费）
- 家园访客与收益：支持家园访客付费传送与系统抽税，将费用按比例分给家园主人
- 家园邮件系统：为家园主人和管理员记录来自 `/tpatphome` 的请求，支持离线保存与 GUI 查看、管理员清理
- 死亡记录返回：记录死亡点并通过 GUI 查看、传送、删除，支持分次费用（钱或点券）
- 随机传送：基于安全检测与世界边界的安全随机点，参数可配置
- GUI 管理：控制面板/家园/死亡记录/家园邮件等界面，带可自定义边框与按钮
- 经济系统：内置 Vault 金钱与 PlayerPoints 点券对接，支持格式化与两种币种
- 粒子效果：CIRCLE/FALLING/HALO 三种效果，施法/等待阶段可选显示与频率控制
- 冷却与施法：所有命令均可配置施法时间、最大移动距离、等待时间与冷却
- 多语言：中文/英文语言包，支持十六进制颜色与传统颜色代码
- 占位符：提供在线请求数、免打扰状态、家园数量、最大家园、命令冷却等占位符
- 跨服传送：可选 BungeeCord 跳服支持
- 数据库：SQLite/MySQL 支持，带数据转换、导入/导出、清理任务

## 安装指南

### 安装指南

#### 环境要求

- **Java 版本**：Java 21 或更高版本
- **Minecraft 版本**：1.21 或更高版本
- **服务端类型**：Paper及其分支，支持Folia多线程服务器

#### 安装步骤

1. 下载最新版本的 GreatTPA 插件文件
2. 将插件文件放入服务器的 `plugins` 目录
3. 重启服务器或使用 `/reload` 命令重载插件
4. 根据需要修改 `plugins/GreatTPA/config.yml` 配置文件
5. 使用 `/tpareload` 命令重载配置

#### 依赖插件（可选）

- **Vault**：用于经济系统功能
- **PlayerPoints**：用于点券经济系统
- **PlaceholderAPI**：用于变量替换功能
  
> 插件会在启动时自动检测 PlaceholderAPI 并注册扩展。

## 命令介绍

### 玩家命令

#### `/tpa <玩家>`
- **功能描述**：请求传送到指定玩家身边
- **使用权限**：`greattpa.tpa`
- **参数说明**：
  - `玩家`：目标玩家的名称
- **使用示例**：`/tpa Steve`

#### `/tpahere <玩家>`
- **功能描述**：请求指定玩家传送到你身边
- **使用权限**：`greattpa.tpahere`
- **参数说明**：
  - `玩家`：目标玩家的名称
- **使用示例**：`/tpahere Steve`

#### `/tpaaccept [玩家]`
- **功能描述**：接受传送请求
- **使用权限**：`greattpa.tpaaccept`
- **参数说明**：
  - `玩家`（可选）：指定玩家的传送请求，不指定则接受最新请求
- **使用示例**：
  - `/tpaaccept`
  - `/tpaaccept Steve`

#### `/tpadeny [玩家]`
- **功能描述**：拒绝传送请求
- **使用权限**：`greattpa.tpadeny`
- **参数说明**：
  - `玩家`（可选）：指定玩家的传送请求，不指定则拒绝最新请求
- **使用示例**：
  - `/tpadeny`
  - `/tpadeny Steve`

#### `/tpacancel [玩家]`
- **功能描述**：取消已发送的传送请求
- **使用权限**：`greattpa.tpacancel`
- **参数说明**：
  - `玩家`（可选）：指定玩家的传送请求，不指定则取消最新请求
- **使用示例**：
  - `/tpacancel`
  - `/tpacancel Steve`

#### `/tpatoggle`
- **功能描述**：切换免打扰模式，开启后自动拒绝所有传送请求
- **使用权限**：`greattpa.tpatoggle`
- **参数说明**：无
- **使用示例**：`/tpatoggle`

#### `/tpablock <玩家>`
- **功能描述**：屏蔽指定玩家的传送请求
- **使用权限**：`greattpa.tpablock`
- **参数说明**：
  - `玩家`：要屏蔽的玩家名称
- **使用示例**：`/tpablock Steve`

#### `/tpaunblock <玩家>`
- **功能描述**：解除对指定玩家的屏蔽
- **使用权限**：`greattpa.tpaunblock`
- **参数说明**：
  - `玩家`：要解除屏蔽的玩家名称
- **使用示例**：`/tpaunblock Steve`

#### `/tpalist`
- **功能描述**：查看待处理的传送请求列表
- **使用权限**：`greattpa.tpalist`
- **参数说明**：无
- **使用示例**：`/tpalist`

#### `/tpatphome <玩家> <家园名>`
- **功能描述**：请求传送到指定玩家的指定家园点
- **使用权限**：`greattpa.tpatphome`
- **参数说明**：
  - `玩家`：目标玩家的名称
  - `家园名`：目标家园点的名称
- **使用示例**：`/tpatphome Steve base`

#### `/tpartp`
- **功能描述**：随机传送到当前位置附近的安全地点
- **使用权限**：`greattpa.tpartp`
- **参数说明**：无
- **使用示例**：`/tpartp`

#### `/tpahome [名称]`
- **功能描述**：传送到指定的家园点
- **使用权限**：`greattpa.tpahome`
- **参数说明**：
  - `名称`（可选）：家园点名称，不指定则传送到默认家园
- **使用示例**：
  - `/tpahome`
  - `/tpahome base`

#### `/tpasethome <名称>`
- **功能描述**：设置当前位置为家园点
- **使用权限**：`greattpa.tpasethome`
- **参数说明**：
  - `名称`：家园点名称
- **使用示例**：`/tpasethome base`

#### `/tpadelhome <名称>`
- **功能描述**：删除指定的家园点
- **使用权限**：`greattpa.tpadelhome`
- **参数说明**：
  - `名称`：要删除的家园点名称
- **使用示例**：`/tpadelhome base`

#### `/back`
- **功能描述**：传送到最后一次死亡地点
- **使用权限**：`greattpa.back`
- **参数说明**：无
- **使用示例**：`/back`

#### `/tpagui <back/home/panel/email>`
- **功能描述**：打开 GUI 界面
- **使用权限**：`greattpa.tpagui`
- **参数说明**：
-  - `back`：打开死亡记录界面
-  - `home`：打开家园管理界面
-  - `panel`：打开控制面板界面
-  - `email`：打开家园邮件界面（查看来自 `/tpatphome` 的请求记录）
- **使用示例**：
-  - `/tpagui home`
-  - `/tpagui back`
-  - `/tpagui panel`
-  - `/tpagui email`

#### `/tpaautoaccept <on/off>`
- **功能描述**：设置是否自动同意 /tpa 请求
- **使用权限**：`greattpa.tpaautoaccept`
- **参数说明**：
  - `on/off`：开启或关闭自动接受
- **使用示例**：
  - `/tpaautoaccept on`
  - `/tpaautoaccept off`

#### `/tpahomemailgui`
- **功能描述**：打开家园传送消息界面
- **使用权限**：`greattpa.tpahomemail`
- **参数说明**：无
- **使用示例**：`/tpahomemailgui`

#### `/tpahelp`
- **功能描述**：显示帮助信息
- **使用权限**：`greattpa.tpahelp`
- **参数说明**：无
- **使用示例**：`/tpahelp`

### 管理员命令

#### `/tpareload`
- **功能描述**：重载插件配置
- **使用权限**：`greattpa.reload`
- **参数说明**：无
- **使用示例**：`/tpareload`

#### `/tpadata <convert/import/export/clean> [参数]`
- **功能描述**：数据管理命令
- **使用权限**：`greattpa.tpadata`
- **参数说明**：
-  - `convert`：转换数据库类型（mysql/sqlite）
-  - `import`：导入配置
-  - `export`：导出配置
-  - `clean`：清理过期数据
- **使用示例**：
-  - `/tpadata convert mysql`
-  - `/tpadata export backup`
-  - `/tpadata clean`

#### `/tpahomeset cost <money/points> <金额>`
- **功能描述**：设置家园传送费用
- **使用权限**：`greattpa.tpahomeset`
- **参数说明**：
  - `cost`：设置费用模式
  - `money/points`：费用类型（金钱或点券）
  - `金额`：费用金额
- **使用示例**：
  - `/tpahomeset cost money 100`
  - `/tpahomeset cost points 50`

#### `/tpahomemailclear <玩家>`
- **功能描述**：清空指定玩家的家园邮件
- **使用权限**：`greattpa.tpahomemail.admin`
- **参数说明**：
-  - `玩家`：要清空家园邮件的目标玩家名称
- **使用示例**：`/tpahomemailclear Steve`

#### `/tpahomemailclearall`
- **功能描述**：清空所有玩家的家园邮件
- **使用权限**：`greattpa.tpahomemail.admin`
- **参数说明**：无
- **使用示例**：`/tpahomemailclearall`

## 详细功能说明

### 传送请求系统
- 请求创建、超时与清理：请求由 `RequestManager` 维护，超时由定时任务清理（参考 `src/main/java/xyz/tolite/greatTPA/managers/RequestManager.java` 与计划任务）。
- 免打扰模式：玩家可通过命令或控制面板切换免打扰，自动拒绝所有请求（控制面板按钮位于 `GUIManager.java:189`）。
- 屏蔽名单：支持屏蔽/解除屏蔽指定玩家的请求。
- 聊天按钮：在请求消息中插入“接受/拒绝”按钮，兼容旧版本聊天展示（`utils/MessageUtil.java`）。
- 维度/安全限制与施法：所有传送经 `TeleportTask` 与 `TeleportUtil` 校验，支持施法、等待、最大移动距离。

### 家园系统
- 设置/删除/传送：`/tpasethome`、`/tpadelhome`、`/tpahome` 与 GUI 操作。
- 免费家园与费用：`homes.free-homes` 控制免费数量；创建/传送费用支持“金钱/点券/免费”三种类型，由 `HomeManager` 动态计算（GUI 显示逻辑见 `gui/GUIManager.java:330-342`）。
- 可选扩展上限与分档价格：`homes.allow-purchase`、`homes.free-homes-per`、`homes.free-homes-per-price`。
- 家园 GUI：内容区采用 4×7 布局，边框与按钮均可在 `gui/home.yml` 配置。
- 访客传送费用：家园主人可通过 `/tpahomeset cost money/points <金额>` 设置访客传送费用；也可在 `config.yml` 的 `command-settings.tpahomeset.visitor-default.*` 中设置全局默认与锁定策略。

### 死亡记录返回
- 记录与管理：自动记录死亡位置，GUI 中查看传送或右键删除。
- 分次费用：`gui/back.yml` 的 `costs` 支持按死亡记录索引设置 `price`（金钱）或 `point`（点券），未配置默认为免费（费用解析见 `gui/GUIManager.java:281-305`）。

### 随机传送
- 安全点生成：多次尝试寻找安全地点，检查站立/头部空间/液体/危险方块与世界边界（`utils/TeleportUtil.java` 与 `commands/TPARTPCommand.java`）。
- 参数可配：最小/最大距离、施法/等待、冷却均在 `config.yml` 的 `command-settings.tpartp.*`。

### GUI 管理
- 控制面板：展示玩家信息、免打扰开关、快速进入“死亡记录/家园/请求列表”。
- 边框与按钮：所有 GUI 均支持边框材质、名称与槽位自定义，按钮位置与材质可在对应 `gui/*.yml` 中配置。
- 内容区点击：事件处理与索引计算在 `events/GUIListener.java`，行为与费用校验一致。

### 经济系统
- 双币种支持：金钱通过 Vault，点券通过 PlayerPoints。根据配置与逻辑自动选择并格式化显示。
- 扣费与校验：所有费用在传送或创建前进行余额校验与扣除，失败会提示原因。

### 粒子效果
- 效果类型：`CIRCLE`、`FALLING`、`HALO`。
- 显示阶段：可在施法/等待阶段显示，频率可配。
- 版本兼容：对 1.8–1.12 与 1.13+ 的粒子 API 做了兼容处理（`utils/ParticleEffectManager.java`）。

### PlaceholderAPI 占位符
- `%greattpa_pendingrequests%`：待处理传送请求数量
- `%greattpa_toggle%`：免打扰状态文本（开启/关闭）
- `%greattpa_togglebool%`：免打扰状态布尔值（true/false）
- `%greattpa_homes%`：玩家当前家园数量
- `%greattpa_maxhomes%`：玩家最大家园数量
- `%greattpa_freehomesleft%`：玩家剩余免费家园数量
- `%greattpa_cooldown_<command>%`：指定命令的剩余冷却秒数（如 `%greattpa_cooldown_tpa%`、`%greattpa_cooldown_tpatphome%`）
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

### 跨服传送（可选）
- 在 `config.yml` 的 `cross-server.enabled` 打开，并配置 `cross-server.servers` 列表。
- 跳服由 `BungeeCordManager` 通过插件消息通道实现。

### 数据库与任务
- 数据库：支持 SQLite（默认）与 MySQL，连接参数在 `config.yml`。
- 数据转换：`/tpadata convert mysql|sqlite`。
- 导入/导出：支持 `config/messages/back/home/control_panel`。
- 清理任务：定时清理过期请求，可在配置中调整周期。

## 权限节点说明

### 基础权限

#### `greattpa.tpa`
- **作用范围**：玩家间传送请求
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpa` 命令请求传送到其他玩家

#### `greattpa.tpahere`
- **作用范围**：玩家间传送请求
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpahere` 命令请求其他玩家传送到自己

#### `greattpa.tpaaccept`
- **作用范围**：传送请求处理
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpaaccept` 命令接受传送请求

#### `greattpa.tpadeny`
- **作用范围**：传送请求处理
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpadeny` 命令拒绝传送请求

#### `greattpa.tpacancel`
- **作用范围**：传送请求处理
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpacancel` 命令取消已发送的传送请求

#### `greattpa.tpatoggle`
- **作用范围**：传送设置
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpatoggle` 命令切换免打扰模式

#### `greattpa.tpablock`
- **作用范围**：传送设置
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpablock` 命令屏蔽特定玩家的传送请求

#### `greattpa.tpaunblock`
- **作用范围**：传送设置
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpaunblock` 命令解除对特定玩家的屏蔽

#### `greattpa.tpalist`
- **作用范围**：传送请求查看
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpalist` 命令查看待处理的传送请求

#### `greattpa.tpatphome`
- **作用范围**：玩家间传送请求
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpatphome` 命令请求传送到其他玩家的指定家园点

#### `greattpa.tpartp`
- **作用范围**：随机传送
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpartp` 命令进行随机传送

#### `greattpa.tpahome`
- **作用范围**：家园系统
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpahome` 命令传送到家园点

#### `greattpa.tpasethome`
- **作用范围**：家园系统
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpasethome` 命令设置家园点

#### `greattpa.tpadelhome`
- **作用范围**：家园系统
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpadelhome` 命令删除家园点

#### `greattpa.back`
- **作用范围**：死亡点返回
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/back` 命令传送到最后一次死亡地点

#### `greattpa.tpagui`
- **作用范围**：GUI 界面
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpagui` 命令打开 GUI 界面

#### `greattpa.tpaautoaccept`
- **作用范围**：传送设置
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpaautoaccept` 命令设置是否自动同意传送请求

#### `greattpa.tpahomeset`
- **作用范围**：家园系统
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpahomeset` 命令设置家园传送费用

#### `greattpa.tpahomemail`
- **作用范围**：家园邮件系统
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpahomemailgui` 命令查看家园传送邮件

#### `greattpa.tpahomemail.admin`
- **作用范围**：家园邮件系统
- **权限等级**：管理员
- **使用场景**：允许管理员使用 `/tpahomemailclear` 和 `/tpahomemailclearall` 命令管理家园邮件

#### `greattpa.bypass.flying`
- **作用范围**：传送限制
- **权限等级**：管理员
- **使用场景**：允许在飞行状态下使用传送类功能

#### `greattpa.tpahelp`
- **作用范围**：帮助信息
- **权限等级**：玩家
- **使用场景**：允许玩家使用 `/tpahelp` 命令查看帮助信息

### 管理员权限

#### `greattpa.reload`
- **作用范围**：插件管理
- **权限等级**：管理员
- **使用场景**：允许管理员使用 `/tpareload` 命令重载插件配置

#### `greattpa.tpadata`
- **作用范围**：数据管理
- **权限等级**：管理员
- **使用场景**：允许管理员使用 `/tpadata` 命令管理插件数据

### 组合权限

#### `greattpa.player`
- **作用范围**：所有玩家功能
- **权限等级**：玩家
- **使用场景**：包含所有玩家基础权限，适合普通玩家
- **包含权限**：
  - `greattpa.tpa`
  - `greattpa.tpaautoaccept`
  - `greattpa.tpahere`
  - `greattpa.tpaaccept`
  - `greattpa.tpadeny`
  - `greattpa.tpacancel`
  - `greattpa.tpatoggle`
  - `greattpa.back`
  - `greattpa.tpablock`
  - `greattpa.tpaunblock`
  - `greattpa.tpalist`
  - `greattpa.tpatphome`
  - `greattpa.tpartp`
  - `greattpa.tpahome`
  - `greattpa.tpasethome`
  - `greattpa.tpadelhome`
  - `greattpa.tpagui`
  - `greattpa.tpahelp`
  - `greattpa.tpahomeset`
  - `greattpa.tpahomemail`

#### `greattpa.admin`
- **作用范围**：所有管理员功能
- **权限等级**：管理员
- **使用场景**：包含所有管理员权限，适合服务器管理员
- **包含权限**：
  - `greattpa.reload`
  - `greattpa.tpadata`
  - `greattpa.tpahomemail.admin`
  - `greattpa.bypass.flying`

#### `greattpa.*`
- **作用范围**：所有功能
- **权限等级**：超级管理员
- **使用场景**：包含插件所有权限，适合服务器所有者
- **包含权限**：
  - `greattpa.admin`
  - `greattpa.player`

## 配置指南

### 主配置 `config.yml` 关键项

- `global-settings.language`：语言（`zh_CN`/`en`）
- `database`：SQLite/MySQL 参数与清理周期
- `cross-server.enabled`：是否启用 BungeeCord 跨服；`cross-server.servers`：服务器名列表
- `command-settings.<cmd>.*`：每个命令的开关、施法、移动限制、等待与冷却（例如 `tpa`、`tpahere`、`tpartp`、`tpahome` 等）
- `command-settings.tpahomeset.visitor-default.*`：家园访客传送的全局默认费用/锁定配置（是否启用、money/points、是否允许玩家修改、是否覆盖玩家设置）
- `teleport-restrictions.request-timeout`：请求超时秒数
- `particle-effects`：类型/阶段/频率
- `chat-buttons`：是否在请求消息中显示同意/拒绝按钮
- `homes.*`：家园最大数量、免费数量、是否使用点券、分档价格等
- `gui.*.title/rows`：各 GUI 的标题与行数
- `command-aliases.*`：命令别名

### GUI 配置

- `plugins/GreatTPA/gui/back.yml`：死亡记录 GUI 与 `costs`（分次费用：`price`=金钱、`point`=点券）
- `plugins/GreatTPA/gui/home.yml`：家园 GUI；边框 `slots` 与按钮位置
- `plugins/GreatTPA/gui/control_panel.yml`：控制面板按钮与边框

## 项目结构说明

```
GreatTPA/
├── src/main/java/xyz/tolite/greatTPA/  # 主源代码目录
│   ├── api/                           # API相关
│   │   ├── libs/                      # API依赖库
│   │   │   └── boosted-yaml-1.3.7.jar
│   │   └── GreatTPAApi.java           # API接口
│   ├── GreatTPA.java                  # 主类文件
│   ├── commands/                      # 命令处理类
│   │   ├── BaseCommand.java           # 命令基类
│   │   ├── CommandManager.java        # 命令管理器
│   │   ├── TPACommand.java            # TPA命令实现
│   │   ├── TPAHereCommand.java        # TPAHere命令实现
│   │   ├── TPAAcceptCommand.java      # TPAAccept命令实现
│   │   ├── TPAAutoAcceptCommand.java  # TPAAutoAccept命令实现
│   │   ├── TPADenyCommand.java        # TPADeny命令实现
│   │   ├── TPACancelCommand.java      # TPACancel命令实现
│   │   ├── ToggleCommand.java         # Toggle命令实现
│   │   ├── TPABlockCommand.java       # TPABlock命令实现
│   │   ├── TPAUnblockCommand.java     # TPAUnblock命令实现
│   │   ├── TPAListCommand.java        # TPAList命令实现
│   │   ├── TPATPHomeCommand.java      # TPATPHome命令实现
│   │   ├── TPARTPCommand.java         # TPARTP命令实现
│   │   ├── TPAHomeCommand.java        # TPAHome命令实现
│   │   ├── SetHomeCommand.java        # SetHome命令实现
│   │   ├── DelHomeCommand.java        # DelHome命令实现
│   │   ├── TPAHomeSetCommand.java     # TPAHomeSet命令实现
│   │   ├── BackCommand.java           # Back命令实现
│   │   ├── TPAGUICommand.java         # TPAGUI命令实现
│   │   ├── TPAHelpCommand.java        # TPAHelp命令实现
│   │   ├── TPAReloadCommand.java      # TPAReload命令实现
│   │   ├── TPADataCommand.java        # TPAData命令实现
│   │   ├── TPAHomeMailClearCommand.java    # 家园邮件清理命令
│   │   ├── TPAHomeMailClearAllCommand.java # 全部家园邮件清理命令
│   │   └── TPAHomeMailGUICommand.java      # 家园邮件GUI命令
│   ├── database/                      # 数据库相关类
│   │   ├── DatabaseManager.java       # 数据库管理器
│   │   ├── DataConverter.java         # 数据转换器
│   │   ├── models/                    # 数据模型
│   │   │   ├── PlayerData.java        # 玩家数据模型
│   │   │   ├── TPARequest.java        # 传送请求数据模型
│   │   │   ├── HomeLocation.java      # 家园位置数据模型
│   │   │   ├── HomeAdmin.java        # 家园管理模型
│   │   │   ├── HomeTeleportSetting.java # 家园传送设置模型
│   │   │   ├── HomeWhitelistEntry.java # 家园白名单条目模型
│   │   │   └── DeathLocation.java     # 死亡位置数据模型
│   ├── events/                        # 事件处理类
│   │   ├── PlayerListener.java        # 玩家事件监听器
│   │   ├── GUIListener.java           # GUI事件监听器
│   │   └── PlayerChatListener.java    # 玩家聊天监听器
│   ├── gui/                           # GUI界面类
│   │   ├── GUIManager.java            # GUI管理器
│   │   ├── HomeGUI.java               # 家园GUI
│   │   ├── BackGUI.java               # 死亡记录GUI
│   │   └── ControlPanelGUI.java       # 控制面板GUI
│   ├── managers/                      # 管理器类
│   │   ├── RequestManager.java        # 请求管理器
│   │   ├── CooldownManager.java       # 冷却时间管理器
│   │   ├── EconomyManager.java        # 经济管理器
│   │   ├── DeathManager.java          # 死亡点管理器
│   │   ├── HomeManager.java           # 家园管理器
│   │   ├── HomePermissionManager.java # 家园权限管理器
│   │   ├── HomeMailManager.java       # 家园邮件管理器
│   │   ├── GUIManager.java            # GUI管理器
│   │   └── BungeeCordManager.java     # BungeeCord管理器
│   ├── tasks/                         # 定时任务类
│   │   ├── RequestExpireTask.java     # 请求过期任务
│   │   ├── DataCleanupTask.java       # 数据清理任务
│   │   └── TeleportTask.java          # 传送任务
│   └── utils/                         # 工具类
│       ├── ConfigUtil.java            # 配置工具类
│       ├── MessageUtil.java           # 消息工具类
│       ├── TeleportUtil.java          # 传送工具类
│       ├── ParticleEffectManager.java # 粒子效果管理器
│       ├── MaterialCompat.java        # 材料兼容性处理
│       └── PlaceholderAPIUtil.java    # PlaceholderAPI工具类
└── src/main/resources/                # 资源文件目录
    ├── plugin.yml                     # 插件配置文件
    ├── config.yml                     # 默认配置文件
    ├── language/                      # 语言文件目录
    │   ├── zh_CN.yml                  # 中文语言文件
    │   └── en.yml                     # 英文语言文件
    └── gui/                           # GUI配置文件目录
    ├── home.yml                   # 家园GUI配置
    ├── back.yml                   # 死亡记录GUI配置
    ├── control_panel.yml          # 控制面板GUI配置
    ├── email.yml                  # 邮件GUI配置
    ├── home_permission.yml        # 家园权限GUI配置
    └── tpa.yml                    # TPA GUI配置
```

## 常见问题解答

### Q: 如何修改传送的冷却时间？
A: 在 `config.yml` 的 `command-settings.<cmd>.cooldowns` 中设置，单位为秒。

### Q: 如何限制玩家创建的家园数量？
A: 在 `config.yml` 文件中的 `homes.max-homes` 选项可以设置玩家最大家园数量。

### Q: 插件支持哪些经济系统？
A: 插件支持 Vault（钱）与 PlayerPoints（点券），费用显示与扣除会根据逻辑自动选择币种。

### Q: 如何禁用某些功能？
A: 在 `config.yml` 的 `command-settings.<cmd>.enabled` 设置为 `false`。

### Q: 如何修改粒子效果？
A: 在 `config.yml` 文件中的 `particle-effects` 部分可以配置粒子效果的类型、显示时机等参数。

### Q: 如何启用跨服传送？
A: 在 `config.yml` 的 `cross-server.enabled` 设置为 `true`，并配置 `cross-server.servers`。

### Q: 如何切换语言？
A: 在 `config.yml` 文件中的 `global-settings.language` 设置为 `zh_CN`（中文）或 `en`（英文）。

### Q: 如何备份数据？
A: 使用 `/tpadata export <配置名称>` 命令可以导出当前数据作为备份。

### Q: 插件是否支持旧版本 Minecraft？
A: 插件主要针对 1.21+ 版本设计，但包含兼容模式支持部分旧版本。

### Q: 如何解决传送失败的问题？
A: 检查目标位置是否安全，确保玩家不在传送过程中移动，并检查控制台是否有错误信息。

## 构建与开发

- 构建工具：Maven（JDK 21）
- 快速构建：在项目根目录执行 `mvn -DskipTests package` 生成 `target/GreatTPA-<version>.jar`
- 依赖说明：使用 `provided` 方式引用 Paper/Spigot/PlaceholderAPI；Vault 与 PlayerPoints 以 `lib/` 目录中的本地 JAR 引入

## 贡献指南

我们欢迎所有形式的贡献，包括但不限于：

- 报告 Bug
- 提出新功能建议
- 提交代码改进
- 完善文档

### 联系方式

- QQ群: 461220691 [点击加入](https://qm.qq.com/q/CyHCb2hseQ)（Great系列插件交流群）

## 许可证

本项目采用 MIT 许可证，详情请参阅 [LICENSE](LICENSE) 文件。

## 致谢

感谢所有为 GreatTPA 项目做出贡献的开发者和用户！

特别感谢：
- Spigot/Paper 社区提供的 API 支持
- Vault 和 PlayerPoints 开发者提供经济系统集成
- PlaceholderAPI 开发者提供的变量替换支持
- 所有测试用户提供的反馈和建议
