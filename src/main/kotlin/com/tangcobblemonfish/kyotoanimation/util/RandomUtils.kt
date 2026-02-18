package com.tangcobblemonfish.kyotoanimation.util

import java.util.Random

/**
 * 随机工具类
 * 提供各种随机数生成方法，使用 java.util.Random 实现
 */
object RandomUtils {
    
    private val random = Random()
    
    /**
     * 判定是否为闪光
     * 使用百分比概率判定
     * 
     * @param chance 闪光概率（百分比，如 1.5 表示 1.5%）
     * @return 是否为闪光
     * 
     * 示例：
     * - isShiny(0.5) -> 0.5% 概率返回 true
     * - isShiny(1.0) -> 1% 概率返回 true
     * - isShiny(100.0) -> 100% 返回 true
     */
    fun isShiny(chance: Double): Boolean {
        if (chance <= 0) return false
        if (chance >= 100) return true
        
        val roll = random.nextDouble() * 100
        return roll < chance
    }
    
    /**
     * 获取随机等级
     * 在指定范围内均匀分布
     * 
     * @param min 最小等级（包含）
     * @param max 最大等级（包含）
     * @return 随机等级
     * 
     * 示例：
     * - getRandomLevel(1, 20) -> 返回 1-20 之间的随机整数
     * - getRandomLevel(50, 50) -> 返回 50
     */
    fun getRandomLevel(min: Int, max: Int): Int {
        if (min >= max) return min
        return random.nextInt(max - min + 1) + min
    }
    
    /**
     * 从列表中随机选择一个元素
     * 均匀分布
     * 
     * @param list 元素列表
     * @return 随机选择的元素，列表为空则返回 null
     */
    fun getRandomElement(list: List<String>): String? {
        if (list.isEmpty()) return null
        return list[random.nextInt(list.size)]
    }
    
    /**
     * 从集合中随机选择一个元素
     * 均匀分布
     * 
     * @param set 元素集合
     * @return 随机选择的元素，集合为空则返回 null
     */
    fun getRandomElement(set: Set<String>): String? {
        if (set.isEmpty()) return null
        return set.elementAt(random.nextInt(set.size))
    }
    
    /**
     * 根据权重随机选择一个元素
     * 权重越高，被选中的概率越大
     * 
     * @param weightedMap 权重映射（键为元素，值为权重）
     * @return 随机选择的元素，映射为空则返回 null
     * 
     * 示例：
     * ```kotlin
     * val map = mapOf("a" to 100, "b" to 50, "c" to 25)
     * // 总权重 = 175
     * // a 的概率 = 100/175 ≈ 57.1%
     * // b 的概率 = 50/175 ≈ 28.6%
     * // c 的概率 = 25/175 ≈ 14.3%
     * val result = getWeightedRandomElement(map)
     * ```
     */
    fun getWeightedRandomElement(weightedMap: Map<String, Int>): String? {
        if (weightedMap.isEmpty()) return null
        
        // 计算总权重
        val totalWeight = weightedMap.values.sum()
        if (totalWeight <= 0) return null
        
        // 生成随机值
        var randomValue = random.nextInt(totalWeight)
        
        // 根据权重选择元素
        for ((element, weight) in weightedMap) {
            randomValue -= weight
            if (randomValue < 0) {
                return element
            }
        }
        
        // 理论上不会执行到这里，但为了安全返回第一个元素
        return weightedMap.keys.first()
    }
    
    /**
     * 生成随机布尔值
     * @param probability 返回 true 的概率（0.0 - 1.0）
     * @return 随机布尔值
     */
    fun nextBoolean(probability: Double = 0.5): Boolean {
        if (probability <= 0) return false
        if (probability >= 1) return true
        return random.nextDouble() < probability
    }
    
    /**
     * 生成随机双精度浮点数
     * @param min 最小值（包含）
     * @param max 最大值（不包含）
     * @return 随机双精度浮点数
     */
    fun nextDouble(min: Double = 0.0, max: Double = 1.0): Double {
        if (min >= max) return min
        return min + random.nextDouble() * (max - min)
    }
}
