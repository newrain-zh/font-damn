package com.newrain.theme.glow

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.editor.markup.*
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileEditor.FileEditorManager
import java.awt.Color
import java.util.concurrent.ConcurrentHashMap
import javax.swing.Timer
import kotlin.random.Random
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
 * 字体发光效果渲染器
 * 实时版本 - 支持实时响应代码编辑变化的发光效果渲染
 */
open class FontGlowRenderer : Disposable {

    companion object {
        private const val GLOW_LAYER = HighlighterLayer.ADDITIONAL_SYNTAX + 100

        // 需要应用发光效果的语法关键字
        private val KEYWORDS = setOf(
            "class",
            "interface",
            "fun",
            "val",
            "var",
            "if",
            "else",
            "when",
            "for",
            "while",
            "return",
            "import",
            "package",
            "public",
            "private",
            "protected",
            "abstract",
            "final",
            "override",
            "open",
            "data",
            "sealed",
            "enum",
            "object",
            "companion",
            "try",
            "catch",
            "finally",
            "throw",
            "throws",
            "synchronized",
            "volatile",
            "transient",
            "native",
            "strictfp",
            "assert",
            "break",
            "continue",
            "do",
            "switch",
            "case",
            "default",
            "goto",
            "const",
            "typeof",
            "instanceof",
            "new",
            "this",
            "super",
            "null",
            "true",
            "false"
        )
    }

    private val settings = FontGlowSettingsState.Companion.getInstance()
    private var animationTimer: Timer? = null
    private var animationPhase = 0.0
    private val documentListeners = ConcurrentHashMap<Editor, DocumentListener>()
    private val updateTimers = ConcurrentHashMap<Editor, Timer>()

    private val logger = thisLogger()

    /**
     * 为编辑器应用发光效果（实时版本）
     */
    fun applyGlowEffect(editor: Editor) {
        if (!settings.isEnabled) {
            removeGlowEffect(editor)
            return
        }

        val markupModel = editor.markupModel
        val document = editor.document
        val text = document.text

        // 清除现有的发光效果
        removeGlowEffect(editor)

        // 分析文本并应用发光效果
        analyzeAndApplyGlow(markupModel, text)

        // 添加文档变化监听器实现实时更新
        addRealtimeListener(editor)

        // 启动动画效果
        if (settings.animationEnabled) {
            startAnimation(editor)
        } else {
            stopAnimation()
        }
    }

    /**
     * 添加实时监听器
     */
    private fun addRealtimeListener(editor: Editor) {
        val document = editor.document

        // 如果已经有监听器，先移除
        removeRealtimeListener(editor)

        val documentListener = object : DocumentListener {
            override fun documentChanged(event: DocumentEvent) {
                // 使用延迟更新来避免过于频繁的更新
                scheduleDelayedUpdate(editor)
            }
        }

        document.addDocumentListener(documentListener)
        documentListeners[editor] = documentListener
    }

    /**
     * 安排延迟更新
     */
    private fun scheduleDelayedUpdate(editor: Editor) {
        // 取消之前的定时器
        updateTimers[editor]?.stop()

        // 创建新的定时器（300ms延迟）
        val timer = Timer(300) {
            ApplicationManager.getApplication().runReadAction {
                if (!editor.isDisposed && settings.isEnabled) {
                    updateGlowForEditor(editor)
                }
            }
        }
        timer.isRepeats = false
        timer.start()

        updateTimers[editor] = timer
    }

    /**
     * 为特定编辑器更新发光效果
     */
    private fun updateGlowForEditor(editor: Editor) {
        val markupModel = editor.markupModel
        val document = editor.document
        val text = document.text

        // 清除现有的发光效果
        clearGlowHighlighters(markupModel)

        // 重新应用发光效果
        analyzeAndApplyGlow(markupModel, text)
    }

    /**
     * 清除发光高亮显示
     */
    private fun clearGlowHighlighters(markupModel: MarkupModel) {
        val highlighters = markupModel.allHighlighters.filter {
            it.layer == GLOW_LAYER
        }

        highlighters.forEach { markupModel.removeHighlighter(it) }
    }

    /**
     * 移除实时监听器
     */
    private fun removeRealtimeListener(editor: Editor) {
        documentListeners[editor]?.let { listener ->
            editor.document.removeDocumentListener(listener)
            documentListeners.remove(editor)
        }

        updateTimers[editor]?.let { timer ->
            timer.stop()
            updateTimers.remove(editor)
        }
    }

    /**
     * 分析文本并应用发光效果
     */
    private fun analyzeAndApplyGlow(markupModel: MarkupModel, text: String) {
        val lines = text.split('\n')
        var currentOffset = 0

        for (line in lines) {
            analyzeLine(markupModel, line, currentOffset)
            currentOffset += line.length + 1 // +1 for newline character
        }
    }

