package com.tangcobblemonfish.kyotoanimation.api

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.cobblemon.mod.common.pokemon.Pokemon
import com.cobblemon.mod.common.pokemon.Species
import com.tangcobblemonfish.kyotoanimation.Main
import com.tangcobblemonfish.kyotoanimation.config.FishingRodConfig
import com.tangcobblemonfish.kyotoanimation.util.RandomUtils
import net.minecraft.util.Identifier
import org.bukkit.entity.Player
import java.util.UUID

class FishAPI(private val plugin: Main) {
    
    private val registeredRods: MutableMap<String, FishingRodConfig> = mutableMapOf()
    
    init {
        loadDefaultConfigs()
    }
    
    private fun loadDefaultConfigs() {
        val configs = plugin.configManager.getFishingConfigs()
        registeredRods.putAll(configs)
        plugin.logInfo("已加载 ${configs.size} 个钓鱼竿配置")
    }
    
    fun registerFishingRod(rodId: String, config: FishingRodConfig) {
        require(rodId.isNotBlank()) { "钓竿ID不能为空" }
        require(config.pokemonList.isNotEmpty()) { "宝可梦列表不能为空" }
        
        registeredRods[rodId] = config
        plugin.debug("注册钓鱼竿: $rodId -> ${config.name}")
    }
    
    fun unregisterFishingRod(rodId: String): FishingRodConfig? {
        return registeredRods.remove(rodId)
    }
    
    fun getFishingConfig(rodId: String): FishingRodConfig? {
        return registeredRods[rodId]
    }
    
    fun getAllFishingConfigs(): Map<String, FishingRodConfig> {
        return registeredRods.toMap()
    }
    
    fun isRodRegistered(rodId: String): Boolean {
        return registeredRods.containsKey(rodId)
    }
    
    fun isShiny(chance: Double): Boolean {
        require(chance >= 0) { "闪光概率不能为负数" }
        return RandomUtils.isShiny(chance)
    }
    
    fun getRandomLevel(min: Int, max: Int): Int {
        require(min >= 1) { "最小等级不能小于 1" }
        require(max <= 100) { "最大等级不能大于 100" }
        require(min <= max) { "最小等级不能大于最大等级" }
        return RandomUtils.getRandomLevel(min, max)
    }
    
    fun getRandomPokemon(pokemonList: Map<String, Int>): Species? {
        if (pokemonList.isEmpty()) return null
        
        val pokemonName = RandomUtils.getWeightedRandomElement(pokemonList) ?: return null
        return try {
            PokemonSpecies.getByIdentifier(Identifier.of("cobblemon", pokemonName))
        } catch (e: Exception) {
            plugin.logError("无效的宝可梦名称: $pokemonName")
            null
        }
    }
    
    fun createPokemon(species: Species, level: Int, shiny: Boolean): Pokemon {
        require(level in 1..100) { "等级必须在 1-100 之间" }
        
        val pokemon = Pokemon()
        pokemon.species = species
        pokemon.level = level
        pokemon.shiny = shiny
        return pokemon
    }
    
    fun reloadConfigs() {
        registeredRods.clear()
        loadDefaultConfigs()
    }
    
    fun getRegisteredRodCount(): Int {
        return registeredRods.size
    }
    
    fun isFishing(player: Player): Boolean {
        return plugin.fishingProtectionManager.isProtected(player)
    }
    
    fun isFishing(playerId: UUID): Boolean {
        return plugin.fishingProtectionManager.isProtected(playerId)
    }
    
    fun getHologramText(player: Player): List<String> {
        return plugin.hologramManager.getHologramText(player)
    }
    
    fun getHologramText(playerId: UUID): List<String> {
        return plugin.hologramManager.getHologramText(playerId)
    }
    
    fun hasActiveHologram(player: Player): Boolean {
        return plugin.hologramManager.hasActiveHologram(player)
    }
}
