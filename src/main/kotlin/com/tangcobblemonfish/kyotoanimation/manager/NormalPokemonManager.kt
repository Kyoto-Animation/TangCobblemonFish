package com.tangcobblemonfish.kyotoanimation.manager

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.tangcobblemonfish.kyotoanimation.Main
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class NormalPokemonManager(private val plugin: Main) : Listener {
    
    private val playerPokemonMap: ConcurrentHashMap<UUID, PokemonEntity> = ConcurrentHashMap()
    
    fun register() {
        plugin.server.pluginManager.registerEvents(this, plugin)
        plugin.logInfo("普通宝可梦管理器已注册")
    }
    
    fun cleanup() {
        playerPokemonMap.values.forEach { entity ->
            try {
                if (entity.isAlive) {
                    entity.discard()
                }
            } catch (e: Exception) {
                plugin.logError("清理普通宝可梦时发生错误: ${e.message}")
            }
        }
        playerPokemonMap.clear()
    }
    
    fun registerPokemon(playerId: UUID, pokemonEntity: PokemonEntity) {
        playerPokemonMap[playerId] = pokemonEntity
        plugin.debug("注册玩家 $playerId 的普通宝可梦")
    }
    
    fun unregisterPokemon(playerId: UUID) {
        playerPokemonMap.remove(playerId)
    }
    
    fun hasPokemon(playerId: UUID): Boolean {
        return playerPokemonMap.containsKey(playerId)
    }
    
    fun removePokemon(playerId: UUID) {
        val entity = playerPokemonMap.remove(playerId)
        if (entity != null) {
            try {
                if (entity.isAlive) {
                    entity.discard()
                    plugin.debug("玩家 $playerId 的普通宝可梦已消失")
                }
            } catch (e: Exception) {
                plugin.logError("移除普通宝可梦时发生错误: ${e.message}")
            }
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    fun onPlayerQuit(event: PlayerQuitEvent) {
        val playerId = event.player.uniqueId
        removePokemon(playerId)
        plugin.logInfo("玩家 ${event.player.name} 掉线，普通宝可梦已消失")
    }
}
