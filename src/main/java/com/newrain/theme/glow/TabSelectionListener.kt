package com.newrain.theme.glow

import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.fileEditor.*
import com.intellij.openapi.vfs.VirtualFile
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
 * Tab 页选择事件监听器
 * 专门用于监听和处理 tab 页的选择切换事件
 */
class TabSelectionListener: FileEditorManagerListener {
    
    private val logger = thisLogger()
    
    /**
     * 当 tab 页选择发生变化时触发
     * 包括：点击切换 tab、快捷键切换 tab、程序化切换等
     */
    override fun selectionChanged(event: FileEditorManagerEvent) {

        val settings = FontGlowSettingsState.getInstance()
        if (!settings.isEnabled) {
            logger.debug("Font glow is disabled, skipping tab selection handling")
            return
        }
        
        logger.info("Tab selection changed - applying glow effect")
        
        // 处理新选中的 tab
        event.newEditor?.let { newEditor ->
            handleTabSelection(newEditor, event.newFile)
        }
        
        // 可选：处理之前选中的 tab（如果需要清理效果或做特殊处理）
        event.oldEditor?.let { oldEditor ->
            handleTabDeselection(oldEditor, event.oldFile)
        }
    }
    
    /**
     * 处理 tab 页被选中的事件
     */
    private fun handleTabSelection(editor: FileEditor, file: VirtualFile?) {
        if (editor is TextEditor) {
            val textEditor = editor.editor
            
            if (textEditor.isDisposed) {
                logger.warn("Text editor is disposed, cannot apply glow effect")
                return
            }
            
            logger.info("Applying glow to selected tab: ${file?.name ?: "unknown"}")
            // TODO:
            FontGlowManager.removeGlowFromEditor(textEditor)
            // 立即应用发光效果（tab 切换时编辑器已完全初始化）
            FontGlowManager.applyGlowToEditor(textEditor)
            
            // 记录 tab 选择事件
            logTabSelection(file)
        } else {
            logger.debug("Selected editor is not a text editor: ${editor::class.simpleName}")
        }
    }
    
    /**
     * 处理 tab 页被取消选中的事件
     */
    private fun handleTabDeselection(@Suppress("UNUSED_PARAMETER") editor: FileEditor, file: VirtualFile?) {
        // 目前保留之前 tab 的发光效果
        // 如果需要清理或做特殊处理，可以在这里实现
        logger.debug("Tab deselected: ${file?.name ?: "unknown"}")
        
        // 示例：如果需要清理之前 tab 的发光效果（可选）
        // if (editor is TextEditor) {
        //     FontGlowManager.removeGlowFromEditor(editor.editor)
        // }
    }
    
    /**
     * 记录 tab 选择事件的详细信息
     */
    private fun logTabSelection(file: VirtualFile?) {
        if (file != null) {
            logger.info("Tab selected - File: ${file.name}, Path: ${file.path}, Type: ${file.fileType.name}")
        } else {
            logger.info("Tab selected - No file information available")
        }
    }
    
    /**
     * 文件打开事件处理
     * 当新文件在 tab 中打开时触发
     */
    override fun fileOpened(source: FileEditorManager, file: VirtualFile) {
        val settings = FontGlowSettingsState.getInstance()
        if (!settings.isEnabled) return
        
        logger.info("New tab opened for file: ${file.name}")
        
        // 获取与该文件关联的所有文本编辑器
        source.getEditors(file).filterIsInstance<TextEditor>().forEach { textEditor ->
            val editor = textEditor.editor
            
            // 使用延迟应用确保文件内容已加载
            Timer(100) {
                if (!editor.isDisposed) {
                    FontGlowManager.applyGlowToEditor(editor)
                    logger.info("Glow effect applied to newly opened tab: ${file.name}")
                }
            }.apply {
                isRepeats = false
                start()
            }
        }
    }
    
    /**
     * 文件关闭事件处理
     * 当 tab 被关闭时触发
     */
    override fun fileClosed(source: FileEditorManager, file: VirtualFile) {
        logger.info("Tab closed for file: ${file.name}")
        
        // 清理与已关闭文件相关的发光效果
        source.getEditors(file).filterIsInstance<TextEditor>().forEach { textEditor ->
            FontGlowManager.removeGlowFromEditor(textEditor.editor)
        }
    }
}