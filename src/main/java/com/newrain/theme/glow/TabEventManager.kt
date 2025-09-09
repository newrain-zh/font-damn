package com.newrain.theme.glow

import com.intellij.openapi.project.Project
import com.intellij.openapi.fileEditor.FileEditorManagerListener
import com.intellij.openapi.wm.ex.ToolWindowManagerListener
import com.intellij.openapi.diagnostic.thisLogger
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
 * Tab 事件管理器
 * 统一管理所有与 tab 相关的事件监听和处理
 */
class TabEventManager(private val project: Project) {
    
    private val logger = thisLogger()
    private var tabSelectionListener: TabSelectionListener? = null
    private var toolWindowTabListener: ToolWindowTabListener? = null
    
    /**
     * 初始化所有 tab 事件监听器
     */
    fun initialize() {
        if (project.isDisposed) {
            logger.warn("Project is disposed, cannot initialize tab event manager")
            return
        }
        
        logger.info("Initializing tab event manager")
        
        // 注册编辑器 tab 选择监听器
        registerEditorTabListener()
        
        // 注册工具窗口 tab 监听器
        registerToolWindowTabListener()
        
        logger.info("Tab event manager initialized successfully")
    }
    
    /**
     * 注册编辑器 tab 选择监听器
     */
    private fun registerEditorTabListener() {
        try {
            val connection = project.messageBus.connect()
            tabSelectionListener = TabSelectionListener()
            connection.subscribe(FileEditorManagerListener.FILE_EDITOR_MANAGER, tabSelectionListener!!)
            
            logger.info("Editor tab selection listener registered")
        } catch (e: Exception) {
            logger.error("Failed to register editor tab selection listener", e)
        }
    }
    
    /**
     * 注册工具窗口 tab 监听器
     */
    private fun registerToolWindowTabListener() {
        try {
            val connection = project.messageBus.connect()
            toolWindowTabListener = ToolWindowTabListener(project)
            connection.subscribe(ToolWindowManagerListener.TOPIC, toolWindowTabListener!!)
            
            logger.info("Tool window tab listener registered")
        } catch (e: Exception) {
            logger.error("Failed to register tool window tab listener", e)
        }
    }
    
    /**
     * 手动触发当前活跃 tab 的发光效果应用
     */
    fun applyGlowToCurrentTab() {
        if (project.isDisposed) return
        
        val settings = FontGlowSettingsState.getInstance()
        if (settings.isEnabled) {
            FontGlowManager.applyGlowToActiveEditor(project)
            logger.info("Manually applied glow to current active tab")
        }
    }
    
    /**
     * 刷新所有 tab 的发光效果
     */
    fun refreshAllTabGlowEffects() {
        if (project.isDisposed) return
        
        FontGlowManager.refreshGlowEffects()
        logger.info("Refreshed glow effects for all tabs")
    }
    
    /**
     * 获取当前监听器的状态信息
     */
    fun getListenerStatus(): Map<String, Boolean> {
        return mapOf(
            "tabSelectionListener" to (tabSelectionListener != null),
            "toolWindowTabListener" to (toolWindowTabListener != null),
            "projectDisposed" to project.isDisposed
        )
    }
    
    /**
     * 清理资源
     */
    fun dispose() {
        tabSelectionListener = null
        toolWindowTabListener = null
        logger.info("Tab event manager disposed")
    }
}