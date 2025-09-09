package com.newrain.theme.glow

import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBSlider
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Color
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import javax.swing.*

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
 * 字体发光效果配置面板
 */
class FontGlowConfigurable : Configurable {

    private val settings = FontGlowSettingsState.Companion.getInstance()

    // UI组件
    private val enabledCheckBox = JBCheckBox("启用字体发光效果")
    private val glowRadiusSlider = JBSlider(1, 10, settings.glowRadius)
    private val glowIntensitySlider = JBSlider(10, 100, (settings.glowIntensity * 100).toInt())
    private val glowColorPanel = JButton("选择颜色")
    private val blurRadiusSlider = JBSlider(1, 5, settings.blurRadius)

    // 独立颜色配置
    private val useIndependentColorsCheckBox = JBCheckBox("使用独立颜色配置", settings.useIndependentColors)
    private val keywordColorPanel = JButton("关键字颜色")
    private val stringColorPanel = JButton("字符串颜色")
    private val commentColorPanel = JButton("注释颜色")
    private val numberColorPanel = JButton("数字颜色")
    private val classColorPanel = JButton("类名颜色")
    private val methodColorPanel = JButton("方法名颜色")

    // 颜色效果增强
    private val colorBrightnessSlider = JBSlider(50, 200, (settings.colorBrightness * 100).toInt())
    private val colorSaturationSlider = JBSlider(50, 200, (settings.colorSaturation * 100).toInt())
    private val enableColorPulseCheckBox = JBCheckBox("启用颜色脉冲效果", settings.enableColorPulse)
    private val pulseIntensitySlider = JBSlider(10, 100, (settings.pulseIntensity * 100).toInt())

    // 语法元素选择
    private val keywordsCheckBox = JBCheckBox("关键字", settings.enableForKeywords)
    private val stringsCheckBox = JBCheckBox("字符串", settings.enableForStrings)
    private val commentsCheckBox = JBCheckBox("注释", settings.enableForComments)
    private val numbersCheckBox = JBCheckBox("数字", settings.enableForNumbers)
    private val classesCheckBox = JBCheckBox("类名", settings.enableForClasses)
    private val methodsCheckBox = JBCheckBox("方法名", settings.enableForMethods)

    // 动画设置
    private val animationCheckBox = JBCheckBox("启用动画效果", settings.animationEnabled)
    private val animationSpeedSlider = JBSlider(100, 5000, settings.animationSpeed)

    private var mainPanel: JPanel? = null
    private var selectedColor: Color = settings.glowColor

    // 独立颜色状态管理
    private var selectedKeywordColor: Color = settings.keywordColor
    private var selectedStringColor: Color = settings.stringColor
    private var selectedCommentColor: Color = settings.commentColor
    private var selectedNumberColor: Color = settings.numberColor
    private var selectedClassColor: Color = settings.classColor
    private var selectedMethodColor: Color = settings.methodColor

    override fun getDisplayName(): String = "字体发光效果"

    override fun createComponent(): JComponent? {
        if (mainPanel == null) {
            mainPanel = createMainPanel()
        }
        return mainPanel
    }

