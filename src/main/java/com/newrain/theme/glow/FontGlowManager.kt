package com.newrain.theme.glow

import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.event.EditorFactoryEvent
import com.intellij.openapi.editor.event.EditorFactoryListener
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.TextEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import java.util.concurrent.ConcurrentHashMap
import javax.swing.Timer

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
 * 字体发光效果管理器（实时版本）
 * 负责管理所有编辑器的实时发光效果
 */
class FontGlowManager : ProjectActivity {

    companion object {
        private val renderers = ConcurrentHashMap<Editor, FontGlowRenderer>()
        private val logger = thisLogger()

        /**
         * 为所有打开的编辑器应用发光效果
         */
        fun applyGlowToAllEditors() {
            val fontGlowManager = FontGlowRenderer()

            EditorFactory.getInstance().allEditors.forEach { editor ->
                if (fontGlowManager.isEditorOpenAndValid(editor)) {
                    applyGlowToEditor(editor)
                }
            }
        }

        /**
         * 为特定编辑器应用发光效果（实时版本）
         */
        fun applyGlowToEditor(editor: Editor) {
            // 检查设置状态
            val settings = FontGlowSettingsState.getInstance()
            if (!settings.isEnabled) {
                return
            }

            // 检查编辑器状态
            if (editor.isDisposed) {
                logger.warn("Cannot apply glow to disposed editor")
                return
            }

            logger.info("Applying glow effect to editor")

            // 获取或创建渲染器
            val renderer = renderers.computeIfAbsent(editor) {
                FontGlowRenderer()
            }

            // 应用发光效果
            renderer.applyGlowEffect(editor)

            logger.info("Glow effect applied successfully")
        }

        /**
         * 移除所有编辑器的发光效果（实时版本）
         */
        fun removeGlowFromAllEditors() {
            renderers.values.forEach { renderer ->
                renderer.dispose() // 释放资源
            }
            renderers.clear()
        }

        /**
         * 移除特定编辑器的发光效果（实时版本）
         */
        fun removeGlowFromEditor(editor: Editor) {
            val renderer = renderers[editor]
            if (renderer == null) {
                renderer?.removeGlowEffect(editor)
                renderers.remove(editor)
            }
            val fontGlowManager = FontGlowRenderer()
            fontGlowManager.removeGlowEffect(editor)


        }

        /**
         * 刷新发光效果（配置更改后调用）
         */
        fun refreshGlowEffects() {
            val settings = FontGlowSettingsState.getInstance()
            if (settings.isEnabled) { // 如果启用了发光效果
                applyGlowToAllEditors()
            } else {
                removeGlowFromAllEditors()
                EditorFactory.getInstance().allEditors.forEach { editor ->
                    removeGlowFromEditor(editor)
                }
            }
        }

        /**
         * 为当前活跃的编辑器应用发光效果（专门用于标签页切换）
         */
        fun applyGlowToActiveEditor(project: Project) {
            val settings = FontGlowSettingsState.getInstance()
            if (!settings.isEnabled) return

            try {
                val fileEditorManager = FileEditorManager.getInstance(project)
                val selectedEditor = fileEditorManager.selectedEditor

                selectedEditor?.let { editor ->
                    if (editor is TextEditor) {
                        logger.info("Applying glow to active editor")
                        applyGlowToEditor(editor.editor)
                    }
                }
            } catch (e: Exception) {
                logger.warn("Failed to apply glow to active editor", e)
            }
        }

        /**
         * 延迟应用发光效果（用于处理编辑器初始化延迟的情况）
         */
        fun applyGlowWithDelay(editor: Editor, delayMs: Long = 100) {
            Timer(delayMs.toInt()) {
                if (!editor.isDisposed) {
                    applyGlowToEditor(editor)
                }
            }.apply {
                isRepeats = false
                start()
            }
        }
    }

    override suspend fun execute(project: Project) {
        // 注册编辑器工厂监听器（监听编辑器创建和释放）
        logger.info("Registering editor factory listener")
        val editorFactoryListener = object : EditorFactoryListener {
            override fun editorCreated(event: EditorFactoryEvent) {
                val editor = event.editor
                val settings = FontGlowSettingsState.Companion.getInstance()
                if (settings.isEnabled) {
                    // 使用延迟应用确保编辑器完全初始化
                    applyGlowWithDelay(editor, 50)
                }
            }

            override fun editorReleased(event: EditorFactoryEvent) {
                // 编辑器释放时清理发光效果
                removeGlowFromEditor(event.editor)
            }
        }

        EditorFactory.getInstance().addEditorFactoryListener(editorFactoryListener, project)

        // 初始化 Tab 事件管理器
        val tabEventManager = TabEventManager(project)
        tabEventManager.initialize()

        // 为当前已打开的编辑器应用发光效果
        val settings = FontGlowSettingsState.Companion.getInstance()
        if (settings.isEnabled) {
            applyGlowToAllEditors()
            // 特别为当前活跃的编辑器应用发光效果
            applyGlowToActiveEditor(project)
        }
    }
}