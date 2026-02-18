package com.tangcobblemonfish.kyotoanimation.config

import com.tangcobblemonfish.kyotoanimation.Main
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File

class ConfigManager(private val plugin: Main) {
    
    private var mainConfig = plugin.config
    
    fun load() {
        plugin.saveDefaultConfig()
        plugin.reloadConfig()
        mainConfig = plugin.config
        
        validateMainConfig()
        loadFishingRods()
        
        plugin.logInfo("配置文件已加载")
    }
    
    private fun loadFishingRods() {
        val rodsFolder = File(plugin.dataFolder, "fishing-rods")
        if (!rodsFolder.exists()) {
            rodsFolder.mkdirs()
            saveDefaultRods()
        }
        
        val rodFiles = rodsFolder.listFiles { file -> file.extension == "yml" }
        rodFiles?.forEach { rodFile ->
            val rodName = rodFile.nameWithoutExtension
            plugin.debug("加载钓竿配置: $rodName")
        }
    }
    
    private fun saveDefaultRods() {
        val defaultRods = listOf("poke_rod", "great_rod", "ultra_rod", "master_rod")
        defaultRods.forEach { rodName ->
            val resourcePath = "fishing-rods/$rodName.yml"
            plugin.saveResource(resourcePath, false)
        }
    }
    
    private fun validateMainConfig() {
        if (!mainConfig.contains("debug")) {
            plugin.logWarn("配置缺少 'debug' 字段，使用默认值: false")
        } else {
            val debugValue = mainConfig.get("debug")
            if (debugValue !is Boolean) {
                plugin.logWarn("配置字段 'debug' 类型错误（应为 Boolean），使用默认值: false")
            }
        }
        
        if (!mainConfig.contains("language")) {
            plugin.logWarn("配置缺少 'language' 字段，使用默认值: zh")
        } else {
            val languageValue = mainConfig.getString("language")
            if (languageValue.isNullOrBlank()) {
                plugin.logWarn("配置字段 'language' 为空，使用默认值: zh")
            }
        }
        
        if (mainConfig.contains("auto-save-interval")) {
            val interval = mainConfig.getInt("auto-save-interval", 5)
            if (interval < 0) {
                plugin.logWarn("配置字段 'auto-save-interval' 不能为负数，使用默认值: 5")
            }
        }
    }
    
    private fun validateFishingRodConfig(config: YamlConfiguration, fileName: String): Boolean {
        var isValid = true
        
        if (!config.contains("name")) {
            plugin.logWarn("钓竿配置 '$fileName' 缺少 'name' 字段")
            isValid = false
        }
        
        if (!config.contains("min-level")) {
            plugin.logWarn("钓竿配置 '$fileName' 缺少 'min-level' 字段")
            isValid = false
        } else {
            val minLevel = config.getInt("min-level")
            if (minLevel < 1) {
                plugin.logWarn("钓竿配置 '$fileName' 的 'min-level' 不能小于 1")
                isValid = false
            }
        }
        
        if (!config.contains("max-level")) {
            plugin.logWarn("钓竿配置 '$fileName' 缺少 'max-level' 字段")
            isValid = false
        } else {
            val maxLevel = config.getInt("max-level")
            val minLevel = config.getInt("min-level")
            if (maxLevel < minLevel) {
                plugin.logWarn("钓竿配置 '$fileName' 的 'max-level' 不能小于 'min-level'")
                isValid = false
            }
            if (maxLevel > 100) {
                plugin.logWarn("钓竿配置 '$fileName' 的 'max-level' 不能大于 100")
                isValid = false
            }
        }
        
        if (config.contains("shiny-chance")) {
            val shinyChance = config.getDouble("shiny-chance")
            if (shinyChance < 0 || shinyChance > 100) {
                plugin.logWarn("钓竿配置 '$fileName' 的 'shiny-chance' 应在 0-100 之间")
                isValid = false
            }
        }
        
        if (!config.contains("pokemon-list")) {
            plugin.logWarn("钓竿配置 '$fileName' 缺少 'pokemon-list' 字段")
            isValid = false
        } else {
            val pokemonSection = config.getConfigurationSection("pokemon-list")
            if (pokemonSection == null || pokemonSection.getKeys(false).isEmpty()) {
                plugin.logWarn("钓竿配置 '$fileName' 的 'pokemon-list' 为空")
                isValid = false
            } else {
                for (pokemonName in pokemonSection.getKeys(false)) {
                    val weight = pokemonSection.getInt(pokemonName, -1)
                    if (weight <= 0) {
                        plugin.logWarn("钓竿配置 '$fileName' 中 '$pokemonName' 的权重无效（应为正整数）")
                        isValid = false
                    }
                }
            }
        }
        
        return isValid
    }
    