    private fun createMainPanel(): JPanel {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints()

        // 设置发光颜色初始值
        selectedColor = settings.glowColor
        updateColorButtonAppearance()

        // 配置滑块
        setupSliders()

        // 配置颜色选择器
        setupColorChooser()

        // 主要设置
        gbc.gridx = 0
        gbc.gridy = 0
        gbc.gridwidth = 2
        gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(5)
        panel.add(enabledCheckBox, gbc)

        // 发光参数设置
        addLabelAndComponent(panel, gbc, 1, "发光半径:", glowRadiusSlider)
        addLabelAndComponent(panel, gbc, 2, "发光强度:", glowIntensitySlider)
        addLabelAndComponent(panel, gbc, 3, "发光颜色:", glowColorPanel)
        addLabelAndComponent(panel, gbc, 4, "模糊半径:", blurRadiusSlider)

        // 语法元素选择
        gbc.gridy = 5
        gbc.gridx = 0
        gbc.gridwidth = 2
        panel.add(JBLabel("应用发光效果的语法元素:"), gbc)

        val syntaxPanel = createSyntaxElementsPanel()
        gbc.gridy = 6
        panel.add(syntaxPanel, gbc)

        // 动画设置
        gbc.gridy = 7
        gbc.gridx = 0
        gbc.gridwidth = 2
        panel.add(animationCheckBox, gbc)

        addLabelAndComponent(panel, gbc, 8, "动画速度 (毫秒):", animationSpeedSlider)

        // 独立颜色配置
        gbc.gridy = 9
        gbc.gridx = 0
        gbc.gridwidth = 2
        panel.add(useIndependentColorsCheckBox, gbc)

        val colorConfigPanel = createIndependentColorPanel()
        gbc.gridy = 10
        panel.add(colorConfigPanel, gbc)

        // 颜色效果增强设置
        gbc.gridy = 11
        gbc.gridx = 0
        gbc.gridwidth = 2
        panel.add(JBLabel("颜色效果增强:"), gbc)

        addLabelAndComponent(panel, gbc, 12, "亮度增强:", colorBrightnessSlider)
        addLabelAndComponent(panel, gbc, 13, "饱和度增强:", colorSaturationSlider)

        gbc.gridy = 14
        gbc.gridx = 0
        gbc.gridwidth = 2
        panel.add(enableColorPulseCheckBox, gbc)

        addLabelAndComponent(panel, gbc, 15, "脉冲强度:", pulseIntensitySlider)

        // 预览和操作按钮
        val buttonPanel = createButtonPanel()
        gbc.gridy = 16
        gbc.fill = GridBagConstraints.HORIZONTAL
        panel.add(buttonPanel, gbc)

        // 设置启用状态监听
        enabledCheckBox.addActionListener {
            updateComponentsState()
            // 立即应用发光效果，保持和预览按钮一样的功能
            applyGlowEffectImmediately()
        }

        // 独立颜色配置监听
        useIndependentColorsCheckBox.addActionListener {
            updateComponentsState()
            if (enabledCheckBox.isSelected) {
                applyGlowEffectImmediately()
            }
        }

        // 颜色效果增强监听
        enableColorPulseCheckBox.addActionListener {
            updateComponentsState()
            if (enabledCheckBox.isSelected) {
                applyGlowEffectImmediately()
            }
        }

        updateComponentsState()

        return panel
    }

    private fun setupSliders() {
        // 发光半径滑块
        glowRadiusSlider.majorTickSpacing = 2
        glowRadiusSlider.minorTickSpacing = 1
        glowRadiusSlider.paintTicks = true
        glowRadiusSlider.paintLabels = true

        // 发光强度滑块
        glowIntensitySlider.majorTickSpacing = 20
        glowIntensitySlider.minorTickSpacing = 10
        glowIntensitySlider.paintTicks = true
        glowIntensitySlider.paintLabels = true

        // 模糊半径滑块
        blurRadiusSlider.majorTickSpacing = 1
        blurRadiusSlider.paintTicks = true
        blurRadiusSlider.paintLabels = true

        // 动画速度滑块
        animationSpeedSlider.majorTickSpacing = 2000
        animationSpeedSlider.minorTickSpacing = 100
        animationSpeedSlider.paintTicks = true
        animationSpeedSlider.paintLabels = true
        animationSpeedSlider.isEnabled = settings.animationEnabled

        // 为主要设置滑块添加实时更新监听器
        glowIntensitySlider.addChangeListener {
            if (enabledCheckBox.isSelected && !glowIntensitySlider.valueIsAdjusting) {
                applyGlowEffectImmediately()
            }
        }

        animationCheckBox.addActionListener {
            animationSpeedSlider.isEnabled = animationCheckBox.isSelected
            print("启用动画开关:" + animationCheckBox.isSelected)
            if (animationCheckBox.isSelected) {
                applyGlowEffectImmediately()
            }
        }
    }

