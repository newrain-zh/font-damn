package com.newrain.theme.glow

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.*
import java.awt.Color
/**
 * Copyright [2025] [newrain-zh]
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
/**
 * 字体发光效果配置状态
 */
@State(
    name = "FontGlowSettings",
    storages = [Storage("font-glow-settings.xml")]
)
@Service(Service.Level.APP)
class FontGlowSettingsState : PersistentStateComponent<FontGlowSettingsState.State> {
    
    companion object {
        fun getInstance(): FontGlowSettingsState {
            return ApplicationManager.getApplication().getService(FontGlowSettingsState::class.java)
        }
    }
    
    data class State(
        var enabled: Boolean = false,
        var glowRadius: Int = 3,
        var glowIntensity: Float = 0.8f, // SynthWave风格需要更高的强度
        var glowColor: String = "#FF1493", // SynthWave主题的经典粉色
        var enableForKeywords: Boolean = true,
        var enableForStrings: Boolean = true,
        var enableForComments: Boolean = true, // SynthWave风格通常包含注释发光
        var enableForNumbers: Boolean = true,
        var enableForClasses: Boolean = true,
        var enableForMethods: Boolean = true,
        var blurRadius: Int = 2,
        var animationEnabled: Boolean = true, // SynthWave风格通常有动画效果
        var animationSpeed: Int = 1000, // 稍慢的动画以符合SynthWave风格
        
        // 独立的语法元素颜色配置
        var keywordColor: String = "#FF1493", // DeepPink - 关键字
        var stringColor: String = "#00FFFF", // Cyan - 字符串
        var commentColor: String = "#8A2BE2", // BlueViolet - 注释
        var numberColor: String = "#FF69B4", // HotPink - 数字
        var classColor: String = "#FFD700", // Gold - 类名
        var methodColor: String = "#32CD32", // LimeGreen - 方法名
        
        // 颜色效果增强设置
        var useIndependentColors: Boolean = true, // 是否使用独立颜色
        var colorBrightness: Float = 1.2f, // 颜色亮度增强
        var colorSaturation: Float = 1.1f, // 颜色饱和度增强
        var enableColorPulse: Boolean = true, // 颜色脉冲效果
        var pulseIntensity: Float = 0.3f // 脉冲强度
    )
    
    private var myState = State()
    
    override fun getState(): State = myState
    
    override fun loadState(state: State) {
        myState = state
    }
    
    // 便捷访问方法
    var isEnabled: Boolean
        get() = myState.enabled
        set(value) { myState.enabled = value }
    
    var glowRadius: Int
        get() = myState.glowRadius
        set(value) { myState.glowRadius = value.coerceIn(1, 10) }
    
    var glowIntensity: Float
        get() = myState.glowIntensity
        set(value) { myState.glowIntensity = value.coerceIn(0.1f, 1.0f) }
    
    var glowColor: Color
        get() = Color.decode(myState.glowColor)
        set(value) { myState.glowColor = String.format("#%06X", value.rgb and 0xFFFFFF) }
    
    var enableForKeywords: Boolean
        get() = myState.enableForKeywords
        set(value) { myState.enableForKeywords = value }
    
    var enableForStrings: Boolean
        get() = myState.enableForStrings
        set(value) { myState.enableForStrings = value }
    
    var enableForComments: Boolean
        get() = myState.enableForComments
        set(value) { myState.enableForComments = value }
    
    var enableForNumbers: Boolean
        get() = myState.enableForNumbers
        set(value) { myState.enableForNumbers = value }
    
    var enableForClasses: Boolean
        get() = myState.enableForClasses
        set(value) { myState.enableForClasses = value }
    
    var enableForMethods: Boolean
        get() = myState.enableForMethods
        set(value) { myState.enableForMethods = value }
    
    var blurRadius: Int
        get() = myState.blurRadius
        set(value) { myState.blurRadius = value.coerceIn(1, 5) }
    
    var animationEnabled: Boolean
        get() = myState.animationEnabled
        set(value) { myState.animationEnabled = value }
    
    var animationSpeed: Int
        get() = myState.animationSpeed
        set(value) { myState.animationSpeed = value.coerceIn(100, 2000) }
    
