package com.tangcobblemonfish.kyotoanimation.command

import com.tangcobblemonfish.kyotoanimation.Main
import org.bukkit.ChatColor
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class TangFishCommand(private val plugin: Main) : CommandExecutor, TabCompleter {
    
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.isEmpty()) {
            sendHelp(sender)
            return true
        }
        
        when (args[0].lowercase()) {
            "help", "?" -> sendHelp(sender)
            "reload" -> handleReload(sender)
            "stats" -> handleStats(sender)
            "info" -> handleInfo(sender)
            "list" -> handleList(sender)
            "debug" -> handleDebug(sender, args)
            else -> sendHelp(sender)
        }
        
        return true
    }
    
    private fun sendHelp(sender: CommandSender) {
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        sender.sendMessage("${ChatColor.GOLD}${ChatColor.BOLD}TangCobblemonFish ${ChatColor.YELLOW}帮助")
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        
        val commands = listOf(
            Triple("/tangfish help", "显示帮助信息", "tangcobblemonfish.command"),
            Triple("/tangfish reload", "重载配置文件", "tangcobblemonfish.reload"),
            Triple("/tangfish stats", "查看插件统计", "tangcobblemonfish.command"),
            Triple("/tangfish info", "查看插件信息", "tangcobblemonfish.command"),
            Triple("/tangfish list", "列出所有钓竿配置", "tangcobblemonfish.command"),
            Triple("/tangfish debug <on|off>", "切换调试模式", "tangcobblemonfish.admin")
        )
        
        commands.forEach { (cmd, desc, perm) ->
            if (sender.hasPermission(perm)) {
                sender.sendMessage("  ${ChatColor.GREEN}$cmd${ChatColor.DARK_GRAY} - ${ChatColor.WHITE}$desc")
            }
        }
        
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        sender.sendMessage("  ${ChatColor.GRAY}版本: ${ChatColor.AQUA}${plugin.description.version}  ${ChatColor.GRAY}作者: ${ChatColor.AQUA}TangCobblemon")
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
    }
    
    private fun handleReload(sender: CommandSender) {
        if (!sender.hasPermission("tangcobblemonfish.reload")) {
            sender.sendMessage("${ChatColor.RED}你没有权限执行此命令！")
            return
        }
        
        try {
            plugin.configManager.reload()
            plugin.languageConfig.load()
            plugin.api.reloadConfigs()
            
            sender.sendMessage("${ChatColor.GOLD}[TangCobblemonFish] ${ChatColor.GREEN}配置文件已重新加载！")
        } catch (e: Exception) {
            sender.sendMessage("${ChatColor.GOLD}[TangCobblemonFish] ${ChatColor.RED}重载配置时发生错误: ${e.message}")
            plugin.logError("重载配置时发生错误: ${e.message}")
        }
    }
    
    private fun handleStats(sender: CommandSender) {
        if (!sender.hasPermission("tangcobblemonfish.command")) {
            sender.sendMessage("${ChatColor.RED}你没有权限执行此命令！")
            return
        }
        
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        sender.sendMessage("${ChatColor.GOLD}${ChatColor.BOLD}TangCobblemonFish 统计信息")
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        
        val rodCount = plugin.api.getRegisteredRodCount()
        sender.sendMessage("  ${ChatColor.GRAY}已注册钓竿数量: ${ChatColor.AQUA}$rodCount")
        
        val debugStatus = if (plugin.configManager.getDebugMode()) "${ChatColor.GREEN}开启" else "${ChatColor.RED}关闭"
        sender.sendMessage("  ${ChatColor.GRAY}调试模式: $debugStatus")
        
        sender.sendMessage("  ${ChatColor.GRAY}当前语言: ${ChatColor.AQUA}${plugin.configManager.getLanguage()}")
        
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
    }
    
    private fun handleInfo(sender: CommandSender) {
        if (!sender.hasPermission("tangcobblemonfish.command")) {
            sender.sendMessage("${ChatColor.RED}你没有权限执行此命令！")
            return
        }
        
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        sender.sendMessage("${ChatColor.GOLD}${ChatColor.BOLD}TangCobblemonFish 插件信息")
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        
        sender.sendMessage("  ${ChatColor.GRAY}插件名称: ${ChatColor.AQUA}TangCobblemonFish")
        sender.sendMessage("  ${ChatColor.GRAY}版本: ${ChatColor.AQUA}${plugin.description.version}")
        sender.sendMessage("  ${ChatColor.GRAY}作者: ${ChatColor.AQUA}TangCobblemon")
        sender.sendMessage("  ${ChatColor.GRAY}描述: ${ChatColor.WHITE}Cobblemon 钓鱼附属插件")
        sender.sendMessage("  ${ChatColor.GRAY}服务器版本: ${ChatColor.AQUA}${plugin.server.version}")
        
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        sender.sendMessage("  ${ChatColor.YELLOW}功能特性:")
        sender.sendMessage("    ${ChatColor.WHITE}- 根据钓竿类型配置不同的宝可梦")
        sender.sendMessage("    ${ChatColor.WHITE}- 支持权重随机系统")
        sender.sendMessage("    ${ChatColor.WHITE}- PVP 冷却保护")
        sender.sendMessage("    ${ChatColor.WHITE}- 钓鱼全息显示")
        sender.sendMessage("    ${ChatColor.WHITE}- 钓鱼期间保护")
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
    }
    
    private fun handleList(sender: CommandSender) {
        if (!sender.hasPermission("tangcobblemonfish.command")) {
            sender.sendMessage("${ChatColor.RED}你没有权限执行此命令！")
            return
        }
        
        val configs = plugin.api.getAllFishingConfigs()
        
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        sender.sendMessage("${ChatColor.GOLD}${ChatColor.BOLD}钓竿配置列表")
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
        
        if (configs.isEmpty()) {
            sender.sendMessage("  ${ChatColor.YELLOW}暂无已注册的钓竿配置")
        } else {
            configs.forEach { (rodId, config) ->
                sender.sendMessage("  ${ChatColor.GREEN}${config.name} ${ChatColor.DARK_GRAY}(${ChatColor.AQUA}$rodId${ChatColor.DARK_GRAY})")
                sender.sendMessage("    ${ChatColor.GRAY}等级范围: ${ChatColor.WHITE}${config.minLevel}-${config.maxLevel}  ${ChatColor.GRAY}闪光概率: ${ChatColor.WHITE}${config.shinyChance}%")
                val pokemonPreview = config.getCatchablePokemon().take(5).joinToString(", ")
                val suffix = if (config.getCatchablePokemon().size > 5) "..." else ""
                sender.sendMessage("    ${ChatColor.GRAY}可钓宝可梦: ${ChatColor.WHITE}$pokemonPreview$suffix")
            }
        }
        
        sender.sendMessage("${ChatColor.GRAY}--------------------------------------------------")
    }
    
    private fun handleDebug(sender: CommandSender, args: Array<out String>) {
        if (!sender.hasPermission("tangcobblemonfish.admin")) {
            sender.sendMessage("${ChatColor.RED}你没有权限执行此命令！")
            return
        }
        
        if (args.size < 2) {
            sender.sendMessage("${ChatColor.YELLOW}用法: /tangfish debug <on|off>")
            return
        }
        
        val newState = when (args[1].lowercase()) {
            "on", "true", "1", "enable" -> true
            "off", "false", "0", "disable" -> false
            else -> {
                sender.sendMessage("${ChatColor.RED}无效的参数，请使用 on 或 off")
                return
            }
        }
        
        plugin.config.set("debug", newState)
        plugin.saveConfig()
        
        val statusText = if (newState) "${ChatColor.GREEN}开启" else "${ChatColor.RED}关闭"
        sender.sendMessage("${ChatColor.GOLD}[TangCobblemonFish] ${ChatColor.WHITE}调试模式已$statusText")
    }
    
    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>): List<String> {
        return when (args.size) {
            1 -> {
                val subCommands = mutableListOf("help", "reload", "stats", "info", "list")
                if (sender.hasPermission("tangcobblemonfish.admin")) {
                    subCommands.add("debug")
                }
                subCommands.filter { it.startsWith(args[0].lowercase()) }
            }
            2 -> {
                if (args[0].lowercase() == "debug" && sender.hasPermission("tangcobblemonfish.admin")) {
                    listOf("on", "off").filter { it.startsWith(args[1].lowercase()) }
                } else {
                    emptyList()
                }
            }
            else -> emptyList()
        }
    }
}
