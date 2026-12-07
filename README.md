# DailyHot / 今日热榜

本地优先的安卓热榜应用，聚合微博、百度、抖音、今日头条和 B站，支持每日快照、历史查询、收藏、备注、可配置 AI 模型、摘要和问答。

## 功能

- 今日五大平台热榜
- 每日自动快照与历史日期浏览
- 热榜新闻收藏、搜索和个人备注
- OpenAI-compatible 模型配置与连接测试
- 单条新闻 AI 摘要
- 基于今日、历史日期或收藏上下文的 AI 问答
- 本地 ZIP 备份、密码加密和换机导入
- 不接入 Obsidian、不依赖自建服务器

## 构建

环境要求：

- JDK 17
- Android SDK 35
- Android Build Tools 35.0.0

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot'
$env:ANDROID_HOME='D:\Android\Sdk'
$env:ANDROID_SDK_ROOT='D:\Android\Sdk'
.\gradlew.bat testDebugUnitTest assembleDebug
```

APK 输出：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## AI 配置

在“设置”中填写：

- Base URL，例如 `https://api.openai.com/v1/`
- API Key
- 模型名称
- Temperature
- 最大输出 Token

API Key 使用 Android Keystore 加密保存在本机，不进入数据库和备份文件。

## 数据与隐私

- 热榜数据只保存在本机 Room 数据库。
- 收藏和备注不发送到自建服务器。
- 使用 AI 时，所选榜单内容会直接发送到你配置的模型服务商。
- 卸载应用会清除本机数据，请先导出备份。

详见 [用户指南](docs/user-guide.md) 和 [备份格式](docs/backup-format.md)。