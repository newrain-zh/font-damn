# Font-Damn

一个为 IntelliJ IDEA 平台开发的字体发光效果插件，为代码编辑器中的文本添加炫酷的发光效果。

## 功能特性

- 🌟 为代码编辑器中的文本添加自定义发光效果
- 🎨 支持多种语法元素的独立颜色设置：
    - 关键字发光
    - 字符串发光
    - 注释发光
    - 数字发光
    - 类名发光
    - 方法名发光
- ⚙️ 可自定义发光颜色和强度
- 🎞️ 支持动画效果，让发光更加生动
- 🎛️ 灵活的配置选项，可根据个人喜好调整

## 安装

### 从插件市场安装（推荐）

1. 打开 IntelliJ IDEA
2. 进入 `Settings/Preferences` → `Plugins`
3. 搜索 "Font-Damn"
4. 点击 `Install` 并重启 IDE

### 手动安装

1. 从 [Releases](https://github.com/your-username/font-damn/releases) 页面下载最新版本的 `.zip` 文件
2. 打开 IntelliJ IDEA
3. 进入 `Settings/Preferences` → `Plugins`
4. 点击齿轮图标 → `Install Plugin from Disk...`
5. 选择下载的 `.zip` 文件
6. 重启 IDE

## 使用方法

1. 安装插件后重启 IntelliJ IDEA
2. 进入 `Settings/Preferences` → `Appearance & Behavior` → `Font Damn Settings`
3. 启用发光效果
4. 配置各种语法元素的发光颜色和设置
5. 应用设置并享受炫酷的发光效果

## 配置选项

- **启用发光效果**: 全局开关，控制是否启用发光效果
- **发光颜色**: 为不同语法元素设置独立的发光颜色
- **动画效果**: 启用/禁用动画，调节动画速度
- **元素特定设置**: 可以为关键字、字符串、注释、数字、类名和方法名分别启用或禁用发光效果

## 截图

![插件效果截图](screenshots/example.png)
*发光效果示例*

## 开发

### 构建项目

```bash
# 克隆项目
git clone https://github.com/your-username/font-damn.git
cd font-damn

# 构建插件
./gradlew buildPlugin

# 运行 IDE 进行测试
./gradlew runIde
```


### 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/newrain/theme/glow/
│   │       ├── FontGlowManager.kt      # 发光效果管理器
│   │       ├── FontGlowRenderer.kt     # 发光效果渲染器
│   │       ├── FontGlowSettingsState.kt # 设置状态管理
│   │       └── FontGlowConfigurable.kt # 配置界面
│   └── resources/
│       ├── META-INF/
│       │   └── plugin.xml              # 插件配置文件
│       └── colorSchemes/
└── test/                               # 测试代码
```


## 贡献

欢迎提交 Issue 和 Pull Request 来帮助改进这个插件！

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some amazing feature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 许可证

本项目采用 Apache License 2.0 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 致谢

- 感谢 JetBrains 提供的 IntelliJ Platform
- 受到各种代码美化插件的启发

## 支持的 IDE

- IntelliJ IDEA
- Android Studio
- 其他基于 IntelliJ Platform 的 IDE

---

**注意**: 这是一个实验性插件，可能会对编辑器性能产生影响。如果遇到性能问题，请尝试降低动画速度或禁用部分元素的发光效果。