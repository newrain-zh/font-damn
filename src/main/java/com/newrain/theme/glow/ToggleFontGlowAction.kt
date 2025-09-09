package com.newrain.theme.glow

import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAware
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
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
 * 快速切换字体发光效果的动作
 */
class ToggleFontGlowAction : AnAction(), DumbAware {
    
    override fun actionPerformed(e: AnActionEvent) {
        val settings = FontGlowSettingsState.getInstance()
        
        // 切换发光效果状态
        settings.isEnabled = !settings.isEnabled
        
        // 应用或移除发光效果
        if (settings.isEnabled) {
            FontGlowManager.applyGlowToAllEditors()
        } else {
            FontGlowManager.removeGlowFromAllEditors()
        }
        
        // 显示通知
        val project = e.project
        if (project != null) {
            val message = if (settings.isEnabled) {
                "字体发光效果已启用 ✨"
            } else {
                "字体发光效果已禁用"
            }
            
            NotificationGroupManager.getInstance()
                .getNotificationGroup("Font Glow")
                .createNotification(
                    "发光效果切换",
                    message,
                    NotificationType.INFORMATION
                )
                .notify(project)
        }
    }
    
    override fun update(e: AnActionEvent) {
        val settings = FontGlowSettingsState.getInstance()
        
        // 更新动作的显示文本
        e.presentation.text = if (settings.isEnabled) {
            "禁用字体发光效果"
        } else {
            "启用字体发光效果"
        }
        
        e.presentation.description = "快速切换编辑器字体发光效果"
        
        // 设置图标状态（可选）
        e.presentation.icon = if (settings.isEnabled) {
            AllIcons.General.Locate
        } else {
            null // 或者使用其他可用的图标
        }
    }
}