    // 独立语法元素颜色访问方法
    var keywordColor: Color
        get() = Color.decode(myState.keywordColor)
        set(value) { myState.keywordColor = String.format("#%06X", value.rgb and 0xFFFFFF) }
    
    var stringColor: Color
        get() = Color.decode(myState.stringColor)
        set(value) { myState.stringColor = String.format("#%06X", value.rgb and 0xFFFFFF) }
    
    var commentColor: Color
        get() = Color.decode(myState.commentColor)
        set(value) { myState.commentColor = String.format("#%06X", value.rgb and 0xFFFFFF) }
    
    var numberColor: Color
        get() = Color.decode(myState.numberColor)
        set(value) { myState.numberColor = String.format("#%06X", value.rgb and 0xFFFFFF) }
    
    var classColor: Color
        get() = Color.decode(myState.classColor)
        set(value) { myState.classColor = String.format("#%06X", value.rgb and 0xFFFFFF) }
    
    var methodColor: Color
        get() = Color.decode(myState.methodColor)
        set(value) { myState.methodColor = String.format("#%06X", value.rgb and 0xFFFFFF) }
    
    // 颜色效果增强设置
    var useIndependentColors: Boolean
        get() = myState.useIndependentColors
        set(value) { myState.useIndependentColors = value }
    
    var colorBrightness: Float
        get() = myState.colorBrightness
        set(value) { myState.colorBrightness = value.coerceIn(0.5f, 2.0f) }
    
    var colorSaturation: Float
        get() = myState.colorSaturation
        set(value) { myState.colorSaturation = value.coerceIn(0.5f, 2.0f) }
    
    var enableColorPulse: Boolean
        get() = myState.enableColorPulse
        set(value) { myState.enableColorPulse = value }
    
    var pulseIntensity: Float
        get() = myState.pulseIntensity
        set(value) { myState.pulseIntensity = value.coerceIn(0.1f, 1.0f) }
    

    /**
     * 获取发光颜色的Alpha值调整版本
     */
    fun getGlowColorWithAlpha(): Color {
        val baseColor = glowColor
        return Color(
            baseColor.red,
            baseColor.green,
            baseColor.blue,
            (255 * glowIntensity).toInt()
        )
    }
    
    /**
     * 根据语法类型获取对应的颜色
     */
    fun getColorForSyntaxType(syntaxType: String): Color {
        if (!useIndependentColors) {
            return glowColor
        }
        
        val baseColor = when (syntaxType) {
            "keyword" -> keywordColor
            "string" -> stringColor
            "comment" -> commentColor
            "number" -> numberColor
            "class" -> classColor
            "method" -> methodColor
            else -> glowColor
        }
        return enhanceColor(baseColor)
    }
    fun getColorForColor(color: Color): Color {
        if (!useIndependentColors) {
            return glowColor
        }
//        return color
        return enhanceColor(color)
    }
    
    /**
     * 增强颜色亮度和饱和度
     */
    private fun enhanceColor(color: Color): Color {
        val hsb = Color.RGBtoHSB(color.red, color.green, color.blue, null)
        val hue = hsb[0]
        val saturation = (hsb[1] * colorSaturation).coerceIn(0.0f, 1.0f)
        val brightness = (hsb[2] * colorBrightness).coerceIn(0.0f, 1.0f)
        
        return Color.getHSBColor(hue, saturation, brightness)
    }
    
    /**
     * 获取带脉冲效果的颜色
     */
    fun getColorWithPulse(syntaxType: String, pulsePhase: Double): Color {
        val baseColor = getColorForSyntaxType(syntaxType)
        
        if (!enableColorPulse) {
            return baseColor
        }
        
        val pulseFactor = 1.0 + Math.sin(pulsePhase) * pulseIntensity
        val intensity = (glowIntensity * pulseFactor).coerceIn(0.1, 1.0)
        
        return Color(
            (baseColor.red * intensity).toInt().coerceIn(0, 255),
            (baseColor.green * intensity).toInt().coerceIn(0, 255),
            (baseColor.blue * intensity).toInt().coerceIn(0, 255),
            255
        )
    }

