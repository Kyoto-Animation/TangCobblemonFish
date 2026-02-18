package com.tangcobblemonfish.kyotoanimation.listener

import com.cobblemon.mod.common.api.events.CobblemonEvents
import com.cobblemon.mod.common.api.events.fishing.BobberSpawnPokemonEvent
import com.cobblemon.mod.common.api.events.fishing.PokerodCastEvent
import com.cobblemon.mod.common.api.events.fishing.PokerodReelEvent
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies
import com.tangcobblemonfish.kyotoanimation.Main
import com.tangcobblemonfish.kyotoanimation.config.FishingRodConfig
import com.tangcobblemonfish.kyotoanimation.util.RandomUtils
import net.minecraft.util.Identifier
import net.minecraft.item.ItemStack
import net.minecraft.text.Text
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class FishingListener(private val plugin: Main) {
    
    private val fishingPlayers: ConcurrentHashMap<UUID, Boolean> = ConcurrentHashMap()
    
    fun register() {
        CobblemonEvents.POKEROD_CAST_PRE.subscribe { event ->
            onPokerodCastPre(event)
        }
        
        CobblemonEvents.POKEROD_CAST_POST.subscribe { event ->
            onPokerodCastPost(event)
        }
        
        CobblemonEvents.BOBBER_SPAWN_POKEMON_MODIFY.subscribe { event ->
            onBobberSpawnPokemonModify(event)
        }
        
        CobblemonEvents.BOBBER_SPAWN_POKEMON_POST.subscribe { event ->
            onBobberSpawnPokemonPost(event)
        }
        
        CobblemonEvents.POKEROD_REEL.subscribe { event ->
            onPokerodReel(event)
        }
        
        plugin.logInfo("已注册钓鱼事件监听器")
    }
    
    private fun onPokerodCastPre(event: PokerodCastEvent.Pre): Boolean {
        val mcPlayer = event.bobber.owner as? net.minecraft.entity.player.PlayerEntity ?: return false
        val player = Bukkit.getPlayer(mcPlayer.uuid) ?: return false
        
        if (plugin.pvpProtectionManager.isInPvpCooldown(mcPlayer)) {
            plugin.pvpProtectionManager.sendCooldownMessage(mcPlayer)
            event.cancel()
            return true
        }
        
        return false
    }
    
    private fun onPokerodCastPost(event: PokerodCastEvent.Post) {
        val mcPlayer = event.bobber.owner as? net.minecraft.entity.player.PlayerEntity ?: return
        val player = Bukkit.getPlayer(mcPlayer.uuid) ?: return
        
        fishingPlayers[mcPlayer.uuid] = true
        
        plugin.hologramManager.showFishingHologram(player)
        
        plugin.fishingProtectionManager.startProtection(player)
        
        plugin.debug("玩家 ${player.name} 开始钓鱼，已激活保护和全息显示")
    }
    
    private fun onBobberSpawnPokemonModify(event: BobberSpawnPokemonEvent.Modify) {
        try {
            val rodStack = event.rod
            
            val rodConfig = getRodConfig(rodStack)
            
            if (rodConfig == null) {
                plugin.debug("未找到钓竿配置，使用默认行为")
                return
            }
            
            val pokemonList = rodConfig.pokemonList
            if (pokemonList.isEmpty()) {
                plugin.logWarn("钓竿 ${rodConfig.name} 的宝可梦列表为空，使用默认行为")
                return
            }
            
            val randomPokemonName = RandomUtils.getWeightedRandomElement(pokemonList)
            if (randomPokemonName == null) {
                plugin.logWarn("钓竿 ${rodConfig.name} 权重计算失败，使用默认行为")
                return
            }
            
            val identifier = try {
                Identifier.of("cobblemon", randomPokemonName)
            } catch (e: Exception) {
                plugin.logError("无效的宝可梦名称: $randomPokemonName")
                return
            }
            
            val pokemonSpecies = PokemonSpecies.getByIdentifier(identifier)
            
            if (pokemonSpecies == null) {
                plugin.logError("找不到宝可梦: $randomPokemonName")
                return
            }
            
            val level = RandomUtils.getRandomLevel(rodConfig.minLevel, rodConfig.maxLevel)
            val shiny = RandomUtils.isShiny(rodConfig.shinyChance)
            
            val pokemon = event.pokemon.pokemon
            pokemon.species = pokemonSpecies
            pokemon.level = level
            pokemon.shiny = shiny
            
            val weight = rodConfig.getPokemonWeight(randomPokemonName)
            val totalWeight = rodConfig.getTotalWeight()
            val chance = (weight.toDouble() / totalWeight * 100)
            
            plugin.debug("钓到: ${pokemonSpecies.name}, 权重: $weight/$totalWeight (${String.format("%.2f", chance)}%), 等级: $level, 闪光: $shiny")
            
        } catch (e: Exception) {
            plugin.logError("处理钓鱼事件时发生错误: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun onBobberSpawnPokemonPost(event: BobberSpawnPokemonEvent.Post) {
        try {
            val mcPlayer = event.bobber.owner as? net.minecraft.entity.player.PlayerEntity ?: return
            val player = Bukkit.getPlayer(mcPlayer.uuid) ?: return
            val pokemon = event.pokemon.pokemon
            val pokemonName = pokemon.species.name.lowercase()
            val playerId = player.uniqueId
            
            if (plugin.legendaryProtectionManager.isLegendary(pokemonName)) {
                plugin.legendaryProtectionManager.startLegendaryProtection(
                    player,
                    event.pokemon,
                    pokemon.species.name
                )
            } else {
                plugin.normalPokemonManager.registerPokemon(playerId, event.pokemon)
            }
            
            plugin.hologramManager.showResultHologram(
                player, 
                pokemon.species.name, 
                pokemon.level, 
                pokemon.shiny
            )
            
            val message = if (pokemon.shiny) {
                plugin.languageConfig.getMessage("fishing_shiny", 
                    "pokemon" to pokemon.species.name,
                    "level" to pokemon.level.toString()
                )
            } else {
                plugin.languageConfig.getMessage("fishing_success",
                    "pokemon" to pokemon.species.name,
                    "level" to pokemon.level.toString()
                )
            }
            
            mcPlayer.sendMessage(Text.literal(ChatColor.translateAlternateColorCodes('&', message)))
            
        } catch (e: Exception) {
            plugin.logError("发送钓鱼消息时发生错误: ${e.message}")
        }
    }
    
    private fun onPokerodReel(event: PokerodReelEvent) {
        val mcPlayer = event.player
        val player = Bukkit.getPlayer(mcPlayer.uuid) ?: return
        
        fishingPlayers.remove(mcPlayer.uuid)
        
        plugin.hologramManager.removeHologram(player)
        
        plugin.fishingProtectionManager.endProtection(player)
        
        plugin.debug("玩家 ${player.name} 收竿，已移除保护和全息显示")
    }
    
    private fun getRodConfig(rodStack: ItemStack): FishingRodConfig? {
        val itemId = rodStack.item.toString()
        
        plugin.debug("检测钓竿物品ID: $itemId")
        
        val api = plugin.api
        val allConfigs = api.getAllFishingConfigs()
        
        for ((rodId, config) in allConfigs) {
            if (itemId.contains(rodId, ignoreCase = true)) {
                plugin.debug("匹配成功（包含匹配）: $itemId -> $rodId")
                return config
            }
            
            if (itemId == "cobblemon:$rodId") {
                plugin.debug("匹配成功（精确匹配）: $itemId -> $rodId")
                return config
            }
        }
        
        plugin.debug("未匹配到钓竿配置: $itemId")
        return null
    }
}
