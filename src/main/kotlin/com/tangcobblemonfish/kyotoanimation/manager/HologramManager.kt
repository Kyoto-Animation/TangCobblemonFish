package com.tangcobblemonfish.kyotoanimation.manager

import com.tangcobblemonfish.kyotoanimation.Main
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Location
import org.bukkit.entity.ArmorStand
import org.bukkit.entity.EntityType
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitTask
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class HologramManager(private val plugin: Main) {
    
    private val activeHolograms: ConcurrentHashMap<UUID, MutableList<ArmorStand>> = ConcurrentHashMap()
    private val hologramTasks: ConcurrentHashMap<UUID, BukkitTask> = ConcurrentHashMap()
    private val currentHologramText: ConcurrentHashMap<UUID, List<String>> = ConcurrentHashMap()
    private val followTasks: ConcurrentHashMap<UUID, BukkitTask> = ConcurrentHashMap()
    
    fun cleanup() {
        hologramTasks.values.forEach { it.cancel() }
        hologramTasks.clear()
        
        followTasks.values.forEach { it.cancel() }
        followTasks.clear()
        
        activeHolograms.values.flatten().forEach { stand ->
            if (stand.isValid) {
                stand.remove()
            }
        }
        activeHolograms.clear()
        currentHologramText.clear()
    }
    
    fun showFishingHologram(player: Player) {
        if (!plugin.configManager.isHologramEnabled()) {
            return
        }
        
        val fishingText = plugin.configManager.getHologramFishingText()
        if (fishingText.isEmpty()) return
        
        createHologram(player, fishingText)
        currentHologramText[player.uniqueId] = fishingText
        
        startFollowTask(player)
    }
    
    fun showResultHologram(player: Player, pokemonName: String, level: Int, isShiny: Boolean) {
        if (!plugin.configManager.isHologramEnabled()) {
            return
        }
        
        stopFollowTask(player.uniqueId)
        
        val lines = plugin.configManager.getHologramLines()
        if (lines.isEmpty()) return
        
        val processedLines = lines.map { line ->
            processPlaceholders(line, pokemonName, level, isShiny)
        }.filter { it.isNotBlank() }
        
        createHologram(player, processedLines)
        currentHologramText[player.uniqueId] = processedLines
        
        val duration = plugin.configManager.getHologramDuration()
        val task = Bukkit.getScheduler().runTaskLater(plugin, Runnable {
            removeHologram(player)
        }, duration.toLong())
        
        hologramTasks[player.uniqueId] = task
    }
    
    private fun startFollowTask(player: Player) {
        stopFollowTask(player.uniqueId)
        
        val task = Bukkit.getScheduler().runTaskTimer(plugin, Runnable {
            if (!player.isOnline) {
                stopFollowTask(player.uniqueId)
                return@Runnable
            }
            
            val stands = activeHolograms[player.uniqueId] ?: return@Runnable
            val baseLocation = player.location.clone().add(0.0, plugin.configManager.getHologramOffsetY(), 0.0)
            
            stands.forEachIndexed { index, stand ->
                if (stand.isValid) {
                    val standLocation = baseLocation.clone().add(0.0, (stands.size - index - 1) * 0.25, 0.0)
                    stand.teleport(standLocation)
                }
            }
        }, 1L, 1L)
        
        followTasks[player.uniqueId] = task
    }
    
    private fun stopFollowTask(playerId: UUID) {
        followTasks.remove(playerId)?.cancel()
    }
    
    private fun createHologram(player: Player, lines: List<String>) {
        removeHologram(player)
        
        if (lines.isEmpty()) return
        
        val location = player.location.clone().add(0.0, plugin.configManager.getHologramOffsetY(), 0.0)
        val stands = mutableListOf<ArmorStand>()
        
        lines.forEachIndexed { index, line ->
            val standLocation = location.clone().add(0.0, (lines.size - index - 1) * 0.25, 0.0)
            val stand = spawnArmorStand(standLocation, line)
            stands.add(stand)
        }
        
        activeHolograms[player.uniqueId] = stands
    }
    
    private fun spawnArmorStand(location: Location, text: String): ArmorStand {
        return (location.world!!.spawnEntity(location, EntityType.ARMOR_STAND) as ArmorStand).apply {
            isVisible = false
            isMarker = true
            isCustomNameVisible = true
            isSmall = true
            setGravity(false)
            customName = ChatColor.translateAlternateColorCodes('&', text)
        }
    }
    
    private fun processPlaceholders(line: String, pokemonName: String, level: Int, isShiny: Boolean): String {
        var processed = line
            .replace("%pokemon%", pokemonName)
            .replace("%level%", level.toString())
        
        val shinyPlaceholder = "%shiny%"
        if (processed.contains(shinyPlaceholder)) {
            val shinyText = if (isShiny) {
                plugin.configManager.getHologramShinyText()
            } else {
                plugin.configManager.getHologramNormalText()
            }
            processed = processed.replace(shinyPlaceholder, shinyText)
        }
        
        return processed
    }
    
    fun getHologramText(player: Player): List<String> {
        return currentHologramText[player.uniqueId] ?: emptyList()
    }
    
    fun getHologramText(playerId: UUID): List<String> {
        return currentHologramText[playerId] ?: emptyList()
    }
    
    fun hasActiveHologram(player: Player): Boolean {
        return activeHolograms.containsKey(player.uniqueId)
    }
    
    fun removeHologram(player: Player) {
        stopFollowTask(player.uniqueId)
        hologramTasks.remove(player.uniqueId)?.cancel()
        
        activeHolograms.remove(player.uniqueId)?.forEach { stand ->
            if (stand.isValid) {
                stand.remove()
            }
        }
        
        currentHologramText.remove(player.uniqueId)
    }
    
    fun removeHologram(playerId: UUID) {
        stopFollowTask(playerId)
        hologramTasks.remove(playerId)?.cancel()
        
        activeHolograms.remove(playerId)?.forEach { stand ->
            if (stand.isValid) {
                stand.remove()
            }
        }
        
        currentHologramText.remove(playerId)
    }
}
