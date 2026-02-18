# TangCobblemonFish 开发日志

## 版本 1.4.0

### 2026-02-19 逻辑修正

#### 玩家掉线/逃跑处理逻辑修正
- ✅ **普通宝可梦**：玩家掉线/逃跑时立即消失
- ✅ **神兽宝可梦**：保护时间内不会消失，只有时间到了才自动消失
- ✅ 新增 `NormalPokemonManager` 管理普通宝可梦
- ✅ 神兽保护机制独立运行，不受玩家在线状态影响

#### 行为说明
| 宝可梦类型 | 玩家掉线/逃跑 | 保护期结束 |
|-----------|--------------|-----------|
| 普通宝可梦 | 立即消失 | - |
| 神兽宝可梦 | 继续存在 | 自动消失 |

---

## 版本 1.3.0

### 2026-02-19 功能增强

#### 全息显示跟随玩家
- ✅ 添加每 tick 位置更新任务
- ✅ 全息显示会跟随玩家移动
- ✅ 钓到结果后停止跟随（固定位置显示）

#### 玩家掉线/逃跑处理
- ✅ 玩家退出时自动清理全息显示
- ✅ 玩家退出时结束钓鱼保护
- ✅ 玩家退出时神兽立即消失

#### 神兽保护机制
- ✅ 神兽钓到后触发 2 分钟保护期（可配置）
- ✅ 保护期内玩家必须捕获神兽
- ✅ 保护期结束神兽自动消失
- ✅ 玩家掉线神兽立即消失
- ✅ 内置全世代神兽列表（可自定义）
- ✅ 自定义提示消息

#### 配置更新

```yaml
# 神兽保护设置
legendary-protection:
  enabled: true
  duration: 120
  start-message: "&6&l★ 神兽降临 ★ &e%pokemon% &f你有 &c%time%秒 &f时间捕获！"
  expire-message: "&c神兽 %pokemon% 已消失..."
  pokemon-list:
    - "articuno"
    - "zapdos"
    # ... 更多神兽
```

---

## 版本 1.2.0

### 2026-02-19 代码审查修复

#### 钓鱼保护完善
- ✅ 阻止玩家受到伤害 (`EntityDamageEvent`)
- ✅ 阻止玩家被实体交互 (`PlayerInteractEntityEvent`)
- ✅ 阻止玩家与方块交互 (`PlayerInteractEvent`)
- ✅ 阻止怪物瞄准钓鱼玩家 (`EntityTargetEvent`)

#### API 增强
- ✅ 新增 `isFishing(player: Player)` 方法 - 检查玩家是否正在钓鱼
- ✅ 新增 `isFishing(playerId: UUID)` 方法 - 通过 UUID 检查
- ✅ 新增 `getHologramText(player: Player)` 方法 - 获取当前全息文本
- ✅ 新增 `getHologramText(playerId: UUID)` 方法 - 通过 UUID 获取
- ✅ 新增 `hasActiveHologram(player: Player)` 方法 - 检查是否有活跃全息显示

#### 代码重构
- ✅ HologramManager 重构 - 提取 `createHologram()` 和 `spawnArmorStand()` 方法
- ✅ 消除重复代码 - 统一全息显示创建逻辑
- ✅ 添加 `currentHologramText` 缓存 - 支持获取当前显示文本

---

## 版本 1.1.0

### 2026-02-19 功能增强

#### 新增功能

##### PVP 冷却保护
- ✅ 钓鱼前检测 PVP 状态
- ✅ 可配置冷却时间（默认 30 秒）
- ✅ PVP 冷却中禁止钓鱼
- ✅ 自定义提示消息

##### 全息显示系统
- ✅ 钓鱼开始时显示"钓鱼中..."状态
- ✅ 钓到宝可梦后显示结果（名称、等级、闪光标识）
- ✅ 可配置显示内容和时长
- ✅ 自动清理防止内存泄漏

##### 钓鱼保护系统
- ✅ 整个钓鱼过程全程保护（从抛竿到收竿）
- ✅ 防止玩家受到伤害
- ✅ 防止玩家被交互
- ✅ 保护开始/结束提示消息

##### 指令系统美化
- ✅ 使用 `------` 分隔符
- ✅ 清晰的指令说明
- ✅ 新增指令：
  - `/tangfish help` - 显示帮助
  - `/tangfish reload` - 重载配置
  - `/tangfish stats` - 查看统计
  - `/tangfish info` - 查看插件信息
  - `/tangfish list` - 列出钓竿配置
  - `/tangfish debug <on|off>` - 切换调试模式

#### 配置更新

```yaml
# PVP 保护设置
pvp-protection:
  enabled: true
  cooldown: 30
  message: "&c你正处于 PVP 冷却中，还需等待 %time% 秒才能钓鱼！"

# 全息显示设置
hologram:
  enabled: true
  fishing-text:
    - "&b&l钓鱼中..."
    - "&7请耐心等待..."
  duration: 60
  lines:
    - "&6&l钓到了！"
    - "&e%pokemon% &7Lv.%level%"
    - "%shiny%"
  shiny-text: "&b&l★ 闪光 ★"
  normal-text: ""
  offset-y: 2.5

# 钓鱼保护设置
fishing-protection:
  enabled: true
  start-message: "&a钓鱼保护已激活！"
  end-message: "&7钓鱼保护已结束。"
```

