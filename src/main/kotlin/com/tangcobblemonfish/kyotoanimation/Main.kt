package com.tangcobblemonfish.kyotoanimation

import com.tangcobblemonfish.kyotoanimation.api.FishAPI
import com.tangcobblemonfish.kyotoanimation.command.TangFishCommand
import com.tangcobblemonfish.kyotoanimation.config.ConfigManager
import com.tangcobblemonfish.kyotoanimation.lang.LanguageConfig
import com.tangcobblemonfish.kyotoanimation.listener.FishingListener
import com.tangcobblemonfish.kyotoanimation.manager.FishingProtectionManager
import com.tangcobblemonfish.kyotoanimation.manager.HologramManager
import com.tangcobblemonfish.kyotoanimation.manager.LegendaryProtectionManager
import com.tangcobblemonfish.kyotoanimation.manager.NormalPokemonManager
import com.tangcobblemonfish.kyotoanimation.manager.PvpProtectionManager
import org.bukkit.plugin.java.JavaPlugin

class Main : JavaPlugin() {
    
    companion object {
        lateinit var instance: Main
            private set
    }
    
    lateinit var configManager: ConfigManager
        private set
    
    lateinit var languageConfig: LanguageConfig
        private set
    
    lateinit var api: FishAPI
        private set
    
    lateinit var pvpProtectionManager: PvpProtectionManager
        private set
    
    lateinit var hologramManager: HologramManager
        private set
    
    lateinit var fishingProtectionManager: FishingProtectionManager
        private set
    
    lateinit var legendaryProtectionManager: LegendaryProtectionManager
        private set
    
    lateinit var normalPokemonManager: NormalPokemonManager
        private set
    
    private var fishingListener: FishingListener? = null
    
    override fun onEnable() {
        instance = this
        
        logger.info("TangCobblemonFish 正在启动...")
        
        if (!checkCobblemonLoaded()) {
            logger.severe("未检测到 Cobblemon 模组！请确保 Cobblemon 已正确安装。")
            server.pluginManager.disablePlugin(this)
            return
        }
        
        configManager = ConfigManager(this)
        configManager.load()
        
        languageConfig = LanguageConfig(this)
        languageConfig.load()
        
        api = FishAPI(this)
        
        pvpProtectionManager = PvpProtectionManager(this)
        pvpProtectionManager.register()
        
        hologramManager = HologramManager(this)
        
        fishingProtectionManager = FishingProtectionManager(this)
        fishingProtectionManager.register()
        
        legendaryProtectionManager = LegendaryProtectionManager(this)
        legendaryProtectionManager.register()
        
        normalPokemonManager = NormalPokemonManager(this)
        normalPokemonManager.register()
        
        fishingListener = FishingListener(this)
        fishingListener?.register()
        
        getCommand("tangfish")?.setExecutor(TangFishCommand(this))
        getCommand("tangfish")?.tabCompleter = TangFishCommand(this)
        
        logger.info("TangCobblemonFish 已成功启动!")
    }
    
    private fun checkCobblemonLoaded(): Boolean {
        return try {
            Class.forName("com.cobblemon.mod.common.Cobblemon")
            true
        } catch (e: ClassNotFoundException) {
            false
        }
    }
    
    override fun onDisable() {
        logger.info("TangCobblemonFish 正在关闭...")
        
        normalPokemonManager.cleanup()
        legendaryProtectionManager.cleanup()
        hologramManager.cleanup()
        fishingProtectionManager.cleanup()
        pvpProtectionManager.cleanup()
        
        configManager.save()
        
        logger.info("TangCobblemonFish 已关闭!")
    }
    
    fun logInfo(message: String) {
        logger.info(message)
    }
    
    fun logWarn(message: String) {
        logger.warning(message)
    }
    
    fun logError(message: String) {
        logger.severe(message)
    }
    
    fun debug(message: String) {
        if (configManager.getDebugMode()) {
            logger.info("[DEBUG] $message")
        }
    }
}