    fun save() {
        plugin.saveConfig()
        plugin.logInfo("配置文件已保存")
    }
    
    fun reload() {
        load()
    }
    
    fun getDebugMode(): Boolean {
        return mainConfig.getBoolean("debug", false)
    }
    
    fun getLanguage(): String {
        return mainConfig.getString("language", "zh") ?: "zh"
    }
    
    fun getAutoSaveInterval(): Int {
        return mainConfig.getInt("auto-save-interval", 5)
    }
    
    fun getFishingConfigs(): Map<String, FishingRodConfig> {
        val configs = mutableMapOf<String, FishingRodConfig>()
        val rodsFolder = File(plugin.dataFolder, "fishing-rods")
        
        if (!rodsFolder.exists()) return configs
        
        val rodFiles = rodsFolder.listFiles { file -> file.extension == "yml" }
        rodFiles?.forEach { rodFile ->
            val rodName = rodFile.nameWithoutExtension
            val config = loadFishingRodConfig(rodFile)
            if (config != null) {
                configs[rodName] = config
            }
        }
        
        return configs
    }
    
    fun getFishingConfig(rodName: String): FishingRodConfig? {
        val rodFile = File(plugin.dataFolder, "fishing-rods/$rodName.yml")
        if (!rodFile.exists()) return null
        return loadFishingRodConfig(rodFile)
    }
    
    private fun loadFishingRodConfig(file: File): FishingRodConfig? {
        return try {
            val config = YamlConfiguration.loadConfiguration(file)
            
            if (!validateFishingRodConfig(config, file.name)) {
                plugin.logError("钓竿配置验证失败: ${file.name}")
            }
            
            val pokemonList = mutableMapOf<String, Int>()
            val pokemonSection = config.getConfigurationSection("pokemon-list")
            
            if (pokemonSection != null) {
                for (pokemonName in pokemonSection.getKeys(false)) {
                    val weight = pokemonSection.getInt(pokemonName, 1)
                    if (weight > 0) {
                        pokemonList[pokemonName] = weight
                    }
                }
            }
            
            FishingRodConfig(
                name = config.getString("name", file.nameWithoutExtension) ?: file.nameWithoutExtension,
                minLevel = config.getInt("min-level", 1).coerceIn(1, 100),
                maxLevel = config.getInt("max-level", 100).coerceIn(1, 100),
                shinyChance = config.getDouble("shiny-chance", 1.0).coerceIn(0.0, 100.0),
                pokemonList = pokemonList
            )
        } catch (e: Exception) {
            plugin.logError("加载钓竿配置失败: ${file.name} - ${e.message}")
            null
        }
    }
    
    fun isPvpProtectionEnabled(): Boolean {
        return mainConfig.getBoolean("pvp-protection.enabled", true)
    }
    
    fun getPvpCooldown(): Int {
        return mainConfig.getInt("pvp-protection.cooldown", 30)
    }
    
    fun getPvpCooldownMessage(): String {
        return mainConfig.getString("pvp-protection.message", "&c你正处于 PVP 冷却中，还需等待 %time% 秒才能钓鱼！") ?: ""
    }
    
    fun isHologramEnabled(): Boolean {
        return mainConfig.getBoolean("hologram.enabled", true)
    }
    
    fun getHologramDuration(): Int {
        return mainConfig.getInt("hologram.duration", 60)
    }
    
    fun getHologramFishingText(): List<String> {
        return mainConfig.getStringList("hologram.fishing-text").ifEmpty {
            listOf("&b&l钓鱼中...", "&7请耐心等待...")
        }
    }
    