#### 事件监听优化
- ✅ 使用 `POKEROD_CAST_PRE` 检测抛竿前 PVP 状态
- ✅ 使用 `POKEROD_CAST_POST` 启动保护和全息显示
- ✅ 使用 `BOBBER_SPAWN_POKEMON_MODIFY` 修改宝可梦属性
- ✅ 使用 `BOBBER_SPAWN_POKEMON_POST` 显示钓到结果
- ✅ 使用 `POKEROD_REEL` 结束保护和清理全息显示

---

## 版本 1.0.0

### 2026-02-19 代码质量完善

#### 配置验证
- ✅ 验证 `debug` 和 `language` 字段存在性和类型
- ✅ 验证钓竿配置结构（name, min-level, max-level, shiny-chance, pokemon-list）
- ✅ 验证宝可梦权重值（必须为正整数）
- ✅ 自动修正无效值（如等级范围、闪光概率）

#### 多语言实现
- ✅ 使用 `ResourceBundle` 实现（不使用反射）
- ✅ 处理语言文件不存在的情况（回退到默认语言）
- ✅ 支持占位符替换 `%pokemon%` 和 `%level%`
- ✅ 提供 `isLanguageAvailable()` 和 `getAvailableLanguages()` 方法

#### API设计
- ✅ `registerFishingRod()` - 供附属插件注册自定义钓竿
- ✅ `unregisterFishingRod()` - 注销钓竿配置
- ✅ `isShiny()` - 闪光判定
- ✅ `getRandomLevel()` - 随机等级
- ✅ `getRandomPokemon()` - 加权随机选择宝可梦
- ✅ `createPokemon()` - 创建宝可梦实例
- ✅ 完整的 KDoc 文档注释

#### 代码可读性
- ✅ 所有类和方法添加 KDoc 注释
- ✅ 使用 Kotlin 最佳实践（data class, object, require）
- ✅ 避免重复代码

#### 异常处理
- ✅ 处理无效配置（自动修正或使用默认值）
- ✅ 处理未匹配钓竿（使用默认行为）
- ✅ 处理无效宝可梦名称（记录错误日志）
- ✅ 所有事件处理使用 try-catch 包裹

---

### 项目结构

```
TangCobblemonFish/
├── src/main/
│   ├── kotlin/com/tangcobblemonfish/kyotoanimation/
│   │   ├── Main.kt                    # 主类
│   │   ├── api/
│   │   │   └── FishAPI.kt             # API（完整文档）
│   │   ├── command/
│   │   │   └── TangFishCommand.kt     # 指令处理
│   │   ├── config/
│   │   │   └── ConfigManager.kt       # 配置管理（完整验证）
│   │   ├── lang/
│   │   │   └── LanguageConfig.kt      # 多语言（ResourceBundle）
│   │   ├── listener/
│   │   │   └── FishingListener.kt     # 事件监听（异常处理）
│   │   ├── manager/
│   │   │   ├── PvpProtectionManager.kt    # PVP 保护管理
│   │   │   ├── HologramManager.kt         # 全息显示管理
│   │   │   └── FishingProtectionManager.kt # 钓鱼保护管理
│   │   └── util/
│   │       └── RandomUtils.kt         # 工具类（加权随机）
│   └── resources/
│       ├── plugin.yml
│       ├── config.yml
│       ├── languages/
│       │   ├── zh.yml
│       │   └── en.yml
│       └── fishing-rods/
│           ├── poke_rod.yml
│           ├── great_rod.yml
│           ├── ultra_rod.yml
│           └── master_rod.yml
```

---

### 钓竿配置文件格式

```yaml
# 钓竿配置示例
name: "Poke Rod"           # 显示名称
min-level: 1               # 最小等级 (1-100)
max-level: 20              # 最大等级 (1-100)
shiny-chance: 0.5          # 闪光概率 (0-100)

# 宝可梦列表（带权重）
pokemon-list:
  magikarp: 100            # 权重 100
  goldeen: 60              # 权重 60
  staryu: 40               # 权重 40
```

---

### API 使用示例

```kotlin
// 获取 API 实例
val api = Main.instance.api

// 注册自定义钓竿
val config = FishingRodConfig(
    name = "Custom Rod",
    minLevel = 1,
    maxLevel = 50,
    shinyChance = 2.0,
    pokemonList = mapOf("pikachu" to 100, "eevee" to 50)
)
api.registerFishingRod("custom_rod", config)

// 获取随机等级
val level = api.getRandomLevel(10, 50)

// 检查是否闪光
val isShiny = api.isShiny(1.5)
```

---

## 已实现功能

- [x] 项目基础结构搭建
- [x] 配置管理系统（完整验证）
- [x] 钓鱼配置（独立文件 + 权重系统）
- [x] 多语言系统（ResourceBundle）
- [x] 钓鱼事件监听（异常处理）
- [x] API设计（完整文档）
- [x] 工具类（加权随机）
- [x] 默认配置 (Cobblemon 原版钓竿)
- [x] 语言文件
- [x] 主类注册
- [x] 代码注释和文档
- [x] PVP 冷却保护
- [x] 全息显示系统
- [x] 钓鱼保护系统
- [x] 指令系统美化