    private fun setupColorChooser() {
        updateColorButtonAppearance()

        glowColorPanel.addActionListener {
            val newColor = JColorChooser.showDialog(
                mainPanel, "选择发光颜色", selectedColor
            )

            if (newColor != null) {
                selectedColor = newColor
                updateColorButtonAppearance()
                // 颜色变化时立即应用效果
                if (enabledCheckBox.isSelected) {
                    applyGlowEffectImmediately()
                }
            }
        }
    }

    private fun updateColorButtonAppearance() {
        glowColorPanel.background = selectedColor
        glowColorPanel.text = String.format("#%06X", selectedColor.rgb and 0xFFFFFF)
        glowColorPanel.foreground = if (isColorDark(selectedColor)) Color.WHITE else Color.BLACK
    }

    private fun isColorDark(color: Color): Boolean {
        val luminance = 0.2126 * color.red + 0.7152 * color.green + 0.0722 * color.blue
        return luminance < 128
    }

    private fun addLabelAndComponent(
        panel: JPanel, gbc: GridBagConstraints, row: Int, labelText: String, component: JComponent
    ) {
        gbc.gridy = row
        gbc.gridx = 0
        gbc.gridwidth = 1
        gbc.anchor = GridBagConstraints.WEST
        panel.add(JBLabel(labelText), gbc)

        gbc.gridx = 1
        gbc.fill = GridBagConstraints.HORIZONTAL
        gbc.weightx = 1.0
        panel.add(component, gbc)
        gbc.weightx = 0.0
        gbc.fill = GridBagConstraints.NONE
    }

    private fun createSyntaxElementsPanel(): JPanel {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints()
        gbc.insets = JBUI.insets(2, 10, 2, 2)
        gbc.anchor = GridBagConstraints.WEST

        val checkBoxes = listOf(
            keywordsCheckBox, stringsCheckBox, commentsCheckBox, numbersCheckBox, classesCheckBox, methodsCheckBox
        )

        checkBoxes.forEachIndexed { index, checkBox ->
            gbc.gridx = index % 3
            gbc.gridy = index / 3
            panel.add(checkBox, gbc)
        }

        return panel
    }

    /**
     * 创建独立颜色配置面板
     */
    private fun createIndependentColorPanel(): JPanel {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints()
        gbc.insets = JBUI.insets(2, 10, 2, 5)
        gbc.anchor = GridBagConstraints.WEST

        // 初始化颜色选择器
        selectedKeywordColor = settings.keywordColor
        selectedStringColor = settings.stringColor
        selectedCommentColor = settings.commentColor
        selectedNumberColor = settings.numberColor
        selectedClassColor = settings.classColor
        selectedMethodColor = settings.methodColor

//        setupIndependentColorButtons()

        val colorButtons = listOf(
            Triple(keywordColorPanel, "关键字:", 0),
            Triple(stringColorPanel, "字符串:", 1),
            Triple(commentColorPanel, "注释:", 2),
            Triple(numberColorPanel, "数字:", 3),
            Triple(classColorPanel, "类名:", 4),
            Triple(methodColorPanel, "方法名:", 5)
        )

        colorButtons.forEach { (button, label, index) ->
            gbc.gridx = (index % 3) * 2
            gbc.gridy = index / 3
            panel.add(JBLabel(label), gbc)

            gbc.gridx = (index % 3) * 2 + 1
            gbc.fill = GridBagConstraints.HORIZONTAL
            gbc.weightx = 1.0
            panel.add(button, gbc)
            gbc.weightx = 0.0
            gbc.fill = GridBagConstraints.NONE
        }

        return panel
    }

