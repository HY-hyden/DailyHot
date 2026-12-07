# DailyHot / 今日热榜

一个本地优先的 Android 热榜聚合与个人新闻笔记应用。聚合微博、百度、抖音、今日头条、B站和澎湃新闻，支持每日快照、历史搜索、收藏、感想笔记、关键词关注和跨平台热点聚合。

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack-Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-Local--First-3F51B5)

## 功能

- 六大来源热榜：微博、百度、抖音、今日头条、B站、澎湃新闻
- 每个来源最多展示 15 条，全部榜单按归一化热度排序
- 点击新闻直接跳转对应官方 App，支持微博、百度、抖音、今日头条、B站和澎湃新闻
- “问豆包”：填写自己的问题后，将新闻上下文发送到豆包
- 每日自动快照与历史日期浏览
- 历史新闻库跨日期搜索，并自动合并重复上榜新闻
- 热榜新闻收藏、取消收藏和备注
- 个人感想与笔记：标签、标签筛选、随机回顾、Markdown 导出
- 关注关键词：命中新闻标记“关注”，可只看关注内容
- 跨平台热点聚合：合并多个平台的相似事件并计算综合热度
- 本地 ZIP 备份与换机恢复，支持可选密码加密
- Release 构建开启 R8 压缩和资源缩减

## 下载

请前往 [GitHub Releases](../../releases/latest) 下载最新 APK。

当前 Release APK 约 1.6 MB。

## 使用说明

### 今日热榜

- 顶部可切换来源或查看全部。
- “只看关注”需要先在“设置 → 关注关键词”中添加关键词。
- “跨平台聚合”会将相似标题合并为跨平台热点。
- 新闻卡片支持“感想”“问豆包”“收藏”和“打开原链接”。

### 历史

- 历史首页按日期展示热榜。
- 点击日期进入当天详情。
- 搜索框可搜索整个历史新闻库；重复上榜新闻会合并显示上榜次数、最近日期和最高排名。

### 笔记

- 一条新闻对应一条可编辑感想。
- 支持个人标签、标签筛选、随机回顾和 Markdown 导出。
- 笔记会进入本地备份。

### 备份与迁移

1. 在旧手机打开“设置”，选择是否填写备份密码。
2. 导出 ZIP 备份。
3. 在新手机安装应用并导入同一个 ZIP。
4. 历史、收藏、感想、标签和备注会迁移到新设备。

详细说明见 [用户指南](docs/user-guide.md) 和 [备份格式](docs/backup-format.md)。

## 技术栈

- Kotlin 2.0
- Jetpack Compose + Material 3
- Room 2.6
- Hilt
- WorkManager
- OkHttp
- Kotlin Serialization
- DataStore

## 构建

环境要求：

- JDK 17
- Android SDK 35
- Android Build Tools 35.0.0

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot'
$env:ANDROID_HOME='D:\Android\Sdk'
$env:ANDROID_SDK_ROOT='D:\Android\Sdk'

# 单元测试与 Lint
.\gradlew.bat testDebugUnitTest lintDebug

# Release APK
.\gradlew.bat assembleRelease
```

Release APK 输出：

```text
app/build/outputs/apk/release/app-release.apk
```

> Release 构建当前使用本机 Debug 签名，适合个人安装测试。若要公开分发，请替换为自己的正式签名。

## 项目结构

```text
app/src/main/java/com/hongyang/dailyhot/
├── data/          # 网络抓取、Room、仓库与本地设置
├── domain/        # 领域模型、聚合与业务用例
├── ui/            # Compose 页面、组件和导航
└── worker/        # 每日快照任务
```

## 数据与隐私

- 热榜、收藏、感想和笔记默认只保存在本机。
- 应用不包含第三方 AI API Key 配置，也不会上传到自建服务器。
- “问豆包”只会将用户主动发送的新闻内容交给豆包处理。
- 卸载应用前请先导出备份。

## 数据来源与声明

数据来自各平台公开网页或公开接口，仅用于个人热榜浏览与信息整理。项目与微博、百度、抖音、今日头条、B站、澎湃新闻及豆包均无隶属关系。平台接口或页面可能随时调整，抓取结果可能暂时失败。

## 状态

项目仍在持续迭代。当前重点：稳定性、数据兼容、使用体验和本地性能。