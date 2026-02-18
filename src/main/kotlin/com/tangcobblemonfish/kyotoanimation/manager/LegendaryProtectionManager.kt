package com.tangcobblemonfish.kyotoanimation.manager

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity
import com.tangcobblemonfish.kyotoanimation.Main
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.scheduler.BukkitTask
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class LegendaryProtectionManager(private val plugin: Main) : Listener {
    
    private val protectedPokemon: ConcurrentHashMap<UUID, ProtectedPokemon> = ConcurrentHashMap()
    private val protectionTasks: ConcurrentHashMap<UUID, BukkitTask> = ConcurrentHashMap()
    private val playerPokemonMap: ConcurrentHashMap<UUID, UUID> = ConcurrentHashMap()
    
    data class ProtectedPokemon(
        val entityId: UUID,
        val pokemonEntity: PokemonEntity,
        val playerId: UUID,
        val playerName: String,
        val pokemonName: String,
        val startTime: Long,
        val durationSeconds: Int
    )
    
    fun register() {
        plugin.server.pluginManager.registerEvents(this, plugin)
        plugin.logInfo("神兽保护管理器已注册")
    }
    
    fun cleanup() {
        protectionTasks.values.forEach { it.cancel() }
        protectionTasks.clear()
        
        protectedPokemon.values.forEach { protected ->
            try {
                if (protected.pokemonEntity.isAlive) {
                    protected.pokemonEntity.discard()
                }
            } catch (e: Exception) {
                plugin.logError("清理神兽时发生错误: ${e.message}")
            }
        }
        
        protectedPokemon.clear()
        playerPokemonMap.clear()
    }
    
    fun isLegendary(pokemonName: String): Boolean {
        val legendaryList = plugin.configManager.getLegendaryPokemonList()
        return legendaryList.any { it.equals(pokemonName, ignoreCase = true) }
    }
    
    fun startLegendaryProtection(player: Player, pokemonEntity: PokemonEntity, pokemonName: String) {
        if (!plugin.configManager.isLegendaryProtectionEnabled()) {
            return
        }
        
        val entityId = pokemonEntity.uuid
        val playerId = player.uniqueId
        val duration = plugin.configManager.getLegendaryProtectionDuration()
        
        val existingId = playerPokemonMap[playerId]
        if (existingId != null) {
            removeProtection(existingId)
        }
        
        val protected = ProtectedPokemon(
            entityId = entityId,
            pokemonEntity = pokemonEntity,
            playerId = playerId,
            playerName = player.name,
            pokemonName = pokemonName,
            startTime = System.currentTimeMillis(),
            durationSeconds = duration
        )
        
        protectedPokemon[entityId] = protected
        playerPokemonMap[playerId] = entityId
        
        val message = plugin.configManager.getLegendaryProtectionStartMessage()
            .replace("%pokemon%", pokemonName)
            .replace("%time%", duration.toString())
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', message))
        
        plugin.logInfo("玩家 ${player.name} 钓到神兽 $pokemonName，开始 $duration 秒保护")
        
        startProtectionTimer(entityId, duration)
    }
    
    private fun startProtectionTimer(entityId: UUID, durationSeconds: Int) {
        val task = Bukkit.getScheduler().runTaskLater(plugin, Runnable {
            expireProtection(entityId)
        }, (durationSeconds * 20).toLong())
        
        protectionTasks[entityId] = task
    }
    
    private fun expireProtection(entityId: UUID) {
        val protected = protectedPokemon.remove(entityId) ?: return
        protectionTasks.remove(entityId)
        playerPokemonMap.remove(protected.playerId)
        
        try {
            if (protected.pokemonEntity.isAlive) {
                protected.pokemonEntity.discard()
                
                val player = Bukkit.getPlayer(protected.playerId)
                if (player != null && player.isOnline) {
                    val message = plugin.configManager.getLegendaryProtectionExpireMessage()
                        .replace("%pokemon%", protected.pokemonName)
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', message))
                }
                
                plugin.logInfo("神兽 ${protected.pokemonName} 保护期结束，已消失")
            }
        } catch (e: Exception) {
            plugin.logError("神兽保护期结束时发生错误: ${e.message}")
        }
    }
    
    fun removeProtection(entityId: UUID) {
        protectionTasks.remove(entityId)?.cancel()
        
        val protected = protectedPokemon.remove(entityId)
        if (protected != null) {
            playerPokemonMap.remove(protected.playerId)
            
            try {
                if (protected.pokemonEntity.isAlive) {
                    protected.pokemonEntity.discard()
                }
            } catch (e: Exception) {
                plugin.logError("移除神兽保护时发生错误: ${e.message}")
            }
        }
    }
    
    fun onPlayerCaughtPokemon(playerId: UUID) {
        val entityId = playerPokemonMap.remove(playerId) ?: return
        protectionTasks.remove(entityId)?.cancel()
        protectedPokemon.remove(entityId)
        
        plugin.debug("玩家成功捕获神兽，移除保护")
    }
    
    fun getRemainingTime(entityId: UUID): Int {
        val protected = protectedPokemon[entityId] ?: return 0
        val elapsed = (System.currentTimeMillis() - protected.startTime) / 1000
        return (protected.durationSeconds - elapsed).toInt().coerceAtLeast(0)
    }
    
    fun hasProtectedPokemon(playerId: UUID): Boolean {
        return playerPokemonMap.containsKey(playerId)
    }
    
    fun isProtectedLegendary(entityId: UUID): Boolean {
        return protectedPokemon.containsKey(entityId)
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    fun onPlayerQuit(event: PlayerQuitEvent) {
        val playerId = event.player.uniqueId
        val entityId = playerPokemonMap.remove(playerId) ?: return
        
        protectedPokemon[entityId]?.let { protected ->
            protectionTasks.remove(entityId)
            plugin.logInfo("玩家 ${protected.playerName} 掉线，神兽 ${protected.pokemonName} 继续存在直到保护期结束")
        }
    }
}