    /**
     * 设置独立颜色按钮
     */
    private fun setupIndependentColorButtons() {
        updateIndependentColorButtonAppearance()

        // 关键字颜色
        keywordColorPanel.addActionListener {
            chooseAndUpdateColor("选择关键字颜色", selectedKeywordColor) { color ->
                selectedKeywordColor = color
                updateIndependentColorButtonAppearance()
                if (enabledCheckBox.isSelected && useIndependentColorsCheckBox.isSelected) {
                    applyGlowEffectImmediately()
                }
            }
        }

        // 字符串颜色
        stringColorPanel.addActionListener {
            chooseAndUpdateColor("选择字符串颜色", selectedStringColor) { color ->
                selectedStringColor = color
                updateIndependentColorButtonAppearance()
                if (enabledCheckBox.isSelected && useIndependentColorsCheckBox.isSelected) {
                    applyGlowEffectImmediately()
                }
            }
        }

        // 注释颜色
        commentColorPanel.addActionListener {
            chooseAndUpdateColor("选择注释颜色", selectedCommentColor) { color ->
                selectedCommentColor = color
                updateIndependentColorButtonAppearance()
                if (enabledCheckBox.isSelected && useIndependentColorsCheckBox.isSelected) {
                    applyGlowEffectImmediately()
                }
            }
        }

        // 数字颜色
        numberColorPanel.addActionListener {
            chooseAndUpdateColor("选择数字颜色", selectedNumberColor) { color ->
                selectedNumberColor = color
                updateIndependentColorButtonAppearance()
                if (enabledCheckBox.isSelected && useIndependentColorsCheckBox.isSelected) {
                    applyGlowEffectImmediately()
                }
            }
        }

        // 类名颜色
        classColorPanel.addActionListener {
            chooseAndUpdateColor("选择类名颜色", selectedClassColor) { color ->
                selectedClassColor = color
                updateIndependentColorButtonAppearance()
                if (enabledCheckBox.isSelected && useIndependentColorsCheckBox.isSelected) {
                    applyGlowEffectImmediately()
                }
            }
        }

        // 方法名颜色
        methodColorPanel.addActionListener {
            chooseAndUpdateColor("选择方法名颜色", selectedMethodColor) { color ->
                selectedMethodColor = color
                updateIndependentColorButtonAppearance()
                if (enabledCheckBox.isSelected && useIndependentColorsCheckBox.isSelected) {
                    applyGlowEffectImmediately()
                }
            }
        }
    }

    /**
     * 选择和更新颜色
     */
    private fun chooseAndUpdateColor(title: String, currentColor: Color, onColorSelected: (Color) -> Unit) {
        val newColor = JColorChooser.showDialog(mainPanel, title, currentColor)
        if (newColor != null) {
            onColorSelected(newColor)
        }
    }

    /**
     * 更新独立颜色按钮外观
     */
    private fun updateIndependentColorButtonAppearance() {
        updateColorButtonAppearance(keywordColorPanel, selectedKeywordColor)
        updateColorButtonAppearance(stringColorPanel, selectedStringColor)
        updateColorButtonAppearance(commentColorPanel, selectedCommentColor)
        updateColorButtonAppearance(numberColorPanel, selectedNumberColor)
        updateColorButtonAppearance(classColorPanel, selectedClassColor)
        updateColorButtonAppearance(methodColorPanel, selectedMethodColor)
    }

    /**
     * 更新单个颜色按钮外观
     */
    private fun updateColorButtonAppearance(button: JButton, color: Color) {
        button.background = color
        button.text = String.format("#%06X", color.rgb and 0xFFFFFF)
        button.foreground = if (isColorDark(color)) Color.WHITE else Color.BLACK
    }

    private fun createButtonPanel(): JPanel {
        val panel = JPanel(BorderLayout())

        val previewButton = JButton("应用效果")
        previewButton.addActionListener {
            applySettingsAndPreview()
        }

        val resetButton = JButton("重置默认")
        resetButton.addActionListener {
            resetToDefaults()
        }


        val buttonPanel = JPanel()
        buttonPanel.add(previewButton)
        buttonPanel.add(resetButton)

        panel.add(buttonPanel, BorderLayout.NORTH)
        return panel
    }