    fun getHologramLines(): List<String> {
        return mainConfig.getStringList("hologram.lines").ifEmpty {
            listOf("&6&l钓到了！", "&e%pokemon% &7Lv.%level%", "%shiny%")
        }
    }
    
    fun getHologramShinyText(): String {
        return mainConfig.getString("hologram.shiny-text", "&b&l★ 闪光 ★") ?: ""
    }
    
    fun getHologramNormalText(): String {
        return mainConfig.getString("hologram.normal-text", "") ?: ""
    }
    
    fun getHologramOffsetY(): Double {
        return mainConfig.getDouble("hologram.offset-y", 2.5)
    }
    
    fun isFishingProtectionEnabled(): Boolean {
        return mainConfig.getBoolean("fishing-protection.enabled", true)
    }
    
    fun getFishingProtectionStartMessage(): String {
        return mainConfig.getString("fishing-protection.start-message", "&a钓鱼保护已激活！") ?: ""
    }
    
    fun getFishingProtectionEndMessage(): String {
        return mainConfig.getString("fishing-protection.end-message", "&7钓鱼保护已结束。") ?: ""
    }
    
    fun isLegendaryProtectionEnabled(): Boolean {
        return mainConfig.getBoolean("legendary-protection.enabled", true)
    }
    
    fun getLegendaryProtectionDuration(): Int {
        return mainConfig.getInt("legendary-protection.duration", 120)
    }
    
    fun getLegendaryPokemonList(): List<String> {
        return mainConfig.getStringList("legendary-protection.pokemon-list").ifEmpty {
            listOf(
                "articuno", "zapdos", "moltres", "mewtwo", "mew",
                "raikou", "entei", "suicune", "lugia", "ho-oh", "celebi",
                "regirock", "regice", "registeel", "latias", "latios", "kyogre", "groudon", "rayquaza", "jirachi", "deoxys",
                "uxie", "mesprit", "azelf", "dialga", "palkia", "heatran", "regigigas", "giratina", "cresselia", "darkrai", "shaymin", "arceus",
                "victini", "cobalion", "terrakion", "virizion", "tornadus", "thundurus", "reshiram", "zekrom", "landorus", "kyurem", "keldeo", "meloetta", "genesect",
                "xerneas", "yveltal", "zygarde", "diancie", "hoopa", "volcanion",
                "tapu_koko", "tapu_lele", "tapu_bulu", "tapu_fini", "cosmog", "cosmoem", "solgaleo", "lunala", "nihilego", "buzzwole", "pheromosa", "xurkitree", "celesteela", "kartana", "guzzlord", "necrozma", "magearna", "marshadow", "poipole", "naganadel", "stakataka", "blacephalon", "zeraora", "meltan", "melmetal",
                "zacian", "zamazenta", "eternatus", "kubfu", "urshifu", "zarude", "regieleki", "regidrago", "glastrier", "spectrier", "calyrex", "enamorus"
            )
        }
    }
    
    fun getLegendaryProtectionStartMessage(): String {
        return mainConfig.getString("legendary-protection.start-message", "&6&l★ 神兽降临 ★ &e%pokemon% &f你有 &c%time%秒 &f时间捕获！") ?: ""
    }
    
    fun getLegendaryProtectionExpireMessage(): String {
        return mainConfig.getString("legendary-protection.expire-message", "&c神兽 %pokemon% 已消失...") ?: ""
    }
}

data class FishingRodConfig(
    val name: String,
    val minLevel: Int,
    val maxLevel: Int,
    val shinyChance: Double,
    val pokemonList: Map<String, Int>
) {
    fun getCatchablePokemon(): Set<String> {
        return pokemonList.keys
    }
    
    fun getPokemonWeight(pokemonName: String): Int {
        return pokemonList[pokemonName] ?: 0
    }
    
    fun getTotalWeight(): Int {
        return pokemonList.values.sum()
    }
    
    fun isValidLevel(level: Int): Boolean {
        return level in minLevel..maxLevel
    }
    
    fun getPokemonChance(pokemonName: String): Double {
        val total = getTotalWeight()
        if (total <= 0) return 0.0
        val weight = getPokemonWeight(pokemonName)
        return weight.toDouble() / total
    }
}
