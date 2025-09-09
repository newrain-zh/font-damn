package com.newrain.theme.glow

import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ex.ToolWindowManagerListener
import com.intellij.openapi.project.Project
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
 * 工具窗口 Tab 监听器
 * 监听工具窗口（如Project、Terminal、Console等）的显示和隐藏事件
 */
class ToolWindowTabListener(private val project: Project) : ToolWindowManagerListener {
    
    private val logger = thisLogger()
    
    /**
     * 当工具窗口 Tab 显示时触发
     */
    override fun toolWindowShown(toolWindow: ToolWindow) {
        if (project.isDisposed) return
        
        logger.info("工具窗口 Tab 显示：${toolWindow.id}")
        
        val settings = FontGlowSettingsState.getInstance()
        if (settings.isEnabled) {
            // 工具窗口显示时，可能需要重新应用主编辑器的发光效果
            // 确保主编辑器区域的发光效果不受影响
            FontGlowManager.applyGlowToActiveEditor(project)
        }
    }

}