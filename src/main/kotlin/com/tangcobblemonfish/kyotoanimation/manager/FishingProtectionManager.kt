package com.tangcobblemonfish.kyotoanimation.manager

import com.tangcobblemonfish.kyotoanimation.Main
import org.bukkit.ChatColor
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.EntityTargetEvent
import org.bukkit.event.player.PlayerInteractEntityEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class FishingProtectionManager(private val plugin: Main) : Listener {
    
    private val protectedPlayers: ConcurrentHashMap<UUID, Boolean> = ConcurrentHashMap()
    
    fun register() {
        plugin.server.pluginManager.registerEvents(this, plugin)
        plugin.logInfo("钓鱼保护管理器已注册")
    }
    
    fun cleanup() {
        protectedPlayers.clear()
    }
    
    fun isProtected(player: Player): Boolean {
        if (!plugin.configManager.isFishingProtectionEnabled()) {
            return false
        }
        return protectedPlayers.containsKey(player.uniqueId)
    }
    
    fun isProtected(playerId: UUID): Boolean {
        if (!plugin.configManager.isFishingProtectionEnabled()) {
            return false
        }
        return protectedPlayers.containsKey(playerId)
    }
    
    fun startProtection(player: Player) {
        if (!plugin.configManager.isFishingProtectionEnabled()) {
            return
        }
        
        protectedPlayers[player.uniqueId] = true
        
        val startMessage = plugin.configManager.getFishingProtectionStartMessage()
        if (startMessage.isNotEmpty()) {
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', startMessage))
        }
        
        plugin.debug("已为玩家 ${player.name} 启动钓鱼保护")
    }
    
    fun endProtection(player: Player) {
        if (protectedPlayers.remove(player.uniqueId) != null) {
            val endMessage = plugin.configManager.getFishingProtectionEndMessage()
            if (endMessage.isNotEmpty()) {
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', endMessage))
            }
            plugin.debug("已为玩家 ${player.name} 结束钓鱼保护")
        }
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    fun onPlayerDamage(event: EntityDamageEvent) {
        val player = event.entity as? Player ?: return
        
        if (isProtected(player)) {
            event.isCancelled = true
            plugin.debug("已取消对玩家 ${player.name} 的伤害，钓鱼保护中")
        }
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    fun onPlayerInteractEntity(event: PlayerInteractEntityEvent) {
        val target = event.rightClicked as? Player ?: return
        
        if (isProtected(target)) {
            event.isCancelled = true
            plugin.debug("已取消对玩家 ${target.name} 的实体交互，钓鱼保护中")
        }
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    fun onPlayerInteractBlock(event: PlayerInteractEvent) {
        if (!isProtected(event.player)) return
        
        if (event.clickedBlock != null) {
            event.isCancelled = true
            plugin.debug("已取消玩家 ${event.player.name} 的方块交互，钓鱼保护中")
        }
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    fun onEntityTarget(event: EntityTargetEvent) {
        val target = event.target as? Player ?: return
        
        if (isProtected(target)) {
            event.isCancelled = true
            plugin.debug("已阻止实体瞄准玩家 ${target.name}，钓鱼保护中")
        }
    }
    
    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        protectedPlayers.remove(event.player.uniqueId)
    }
}
