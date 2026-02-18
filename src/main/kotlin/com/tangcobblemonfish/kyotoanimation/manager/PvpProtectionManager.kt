package com.tangcobblemonfish.kyotoanimation.manager

import com.tangcobblemonfish.kyotoanimation.Main
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.text.Text
import org.bukkit.ChatColor
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class PvpProtectionManager(private val plugin: Main) : Listener {
    
    private val pvpCooldowns: ConcurrentHashMap<UUID, Long> = ConcurrentHashMap()
    
    fun register() {
        plugin.server.pluginManager.registerEvents(this, plugin)
        plugin.logInfo("PVP 保护管理器已注册")
    }
    
    fun cleanup() {
        pvpCooldowns.clear()
    }
    
    fun isInPvpCooldown(player: PlayerEntity): Boolean {
        if (!plugin.configManager.isPvpProtectionEnabled()) {
            return false
        }
        
        val lastPvpTime = pvpCooldowns[player.uuid] ?: return false
        val cooldownMs = plugin.configManager.getPvpCooldown() * 1000L
        val elapsed = System.currentTimeMillis() - lastPvpTime
        
        return elapsed < cooldownMs
    }
    
    fun getRemainingCooldown(player: PlayerEntity): Int {
        val lastPvpTime = pvpCooldowns[player.uuid] ?: return 0
        val cooldownMs = plugin.configManager.getPvpCooldown() * 1000L
        val elapsed = System.currentTimeMillis() - lastPvpTime
        val remaining = ((cooldownMs - elapsed) / 1000).toInt()
        
        return remaining.coerceAtLeast(0)
    }
    
    fun sendCooldownMessage(player: PlayerEntity) {
        val remaining = getRemainingCooldown(player)
        val message = plugin.configManager.getPvpCooldownMessage()
            .replace("%time%", remaining.toString())
        
        player.sendMessage(Text.literal(ChatColor.translateAlternateColorCodes('&', message)))
    }
    
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlayerDamage(event: EntityDamageByEntityEvent) {
        val damager = event.damager as? org.bukkit.entity.Player ?: return
        val victim = event.entity as? org.bukkit.entity.Player ?: return
        
        pvpCooldowns[damager.uniqueId] = System.currentTimeMillis()
        pvpCooldowns[victim.uniqueId] = System.currentTimeMillis()
    }
    
    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        pvpCooldowns.remove(event.player.uniqueId)
    }
}