    private fun updateComponentsState() {
        val enabled = enabledCheckBox.isSelected
        val independentColors = useIndependentColorsCheckBox.isSelected

        glowRadiusSlider.isEnabled = enabled
        glowIntensitySlider.isEnabled = enabled
        glowColorPanel.isEnabled = enabled && !independentColors
        blurRadiusSlider.isEnabled = enabled

        keywordsCheckBox.isEnabled = enabled
        stringsCheckBox.isEnabled = enabled
        commentsCheckBox.isEnabled = enabled
        numbersCheckBox.isEnabled = enabled
        classesCheckBox.isEnabled = enabled
        methodsCheckBox.isEnabled = enabled

        animationCheckBox.isEnabled = enabled
        animationSpeedSlider.isEnabled = enabled && animationCheckBox.isSelected

        // 独立颜色设置
        useIndependentColorsCheckBox.isEnabled = enabled
        keywordColorPanel.isEnabled = enabled && independentColors
        stringColorPanel.isEnabled = enabled && independentColors
        commentColorPanel.isEnabled = enabled && independentColors
        numberColorPanel.isEnabled = enabled && independentColors
        classColorPanel.isEnabled = enabled && independentColors
        methodColorPanel.isEnabled = enabled && independentColors

        // 颜色效果增强
        colorBrightnessSlider.isEnabled = enabled && independentColors
        colorSaturationSlider.isEnabled = enabled && independentColors
        enableColorPulseCheckBox.isEnabled = enabled
        pulseIntensitySlider.isEnabled = enabled && enableColorPulseCheckBox.isSelected
    }

    private fun applySettingsAndPreview() {
        // 应用当前设置
        apply()

        // 刷新所有编辑器的发光效果
        FontGlowManager.refreshGlowEffects()

        JOptionPane.showMessageDialog(
            mainPanel, "发光效果已应用到所有打开的编辑器！", "预览效果", JOptionPane.INFORMATION_MESSAGE
        )
    }

    /**
     * 立即应用发光效果（与预览按钮功能一致）
     */
    private fun applyGlowEffectImmediately() {
        // 应用当前设置
        apply()
        // 刷新所有编辑器的发光效果
        FontGlowManager.refreshGlowEffects()
    }


    private fun resetToDefaults() {
        enabledCheckBox.isSelected = false
        glowRadiusSlider.value = 3
        glowIntensitySlider.value = 80 // SynthWave风格默认更高强度
        selectedColor = Color.decode("#FF1493") // SynthWave风格默认粉色
        updateColorButtonAppearance()
        blurRadiusSlider.value = 2

        keywordsCheckBox.isSelected = true
        stringsCheckBox.isSelected = true
        commentsCheckBox.isSelected = true // SynthWave风格含注释发光
        numbersCheckBox.isSelected = true
        classesCheckBox.isSelected = true
        methodsCheckBox.isSelected = true

        animationCheckBox.isSelected = true // SynthWave风格默认启用动画
        animationSpeedSlider.value = 2000 // 更慢的动画速度

        updateComponentsState()
    }