    /**
     * 分析单行文本
     */
    private fun analyzeLine(markupModel: MarkupModel, line: String, lineStartOffset: Int) {
        // 处理关键字
        if (settings.enableForKeywords) {
            findAndHighlightKeywords(markupModel, line, lineStartOffset)
        }

        // 处理字符串
        if (settings.enableForStrings) {
            findAndHighlightStrings(markupModel, line, lineStartOffset)
        }

        // 处理数字
        if (settings.enableForNumbers) {
            findAndHighlightNumbers(markupModel, line, lineStartOffset)
        }

        // 处理注释
        if (settings.enableForComments) {
            findAndHighlightComments(markupModel, line, lineStartOffset)
        }

        // 处理类名和方法名（简化处理）
        if (settings.enableForClasses || settings.enableForMethods) {
            findAndHighlightIdentifiers(markupModel, line, lineStartOffset)
        }
    }

    /**
     * 查找并高亮关键字
     */
    private fun findAndHighlightKeywords(markupModel: MarkupModel, line: String, lineStartOffset: Int) {
        val regex = "\\b(${KEYWORDS.joinToString("|")})\\b".toRegex()
        regex.findAll(line).forEach { match ->
            val startOffset = lineStartOffset + match.range.first
            val endOffset = lineStartOffset + match.range.last + 1
            applyGlowToRange(markupModel, startOffset, endOffset, "keyword")
        }
    }

    /**
     * 查找并高亮字符串
     */
    private fun findAndHighlightStrings(markupModel: MarkupModel, line: String, lineStartOffset: Int) {
        // 双引号字符串
        val doubleQuoteRegex = "\"[^\"]*\"".toRegex()
        doubleQuoteRegex.findAll(line).forEach { match ->
            val startOffset = lineStartOffset + match.range.first
            val endOffset = lineStartOffset + match.range.last + 1
            applyGlowToRange(markupModel, startOffset, endOffset, "string")
        }

        // 单引号字符串
        val singleQuoteRegex = "'[^']*'".toRegex()
        singleQuoteRegex.findAll(line).forEach { match ->
            val startOffset = lineStartOffset + match.range.first
            val endOffset = lineStartOffset + match.range.last + 1
            applyGlowToRange(markupModel, startOffset, endOffset, "string")
        }
    }

    /**
     * 查找并高亮数字
     */
    private fun findAndHighlightNumbers(markupModel: MarkupModel, line: String, lineStartOffset: Int) {
        val numberRegex = "\\b\\d+(\\.\\d+)?[fFdDlL]?\\b".toRegex()
        numberRegex.findAll(line).forEach { match ->
            val startOffset = lineStartOffset + match.range.first
            val endOffset = lineStartOffset + match.range.last + 1
            applyGlowToRange(markupModel, startOffset, endOffset, "number")
        }
    }

    /**
     * 查找并高亮注释
     */
    private fun findAndHighlightComments(markupModel: MarkupModel, line: String, lineStartOffset: Int) {
        // 单行注释
        val commentIndex = line.indexOf("//")
        if (commentIndex >= 0) {
            val startOffset = lineStartOffset + commentIndex
            val endOffset = lineStartOffset + line.length
            applyGlowToRange(markupModel, startOffset, endOffset, "comment")
        }
    }

    /**
     * 查找并高亮标识符（类名和方法名）
     */
    private fun findAndHighlightIdentifiers(markupModel: MarkupModel, line: String, lineStartOffset: Int) {
        // 简化的类名匹配（大写开头的标识符）
        if (settings.enableForClasses) {
            val classRegex = "\\b[A-Z][a-zA-Z0-9_]*\\b".toRegex()
            classRegex.findAll(line).forEach { match ->
                if (!KEYWORDS.contains(match.value)) {
                    val startOffset = lineStartOffset + match.range.first
                    val endOffset = lineStartOffset + match.range.last + 1
                    applyGlowToRange(markupModel, startOffset, endOffset, "class")
                }
            }
        }

        // 简化的方法名匹配（后面跟括号的标识符）
        if (settings.enableForMethods) {
            val methodRegex = "\\b[a-zA-Z_][a-zA-Z0-9_]*(?=\\s*\\()".toRegex()
            methodRegex.findAll(line).forEach { match ->
                if (!KEYWORDS.contains(match.value)) {
                    val startOffset = lineStartOffset + match.range.first
                    val endOffset = lineStartOffset + match.range.last + 1
                    applyGlowToRange(markupModel, startOffset, endOffset, "method")
                }
            }
        }
    }

