# Intelligent Translation — JetBrains 划词翻译插件

一个轻量级的 JetBrains IDE 划词翻译插件，支持在编辑器中选中文本后快速翻译，翻译结果通过 JCEF 弹窗展示。

## 功能特性

- 编辑器内选中文本，一键翻译
- 支持自动检测源语言
- JCEF 富文本弹窗展示翻译结果
- 一键复制翻译结果到剪贴板
- 支持右键菜单和快捷键两种触发方式
- 兼容所有 JetBrains IDE（IntelliJ IDEA、GoLand、PyCharm、WebStorm 等）

## 环境要求

- **JDK**：17+
- **Gradle**：通过 Gradle Wrapper 管理，无需手动安装
- **IDE 兼容**：IntelliJ Platform 2024.1+（Build 241 ~ 251.*）

## 项目结构

```
src/main/
├── kotlin/com/github/intellitranslate/
│   ├── action/TranslateAction.kt            # 划词翻译 Action（入口）
│   ├── service/YoudaoTranslateService.kt    # 有道 API 翻译服务
│   ├── ui/TranslationPopup.kt              # JCEF 翻译弹窗
│   └── settings/
│       ├── TranslateSettings.kt            # 持久化配置（应用ID/密钥）
│       └── TranslateSettingsConfigurable.kt # Settings 页面 UI
└── resources/
    ├── META-INF/plugin.xml                  # 插件描述文件
    └── html/
        ├── style.css                        # 弹窗样式
        └── script.js                        # 弹窗交互逻辑
```

## 编译打包

```bash
# 编译
./gradlew build

# 打包插件（输出到 build/distributions/intelligent-translation-1.0.0.zip）
./gradlew buildPlugin

# 启动沙箱 IDE 调试
./gradlew runIde
```

> 如果默认 JDK 版本低于 17，需要指定 JAVA_HOME：
> ```bash
> JAVA_HOME=/path/to/jdk17 ./gradlew build
> ```

## 安装方式

1. 执行 `./gradlew buildPlugin` 生成插件包
2. 打开 IDE，进入 **Settings > Plugins > ⚙️ > Install Plugin from Disk...**
3. 选择 `build/distributions/intelligent-translation-1.0.0.zip`
4. 重启 IDE

## 使用方式

### 1. 配置有道 API 密钥

进入 **Settings > Tools > Intelligent Translation**，填写：

- **应用ID**：有道智云应用 ID（AppKey）
- **应用密钥**：有道智云应用密钥（AppSecret）

> 密钥申请地址：https://ai.youdao.com

### 2. 翻译文本

在编辑器中选中需要翻译的文本，通过以下任一方式触发：

- 快捷键：**Ctrl + Shift + T**
- 右键菜单：**Translate Selection**

翻译结果将在选中文本附近弹窗展示，支持一键复制。

## 工作原理

```
用户选中文本 → TranslateAction 捕获选中内容
       ↓
后台线程调用 YoudaoTranslateService
       ↓
构造签名参数，POST 请求有道 OpenAPI（https://openapi.youdao.com/api）
       ↓
解析 JSON 响应，封装为 TranslationResult
       ↓
EDT 线程创建 TranslationPopup（JCEF 弹窗）
       ↓
内联 HTML/CSS/JS + 翻译数据 JSON，通过 JBCefBrowser.loadHTML() 渲染
       ↓
JBCefJSQuery 桥接 JS↔Kotlin 通信（关闭弹窗、复制到剪贴板）
```

### 有道 API 签名算法

```
sign = SHA256(appKey + input + salt + curtime + appSecret)

input 规则：
  - 若文本长度 > 20：取前10位 + 文本长度 + 后10位
  - 否则：取原文
```

### 关键技术点

| 技术 | 说明 |
|------|------|
| JCEF (JBCefBrowser) | JetBrains 内置 Chromium，用于渲染 HTML 翻译弹窗 |
| JBCefJSQuery | JS→Kotlin 通信桥梁，实现关闭弹窗和复制剪贴板 |
| PersistentStateComponent | IntelliJ 持久化框架，保存用户配置到本地 XML |
| Kotlin UI DSL | IntelliJ 声明式 UI 构建 Settings 页面 |
| executeOnPooledThread | 后台线程执行网络请求，避免阻塞 UI |

## 技术栈

- **语言**：Kotlin 1.9.22
- **构建**：Gradle 8.6 (Wrapper) + gradle-intellij-plugin 1.17.2
- **平台**：IntelliJ Platform SDK 2024.1
- **前端**：HTML/CSS/JavaScript (JCEF)
- **依赖**：Gson 2.10.1（JSON 解析）