    override fun isModified(): Boolean {
        return enabledCheckBox.isSelected != settings.isEnabled || glowRadiusSlider.value != settings.glowRadius || (glowIntensitySlider.value / 100.0f) != settings.glowIntensity || selectedColor != settings.glowColor || blurRadiusSlider.value != settings.blurRadius || keywordsCheckBox.isSelected != settings.enableForKeywords || stringsCheckBox.isSelected != settings.enableForStrings || commentsCheckBox.isSelected != settings.enableForComments || numbersCheckBox.isSelected != settings.enableForNumbers || classesCheckBox.isSelected != settings.enableForClasses || methodsCheckBox.isSelected != settings.enableForMethods || animationCheckBox.isSelected != settings.animationEnabled || animationSpeedSlider.value != settings.animationSpeed || useIndependentColorsCheckBox.isSelected != settings.useIndependentColors || selectedKeywordColor != settings.keywordColor || selectedStringColor != settings.stringColor || selectedCommentColor != settings.commentColor || selectedNumberColor != settings.numberColor || selectedClassColor != settings.classColor || selectedMethodColor != settings.methodColor || (colorBrightnessSlider.value / 100.0f) != settings.colorBrightness || (colorSaturationSlider.value / 100.0f) != settings.colorSaturation || enableColorPulseCheckBox.isSelected != settings.enableColorPulse || (pulseIntensitySlider.value / 100.0f) != settings.pulseIntensity
    }

    override fun apply() {
        settings.isEnabled = enabledCheckBox.isSelected
        settings.glowRadius = glowRadiusSlider.value
        settings.glowIntensity = glowIntensitySlider.value / 100.0f
        settings.glowColor = selectedColor
        settings.blurRadius = blurRadiusSlider.value

        settings.enableForKeywords = keywordsCheckBox.isSelected
        settings.enableForStrings = stringsCheckBox.isSelected
        settings.enableForComments = commentsCheckBox.isSelected
        settings.enableForNumbers = numbersCheckBox.isSelected
        settings.enableForClasses = classesCheckBox.isSelected
        settings.enableForMethods = methodsCheckBox.isSelected

        settings.animationEnabled = animationCheckBox.isSelected
        settings.animationSpeed = animationSpeedSlider.value

        // 独立颜色配置
        settings.useIndependentColors = useIndependentColorsCheckBox.isSelected
        settings.keywordColor = selectedKeywordColor
        settings.stringColor = selectedStringColor
        settings.commentColor = selectedCommentColor
        settings.numberColor = selectedNumberColor
        settings.classColor = selectedClassColor
        settings.methodColor = selectedMethodColor

        // 颜色效果增强
        settings.colorBrightness = colorBrightnessSlider.value / 100.0f
        settings.colorSaturation = colorSaturationSlider.value / 100.0f
        settings.enableColorPulse = enableColorPulseCheckBox.isSelected
        settings.pulseIntensity = pulseIntensitySlider.value / 100.0f
    }

    override fun reset() {
        enabledCheckBox.isSelected = settings.isEnabled
        glowRadiusSlider.value = settings.glowRadius
        glowIntensitySlider.value = (settings.glowIntensity * 100).toInt()
        selectedColor = settings.glowColor
        updateColorButtonAppearance()
        blurRadiusSlider.value = settings.blurRadius

        keywordsCheckBox.isSelected = settings.enableForKeywords
        stringsCheckBox.isSelected = settings.enableForStrings
        commentsCheckBox.isSelected = settings.enableForComments
        numbersCheckBox.isSelected = settings.enableForNumbers
        classesCheckBox.isSelected = settings.enableForClasses
        methodsCheckBox.isSelected = settings.enableForMethods

        animationCheckBox.isSelected = settings.animationEnabled
        animationSpeedSlider.value = settings.animationSpeed

        // 独立颜色配置
        useIndependentColorsCheckBox.isSelected = settings.useIndependentColors
        selectedKeywordColor = settings.keywordColor
        selectedStringColor = settings.stringColor
        selectedCommentColor = settings.commentColor
        selectedNumberColor = settings.numberColor
        selectedClassColor = settings.classColor
        selectedMethodColor = settings.methodColor
        updateIndependentColorButtonAppearance()

        // 颜色效果增强
        colorBrightnessSlider.value = (settings.colorBrightness * 100).toInt()
        colorSaturationSlider.value = (settings.colorSaturation * 100).toInt()
        enableColorPulseCheckBox.isSelected = settings.enableColorPulse
        pulseIntensitySlider.value = (settings.pulseIntensity * 100).toInt()

        updateComponentsState()
    }
}