    /**
     * 移除编辑器的发光效果
     */
    fun removeGlowEffect(editor: Editor) {
        val markupModel = editor.markupModel
        val highlighters = markupModel.allHighlighters.filter {
            it.layer == GLOW_LAYER
        }

        highlighters.forEach { markupModel.removeHighlighter(it) }

        // 移除实时监听器
        removeRealtimeListener(editor)

        stopAnimation()
    }


    val colorMap = ConcurrentHashMap<RangeHighlighter, String>()

    /**
     * 为指定范围应用发光效果
     */
    private fun applyGlowToRange(
        markupModel: MarkupModel, startOffset: Int, endOffset: Int, syntaxType: String
    ) {
        val glowAttributes = createGlowAttributes(syntaxType)

        markupModel.addRangeHighlighter(
            startOffset, endOffset, GLOW_LAYER, glowAttributes, HighlighterTargetArea.EXACT_RANGE
        )

    }

    /**
     * 创建带发光效果的文本属性（SynthWave风格）
     */
    private fun createGlowAttributes(syntaxType: String): TextAttributes {
        val glowAttributes = TextAttributes()

        // 根据语法类型选择不同的发光颜色
        val glowColor = getGlowColorForSyntax(syntaxType)
        // 设置前景色为发光颜色，让字体本身发光
        glowAttributes.foregroundColor = glowColor
//        glowAttributes.backgroundColor = glowColor
        // SynthWave风格：使用粗体和更明亮的颜色来强调发光效果
//        glowAttributes.fontType = Font.BOLD
        // 移除背景和边框效果，只保留文字本身的发光
        // 不设置 backgroundColor 和 effectType，确保只有文字发光
        glowAttributes.backgroundColor = null
        return glowAttributes
    }

    /**
     * 根据语法类型获取发光颜色（SynthWave '84风格）
     */
    private fun getGlowColorForSyntax(syntaxType: String): Color {
        return if (settings.useIndependentColors) {
            // 使用独立配置的颜色
            settings.getColorForSyntaxType(syntaxType)
        } else {
            // 使用通用颜色配置
            val intensity = settings.glowIntensity.toDouble()

            // SynthWave '84主题风格的发光颜色配色方案
            when (syntaxType) {
                "keyword" -> createSynthWaveColor(255, 20, 147, intensity) // 亮粉色 (DeepPink)
                "string" -> createSynthWaveColor(0, 255, 255, intensity) // 青色 (Cyan)
                "number" -> createSynthWaveColor(255, 105, 180, intensity) // 热粉色 (HotPink)
                "comment" -> createSynthWaveColor(138, 43, 226, intensity * 0.8) // 紫罗兰色 (BlueViolet)
                "class" -> createSynthWaveColor(255, 215, 0, intensity) // 金色 (Gold)
                "method" -> createSynthWaveColor(50, 205, 50, intensity) // 石灰绿 (LimeGreen)
                else -> createSynthWaveColor(0, 255, 255, intensity) // 默认青色
            }
        }
    }

    /**
     * 创建SynthWave风格的发光颜色
     */
    private fun createSynthWaveColor(r: Int, g: Int, b: Int, intensity: Double): Color {
        // SynthWave风格：高饱和度、高亮度的霓虹色彩
        val glowFactor = (0.7 + intensity * 0.3).coerceIn(0.7, 1.0)

        return Color(
            (r * glowFactor).toInt().coerceIn(0, 255),
            (g * glowFactor).toInt().coerceIn(0, 255),
            (b * glowFactor).toInt().coerceIn(0, 255),
            255 // 完全不透明，确保颜色鲜艳
        )
    }

    /**
     * 增强SynthWave风格的颜色亮度
     */
    private fun enhanceSynthWaveBrightness(color: Color, intensity: Double): Color {
        // SynthWave风格：保持高饱和度和对比度
        val brightnessFactor = (1.2 + intensity * 0.3).coerceIn(1.0, 1.5)

        return Color(
            (color.red * brightnessFactor).toInt().coerceIn(0, 255),
            (color.green * brightnessFactor).toInt().coerceIn(0, 255),
            (color.blue * brightnessFactor).toInt().coerceIn(0, 255),
            255
        )
    }

    /**
     * 获取SynthWave风格的动画发光颜色
     */
    private fun getAnimatedGlowColor(syntaxType: String = "default"): Color {
        return if (settings.enableColorPulse) {
            // 使用新的脉冲效果
            settings.getColorWithPulse(syntaxType, animationPhase)
        } else {
            // 使用基本颜色
            getGlowColorForSyntax(syntaxType)
        }
    }

    private fun getAnimatedGlowColor(colo: Color): Color {
        return if (settings.enableColorPulse) {
            // 使用新的脉冲效果
            settings.getColorWithPulse(colo, animationPhase)
        } else {
            // 使用基本颜色
            getGlowColorForSyntax("default")
        }
    }

