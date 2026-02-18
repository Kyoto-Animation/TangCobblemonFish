package com.tangcobblemonfish.kyotoanimation.lang

import com.tangcobblemonfish.kyotoanimation.Main
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import java.util.PropertyResourceBundle
import java.util.ResourceBundle

/**
 * 多语言配置管理器
 * 使用 ResourceBundle 实现多语言支持（不使用反射）
 */
class LanguageConfig(private val plugin: Main) {
    
    private var currentLanguage: String = "zh"
    private var resourceBundle: ResourceBundle? = null
    
    /**
     * 加载语言配置
     * 从配置文件中读取语言设置并加载对应的语言文件
     */
    fun load() {
        currentLanguage = plugin.configManager.getLanguage()
        loadLanguage(currentLanguage)
        plugin.logInfo("语言文件已加载: $currentLanguage")
    }
    
    /**
     * 加载指定语言的资源文件
     * @param langCode 语言代码（如 zh, en）
     */
    fun loadLanguage(langCode: String) {
        val langFile = File(plugin.dataFolder, "languages/$langCode.yml")
        
        resourceBundle = when {
            // 情况1：语言文件存在，从文件加载
            langFile.exists() -> {
                try {
                    val reader = InputStreamReader(FileInputStream(langFile), "UTF-8")
                    PropertyResourceBundle(reader)
                } catch (e: Exception) {
                    plugin.logError("加载语言文件失败: $langCode - ${e.message}")
                    loadDefaultLanguage()
                }
            }
            // 情况2：语言文件不存在，尝试从资源加载默认语言
            else -> {
                plugin.logWarn("语言文件不存在: $langCode.yml，尝试加载默认语言")
                loadDefaultLanguage()
            }
        }
    }
    
    /**
     * 加载默认语言（从 JAR 资源中加载）
     * @return ResourceBundle 或 null
     */
    private fun loadDefaultLanguage(): ResourceBundle? {
        // 尝试加载中文作为默认语言
        val defaultStream = plugin.getResource("languages/zh.yml")
        return if (defaultStream != null) {
            try {
                val reader = InputStreamReader(defaultStream, "UTF-8")
                PropertyResourceBundle(reader)
            } catch (e: Exception) {
                plugin.logError("加载默认语言文件失败: ${e.message}")
                null
            }
        } else {
            plugin.logError("默认语言文件不存在")
            null
        }
    }
    
    /**
     * 获取消息文本
     * @param key 消息键
     * @return 消息文本，不存在则返回键名
     */
    fun getMessage(key: String): String {
        return try {
            resourceBundle?.getString(key) ?: key
        } catch (e: Exception) {
            // 键不存在时返回键名
            plugin.debug("语言键不存在: $key")
            key
        }
    }
    
    /**
     * 获取消息文本并替换占位符
     * @param key 消息键
     * @param placeholders 占位符列表（Pair<占位符名, 值>）
     * @return 替换后的消息文本
     * 
     * 示例：
     * getMessage("fishing_success", "pokemon" to "Pikachu", "level" to "50")
     * 将 "You caught a %pokemon% (Level %level%)!" 转换为 "You caught a Pikachu (Level 50)!"
     */
    fun getMessage(key: String, vararg placeholders: Pair<String, String>): String {
        var message = getMessage(key)
        for ((placeholder, value) in placeholders) {
            message = message.replace("%$placeholder%", value)
        }
        return message
    }
    
    /**
     * 获取当前语言代码
     * @return 语言代码（如 zh, en）
     */
    fun getLanguage(): String = currentLanguage
    
    /**
     * 设置当前语言
     * @param langCode 语言代码
     * @return 是否设置成功
     */
    fun setLanguage(langCode: String): Boolean {
        val langFile = File(plugin.dataFolder, "languages/$langCode.yml")
        if (!langFile.exists() && plugin.getResource("languages/$langCode.yml") == null) {
            plugin.logWarn("语言文件不存在: $langCode")
            return false
        }
        
        currentLanguage = langCode
        loadLanguage(langCode)
        return true
    }
    
    /**
     * 检查指定语言是否可用
     * @param langCode 语言代码
     * @return 是否可用
     */
    fun isLanguageAvailable(langCode: String): Boolean {
        val langFile = File(plugin.dataFolder, "languages/$langCode.yml")
        return langFile.exists() || plugin.getResource("languages/$langCode.yml") != null
    }
    
    /**
     * 获取所有可用的语言列表
     * @return 语言代码列表
     */
    fun getAvailableLanguages(): List<String> {
        val languages = mutableSetOf<String>()
        
        // 从文件夹获取
        val langFolder = File(plugin.dataFolder, "languages")
        if (langFolder.exists() && langFolder.isDirectory) {
            langFolder.listFiles()?.filter { it.extension == "yml" }?.forEach {
                languages.add(it.nameWithoutExtension)
            }
        }
        
        // 添加内置语言
        languages.add("zh")
        languages.add("en")
        
        return languages.toList()
    }
}
