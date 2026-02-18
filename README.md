# 🎣 TangCobblemonFish - Cobblemon 钓鱼附属插件

TangCobblemonFish 是一款专为 Cobblemon 模组设计的钓鱼附属插件，运行于 Arclight 混合服务器。它让你能够为不同的钓竿配置不同的宝可梦奖池，支持权重随机、神兽保护、全息显示等丰富功能。

## ✨ 核心特性

- 🎮 **Cobblemon 集成**：深度集成 Cobblemon 钓鱼事件，支持原版钓竿
- ⚖️ **权重随机系统**：基于权重的精准抽奖算法，支持无限种宝可梦配置
- 🛡️ **神兽保护机制**：神兽钓到后触发保护期，保护期内不会消失
- 📺 **全息显示**：钓鱼时显示全息文本，跟随玩家移动
- ⚔️ **PVP 保护**：钓鱼期间免疫伤害，PVP 冷却检测
- 🌍 **多语言支持**：内置中英文语言文件，支持自定义

## 📊 兼容性概览

| 服务端类型 | 支持版本 | 状态 |
|:----------:|:--------:|:----:|
| Arclight | 1.21.1 | ✅ |
| Cobblemon | 1.7.1+ | ✅ |

## 📁 项目框架指南

### 源码结构 (`src/main/kotlin`)

```
com.tangcobblemonfish.kyotoanimation
│
├── Main.kt                    # 核心入口 - 插件生命周期管理
│
├── api/                       # API 层
│   └── FishAPI                # 供附属插件调用的公共接口
│
├── command/                   # 指令系统
│   └── TangFishCommand        # 处理 /tangfish 及其子命令
│
├── config/                    # 配置中心
│   └── ConfigManager          # 加载钓竿配置，管理奖池数据
│
├── lang/                      # 多语言系统
│   └── LanguageConfig         # 处理多语言映射
│
├── listener/                  # 事件枢纽
│   └── FishingListener        # 监听 Cobblemon 钓鱼事件
│
├── manager/                   # 管理器
│   ├── PvpProtectionManager   # PVP 冷却保护
│   ├── HologramManager        # 全息显示管理
│   ├── FishingProtectionManager # 钓鱼期间保护
│   ├── LegendaryProtectionManager # 神兽保护机制
│   └── NormalPokemonManager   # 普通宝可梦管理
│
└── util/                      # 工具包
    └── RandomUtils            # 高性能权重随机算法
```

### 资源结构 (`src/main/resources`)

| 文件 | 描述 |
|:-----|:-----|
| `plugin.yml` | 插件元数据 - 名称、版本、主类、命令 |
| `config.yml` | 主配置文件 - 功能开关、消息设置 |
| `fishing-rods/` | 钓竿配置目录 - 各钓竿的宝可梦奖池 |
| `languages/` | 多语言存储库 - zh.yml / en.yml |

## 🚀 快速开始

### 安装

1. 下载最新的 `TangCobblemonFish.jar` 文件
2. 将文件放入 Arclight 服务器的 `plugins` 目录
3. 确保 Cobblemon 模组已正确安装
4. 重启服务器，插件会自动生成配置文件

### 构建源码

```bash
git clone https://github.com/yourusername/TangCobblemonFish.git
cd TangCobblemonFish
gradlew build
```

构建产物位于 `build/libs/TangCobblemonFish-x.x.x.jar`

## ⚙️ 配置文件

### 主配置 (`config.yml`)

```yaml
# 调试模式
debug: false

# 语言设置
language: "zh"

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

# 神兽保护设置
legendary-protection:
  enabled: true
  duration: 120
  start-message: "&6&l★ 神兽降临 ★ &e%pokemon% &f你有 &c%time%秒 &f时间捕获！"
  expire-message: "&c神兽 %pokemon% 已消失..."
```

### 钓竿配置 (`fishing-rods/poke_rod.yml`)

```yaml
name: "Poke Rod"
min-level: 1
max-level: 20
shiny-chance: 0.5

pokemon-list:
  magikarp: 100
  goldeen: 60
  staryu: 40
  psyduck: 30
  poliwag: 25
```

## 📝 指令说明

| 指令 | 描述 | 权限 |
|:-----|:-----|:-----|
| `/tangfish help` | 显示帮助菜单 | - |
| `/tangfish reload` | 重载配置文件 | `tangcobblemonfish.reload` |
| `/tangfish stats` | 查看插件统计 | `tangcobblemonfish.command` |
| `/tangfish info` | 查看插件信息 | `tangcobblemonfish.command` |
| `/tangfish list` | 列出钓竿配置 | `tangcobblemonfish.command` |
| `/tangfish debug <on\|off>` | 切换调试模式 | `tangcobblemonfish.admin` |

### 权限节点

| 权限 | 描述 | 默认 |
|:-----|:-----|:-----|
| `tangcobblemonfish.admin` | 管理员权限 | OP |
| `tangcobblemonfish.reload` | 重载配置权限 | OP |
| `tangcobblemonfish.command` | 基础指令权限 | 所有人 |

## 🔧 技术规格

| 项目 | 详情 |
|:-----|:-----|
| 编程语言 | Kotlin 2.2.0 |
| 编译目标 | Java 21 |
| 核心依赖 | Cobblemon 1.7.1+ |
| 构建工具 | Gradle + Fabric Loom |

## 🎯 功能详解

### 钓竿配置系统

支持为 Cobblemon 的四种钓竿配置不同的宝可梦奖池：

| 钓竿 | 配置文件 | 说明 |
|:----:|:--------:|:-----|
| Poke Rod | `poke_rod.yml` | 基础钓竿 |
| Great Rod | `great_rod.yml` | 高级钓竿 |
| Ultra Rod | `ultra_rod.yml` | 超级钓竿 |
| Master Rod | `master_rod.yml` | 大师钓竿 |

### 神兽保护机制

| 宝可梦类型 | 玩家掉线/逃跑 | 保护期结束 |
|:----------:|:------------:|:----------:|
| 普通宝可梦 | 立即消失 | - |
| 神兽宝可梦 | 继续存在 | 自动消失 |

### 全息显示

- 钓鱼中：全息文本跟随玩家移动
- 钓到后：显示宝可梦名称、等级、闪光标识

## 🌐 国际化支持

默认提供中英文语言文件：

- `zh.yml` - 简体中文
- `en.yml` - English

可在 `plugins/TangCobblemonFish/languages/` 目录下自定义语言文件。

## 🤝 API 使用

```kotlin
val api = Main.instance.api

// 检查玩家是否正在钓鱼
if (api.isFishing(player)) {
    // ...
}

// 获取当前全息显示文本
val text = api.getHologramText(player)

// 注册自定义钓竿
api.registerFishingRod("custom_rod", config)
```

## 📜 开源协议

本项目采用 [MIT License](LICENSE) 开源协议。

## 👤 作者

**TangCobblemon**

---

*Made with ❤️ for Cobblemon Players*