    fun getColorWithPulse(color: Color, pulsePhase: Double): Color {
        val baseColor = getColorForColor(color)
        if (!enableColorPulse) {
            return baseColor
        }
        val pulseFactor = 1.0 + Math.sin(pulsePhase) * pulseIntensity
        val intensity = (glowIntensity * pulseFactor).coerceIn(0.1, 1.0)

        return Color(
            (baseColor.red * intensity).toInt().coerceIn(0, 255),
            (baseColor.green * intensity).toInt().coerceIn(0, 255),
            (baseColor.blue * intensity).toInt().coerceIn(0, 255),
            255
        )
    }
    
    /**
     * 设置颜色主题预设
     */
    fun applyColorTheme(themeName: String) {
        when (themeName) {
            "synthwave" -> applySynthWaveColors()
            "neon" -> applyNeonColors()
            "cyberpunk" -> applyCyberpunkColors()
            "matrix" -> applyMatrixColors()
            "sunset" -> applySunsetColors()
            else -> applySynthWaveColors()
        }
    }
    
    /**
     * SynthWave '84 颜色主题
     */
    private fun applySynthWaveColors() {
        useIndependentColors = true
        keywordColor = Color.decode("#FF1493") // DeepPink
        stringColor = Color.decode("#00FFFF") // Cyan
        commentColor = Color.decode("#8A2BE2") // BlueViolet
        numberColor = Color.decode("#FF69B4") // HotPink
        classColor = Color.decode("#FFD700") // Gold
        methodColor = Color.decode("#32CD32") // LimeGreen
        colorBrightness = 1.2f
        colorSaturation = 1.1f
        enableColorPulse = true
        pulseIntensity = 0.3f
    }
    
    /**
     * 震光颜色主题
     */
    private fun applyNeonColors() {
        useIndependentColors = true
        keywordColor = Color.decode("#FF0080") // Neon Pink
        stringColor = Color.decode("#00FF80") // Neon Green
        commentColor = Color.decode("#8080FF") // Neon Blue
        numberColor = Color.decode("#FF8000") // Neon Orange
        classColor = Color.decode("#FFFF00") // Neon Yellow
        methodColor = Color.decode("#80FF00") // Neon Lime
        colorBrightness = 1.3f
        colorSaturation = 1.2f
        enableColorPulse = true
        pulseIntensity = 0.4f
    }
    
    /**
     * 赛博朋克颜色主题
     */
    private fun applyCyberpunkColors() {
        useIndependentColors = true
        keywordColor = Color.decode("#FF007F") // Electric Pink
        stringColor = Color.decode("#00FFFF") // Electric Cyan
        commentColor = Color.decode("#7F00FF") // Electric Purple
        numberColor = Color.decode("#FF7F00") // Electric Orange
        classColor = Color.decode("#FFFF7F") // Electric Yellow
        methodColor = Color.decode("#7FFF00") // Electric Green
        colorBrightness = 1.4f
        colorSaturation = 1.3f
        enableColorPulse = true
        pulseIntensity = 0.5f
    }
    
    /**
     * 黑客帝国颜色主题
     */
    private fun applyMatrixColors() {
        useIndependentColors = true
        keywordColor = Color.decode("#00FF00") // Matrix Green
        stringColor = Color.decode("#00FF7F") // Spring Green
        commentColor = Color.decode("#7FFF00") // Chartreuse
        numberColor = Color.decode("#ADFF2F") // Green Yellow
        classColor = Color.decode("#32CD32") // Lime Green
        methodColor = Color.decode("#00FF00") // Pure Green
        colorBrightness = 1.1f
        colorSaturation = 1.0f
        enableColorPulse = true
        pulseIntensity = 0.2f
    }
    
    /**
     * 日落颜色主题
     */
    private fun applySunsetColors() {
        useIndependentColors = true
        keywordColor = Color.decode("#FF4500") // Orange Red
        stringColor = Color.decode("#FFD700") // Gold
        commentColor = Color.decode("#FF69B4") // Hot Pink
        numberColor = Color.decode("#FF6347") // Tomato
        classColor = Color.decode("#FFA500") // Orange
        methodColor = Color.decode("#FF8C00") // Dark Orange
        colorBrightness = 1.2f
        colorSaturation = 1.1f
        enableColorPulse = true
        pulseIntensity = 0.3f
    }
}