    /**
     * 启动动画效果
     */
    private fun startAnimation(editor: Editor) {
        if (!isEditorOpenAndValid(editor)) return
        stopAnimation()
//         settings.animationSpeed
        animationTimer = Timer(50) { // 20 FPS
            animationPhase += Math.PI * 2 / (settings.animationSpeed / 50.0)
            if (animationPhase > Math.PI * 2) {
                animationPhase -= Math.PI * 2
            }
            // 重新应用发光效果（只更新颜色）
//            applyGlowToEditor(editor)
            updateGlowColors(editor)
        }
        animationTimer?.start()
    }

    /**
     * 停止动画效果
     */
    fun stopAnimation() {
        animationTimer?.stop()
        animationTimer = null
        animationPhase = 0.0
    }

    /**
     * 更新发光颜色
     */
    private fun updateGlowColors(editor: Editor) {
        if (!settings.animationEnabled) return

        val markupModel = editor.markupModel
        val glowHighlighters = markupModel.allHighlighters.filter {
            it.layer == GLOW_LAYER
        }
        for (highlighter in glowHighlighters) {
            val currentAttributes = highlighter.textAttributes ?: continue
            val newAttributes = currentAttributes.clone()
            // 根据原始颜色推断语法类型来保持颜色一致性
            var syntaxType = inferSyntaxTypeFromColor(currentAttributes.foregroundColor)
//            var syntaxType = "default"
            if (settings.useIndependentColors) {
                syntaxType = randomSyntaxTypeFromColor()
            }
            val animatedColor = getAnimatedGlowColor(syntaxType)
            newAttributes.foregroundColor = animatedColor
            newAttributes.backgroundColor = null // 确保没有背景色
            // 设置发光颜色（光晕颜色）
            newAttributes.effectColor=getAnimatedGlowColor(randomSyntaxTypeFromColor())
            // 设置发光效果类型（下划线/波浪线等，这里用粗下划线模拟发光基底）
            newAttributes.effectType = EffectType.SEARCH_MATCH
            // 更新高亮器属性
            markupModel.removeHighlighter(highlighter)
            markupModel.addRangeHighlighter(
                highlighter.startOffset,
                highlighter.endOffset,
                GLOW_LAYER,
                newAttributes,
                HighlighterTargetArea.EXACT_RANGE
            )
        }
        // 确保只在需要时重绘
        if (!editor.isDisposed) {
            editor.contentComponent.repaint()
        }
    }

    /**
     * 检查编辑器是否处于打开且可用状态
     */
    fun isEditorOpenAndValid(editor: Editor): Boolean {
        // 首先检查编辑器是否已被释放
        if (editor.isDisposed) return false

        // 检查编辑器组件是否正在显示
        if (!editor.contentComponent.isShowing) return false

        // 获取关联的文件
        val virtualFile = FileDocumentManager.getInstance().getFile(editor.document) ?: return false

        // 检查文件是否在项目中打开
        val project = editor.project ?: return false
        val fileEditorManager = FileEditorManager.getInstance(project)

        return fileEditorManager.isFileOpen(virtualFile)
    }

    /**
     * 根据颜色推断语法类型（用于动画保持颜色一致性）
     */
    private fun inferSyntaxTypeFromColor(color: Color?): String {
        if (color == null) return "default"

        return when {
            isColorSimilar(color, Color(255, 20, 147)) -> "keyword" // 粉色
            isColorSimilar(color, Color(0, 255, 255)) -> "string" // 青色
            isColorSimilar(color, Color(255, 105, 180)) -> "number" // 热粉色
            isColorSimilar(color, Color(138, 43, 226)) -> "comment" // 紫色
            isColorSimilar(color, Color(255, 215, 0)) -> "class" // 金色
            isColorSimilar(color, Color(50, 205, 50)) -> "method" // 绿色
            else -> "default"
        }
    }

    private fun randomSyntaxTypeFromColor(): String {
        val nextInt = Random.nextInt(6)
        return when (nextInt) {
            0 -> "keyword"
            1 -> "string"
            2 -> "number"
            3 -> "comment"
            4 -> "class"
            5 -> "method"
            else -> "default"
        }
    }

    /**
     * 检查两个颜色是否相似
     */
    private fun isColorSimilar(color1: Color, color2: Color, threshold: Int = 50): Boolean {
        return Math.abs(color1.red - color2.red) < threshold && Math.abs(color1.green - color2.green) < threshold && Math.abs(
            color1.blue - color2.blue
        ) < threshold
    }

    /**
     * 实现 Disposable 接口
     */
    override fun dispose() {
        // 清理所有的监听器和定时器
        documentListeners.keys.forEach { editor ->
            removeRealtimeListener(editor)
        }
        documentListeners.clear()
        updateTimers.clear()
        // 停止动画
        stopAnimation()
    }
}