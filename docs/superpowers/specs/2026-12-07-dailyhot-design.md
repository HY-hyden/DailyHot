# DailyHot 安卓应用设计规格

- 日期：2026-12-07
- 平台：Android
- 状态：设计已确认，等待用户审阅规格文档
- 项目目录：`D:\AndroidProjects\DailyHot`
- 应用工作名称：今日热榜
- 包名：`com.hongyang.dailyhot`

## 1. 产品目标

构建一个安卓本地应用，在一个界面中查看微博、百度、抖音、今日头条、B站的热榜，保存每日快照，收藏感兴趣的新闻，并使用用户自行配置的 AI 模型生成摘要和回答问题。

应用不依赖 Obsidian、自建服务器、云端账号或云数据库。

## 2. 核心需求

1. 查看今日五平台热榜。
2. 查看过去每一天保存的热榜快照。
3. 收藏热榜中的新闻并添加个人备注。
4. 配置 OpenAI-compatible AI 模型 API。
5. 对单条新闻生成 AI 摘要。
6. 基于今日榜单、历史日期或收藏内容向 AI 提问。
7. 导出和导入本地备份，便于更换手机。
8. 所有业务数据保存在手机本地。

## 3. 非目标

- 不接入 Obsidian。
- 不提供用户账号、云同步或远程数据库。
- 不支持 iOS。
- 不支持手动添加热榜以外的新闻链接。
- 不自动生成或编造新闻标题、热度和链接。
- 不把 AI 输出当作事实核查结果。
- 第一版不提供桌面小组件、推送通知和多语言支持。

## 4. 技术选型

- 语言：Kotlin
- UI：Jetpack Compose + Material 3
- 架构：MVVM + 单向数据流
- 本地数据库：Room
- 设置存储：DataStore
- API Key：Android Keystore 加密后保存
- 后台任务：WorkManager
- 网络：OkHttp + Retrofit + Kotlinx Serialization
- 网页正文提取：Jsoup
- 依赖注入：Hilt
- 异步任务：Kotlin Coroutines + Flow
- 构建：Gradle Kotlin DSL
- 最低版本：Android 8.0，minSdk 26
- 编译和目标版本：使用实现时已安装的最新稳定 Android SDK

## 5. 总体架构

```text
Compose UI
    |
ViewModel / UiState
    |
Use Cases
    |-- FetchTodayHotlist
    |-- SaveDailySnapshot
    |-- ToggleFavorite
    |-- GenerateNewsSummary
    |-- AskAiQuestion
    |-- ExportBackup
    `-- ImportBackup
    |
Repositories
    |-- HotlistRepository
    |-- FavoriteRepository
    |-- AiRepository
    |-- SnapshotRepository
    `-- BackupRepository
    |
Data Sources
    |-- WeiboSource
    |-- BaiduSource
    |-- DouyinSource
    |-- ToutiaoSource
    |-- BilibiliSource
    |-- Room
    |-- DataStore
    |-- Keystore SecretStore
    `-- OpenAICompatibleClient
```

模块边界：

- `ui`：页面、组件、主题和导航。
- `domain`：业务模型、用例和仓库接口。
- `data`：Room、DataStore、网络接口及各平台抓取器。
- `ai`：模型配置、请求构造、响应解析和错误分类。
- `backup`：备份序列化、加密、导入校验。
- `worker`：每日快照任务和失败补抓。

## 6. 页面设计

底部导航包含五个入口：

### 6.1 今日

- 显示当前日期、最后更新时间和刷新按钮。
- 显示五个来源的抓取状态。
- 显示规则生成的“今日重点”，不替代平台原始排名。
- 提供来源筛选标签。
- 展示各平台新闻列表，每条包含排名、标题、热度和原始链接。
- 每条新闻支持收藏、AI 摘要和 AI 提问。

### 6.2 历史

- 使用日历或日期列表选择历史日期。
- 展示该日期的完整热榜快照。
- 支持按来源和关键词筛选。
- 显示当天各来源抓取状态。
- 无快照时显示明确空状态，不补造数据。

### 6.3 收藏

- 只展示从热榜收藏的新闻。
- 支持按来源、收藏日期、上榜日期和关键词筛选。
- 支持编辑个人备注。
- 支持查看 AI 摘要和继续提问。
- 同一新闻多次上榜时合并为一个收藏，并保留首次和最近上榜信息。

### 6.4 AI

- 选择上下文：今日榜单、指定历史日期或我的收藏。
- 提供聊天输入框和会话列表。
- 显示当前模型名称、连接状态和上下文范围。
- 支持清空会话或删除单条会话。
- 回答中尽量引用具体新闻标题和来源。

### 6.5 设置

- AI Base URL。
- API Key。
- 模型名称。
- 温度和最大输出 Token 数。
- “测试连接”按钮。
- 每日抓取时间。
- 导出备份。
- 导入备份。
- 清除全部本地数据。

## 7. 数据模型

### 7.1 DailySnapshot

- `date`：日期主键，格式 `YYYY-MM-DD`
- `createdAt`：快照创建时间
- `updatedAt`：最后更新时间
- `sourceSuccessCount`：成功来源数
- `sourceFailureCount`：失败来源数

### 7.2 SourceStatus

- `date`
- `source`
- `status`：SUCCESS、PARTIAL、FAILED
- `errorMessage`
- `fetchedAt`
- `itemCount`

主键为 `date + source`。

### 7.3 HotItem

- `id`：稳定哈希 ID
- `date`
- `source`
- `rank`
- `title`
- `normalizedTitle`
- `heat`
- `url`
- `fetchedAt`
- `isEntertainment`
- `relevanceTags`

唯一约束：`date + source + rank`。同一日期同一来源内按标准化标题去重。

### 7.4 Favorite

- `id`
- `source`
- `normalizedTitle`
- `title`
- `url`
- `note`
- `favoriteAt`
- `firstListedDate`
- `latestListedDate`
- `latestHeat`
- `latestRank`
- `aiSummary`

唯一约束：`source + normalizedTitle`。收藏时若已存在，则更新最近上榜信息，不再创建重复记录。

### 7.5 AiConversation

- `id`
- `title`
- `contextType`
- `contextDate`
- `createdAt`
- `updatedAt`

### 7.6 AiMessage

- `id`
- `conversationId`
- `role`
- `content`
- `createdAt`

## 8. 热榜抓取

每个来源实现统一的 `HotSource` 接口：

- `fetch(): List<HotItem>`
- 返回最多 12 条有效新闻。
- 过滤广告和空标题。
- 保留娱乐内容，通过标签帮助用户筛选。
- 保留平台原始排名和热度。
- 链接必须来自抓取结果。

每日流程：

1. 按来源并行抓取。
2. 每个来源独立处理成功或失败。
3. 对标题和排名统一解析。
4. 保存每日快照和来源状态。
5. 若已有当天快照，手动刷新时更新数据但保留更新时间。
6. 单个来源失败不覆盖该来源已有成功数据，只更新失败状态。

定时策略：

- WorkManager 每天在用户设置的抓取时间附近执行一次。
- 每次启动 App 时检查当天快照是否存在。
- 无网络时保留旧快照，并显示最后更新时间。
- 后台任务失败后记录状态，下一次打开 App 时尝试补抓。

“今日重点”规则：

- 优先多平台共同出现的主题。
- 其次考虑排名、热度和重点方向标签。
- 最多展示 10 条。
- AI 不得改写成虚构标题；摘要必须标注生成性质。

## 9. AI 功能

### 9.1 模型配置

采用 OpenAI-compatible Chat Completions 接口：

- Base URL
- API Key
- Model
- Temperature，默认 0.3
- Max Output Tokens，默认 1200

API Key 使用 Android Keystore 加密保存，不进入普通数据库和备份文件。

### 9.2 新闻摘要

流程：

1. 用户点击“AI 摘要”。
2. 阅读器尝试抓取新闻正文。
3. 成功时使用正文生成摘要。
4. 失败时仅使用标题、来源、排名和热度。
5. 结果保存到收藏或新闻摘要缓存中。
6. 输出明确说明摘要依据。

视频类新闻只使用标题和可获取元数据，不声称分析视频内容。

### 9.3 AI 问答

- 上下文可选今日、某个历史日期或收藏。
- 每次最多发送 50 条新闻或约 12,000 个中文字符，超过时按排名和重点标签裁剪。
- 提示词要求模型只能依据提供的榜单内容回答。
- 无法从上下文得出结论时，模型应明确说明缺少依据。
- AI 回答保存在本机会话中。

## 10. 备份与迁移

备份文件格式：ZIP。

ZIP 内容：

- `manifest.json`：版本、创建时间、应用版本
- `snapshots.json`：历史快照
- `hot_items.json`：热榜新闻
- `source_statuses.json`：来源状态
- `favorites.json`：收藏和备注
- `ai_conversations.json`：AI 会话
- `settings.json`：非敏感设置

规则：

- 默认不导出 API Key。
- 支持可选密码加密。
- 导入前校验文件格式、版本和数据结构。
- 导入使用数据库事务，失败时不破坏现有数据。
- 支持覆盖导入和合并导入，第一版默认合并并避免重复记录。

## 11. 错误处理

- 网络错误：显示重试按钮，保留旧数据。
- 来源失败：显示来源名称和错误原因。
- AI 401/403：提示 API Key 或权限错误。
- AI 404：提示 Base URL 或模型名称可能错误。
- AI 429：提示请求频率或额度限制。
- AI 超时：允许重试，不重复写入消息。
- 备份损坏：拒绝导入并保留原数据。
- 数据库异常：记录日志并显示可恢复提示。
- API Key 缺失：禁用 AI 功能并引导进入设置。

## 12. 安全与隐私

- 不建立自建账号系统。
- 不主动上传收藏和备注到自建服务。
- AI 请求直接发送到用户配置的服务商。
- 首次使用 AI 时提示会将当前选中的新闻内容发送给模型服务商。
- API Key 使用 Android Keystore 保护。
- 备份文件不包含 API Key。
- 清除数据前二次确认。

## 13. 测试策略

### 单元测试

- 五个来源的响应解析。
- 广告过滤、排序和去重。
- 每日快照合并规则。
- 收藏去重和最近上榜更新。
- AI 请求构造、上下文裁剪和错误分类。
- 备份序列化、加密和导入校验。

### 集成测试

- Room 数据库读写和事务回滚。
- WorkManager 调度和失败补抓。
- OpenAI-compatible 客户端使用 MockWebServer 测试。
- 正文抓取成功、失败和超时场景。

### UI 测试

- 五个底部入口导航。
- 今日榜单筛选和刷新。
- 历史日期选择。
- 收藏、备注和取消收藏。
- AI 配置、测试连接和聊天。
- 导出和导入流程。

### 真机测试

- 不同安卓版本的后台任务。
- 断网、弱网和接口异常。
- 长时间保留历史数据后的性能。
- 换机备份恢复。

## 14. 验收标准

1. 安卓手机可安装并打开 App。
2. 首页可显示五个来源的今日榜单，并标明每个来源成功或失败。
3. 每日快照可在历史页面按日期查看。
4. 新闻可从热榜加入收藏，重复新闻不会产生重复收藏。
5. 收藏可添加备注并按来源和关键词筛选。
6. 用户可配置 AI Base URL、API Key 和模型名称，并测试连接。
7. 单条新闻可生成 AI 摘要。
8. 可按今日、历史日期或收藏范围向 AI 提问。
9. AI 无依据时不会补造新闻事实。
10. 可导出备份，并在另一台安卓设备导入恢复。
11. 应用不依赖 Obsidian 或自建服务器。

## 15. 实施阶段

1. 创建 Android 项目、主题、导航和基础架构。
2. 实现五个来源抓取器和统一数据模型。
3. 实现 Room 快照、历史列表和今日页面。
4. 实现收藏、备注和筛选。
5. 实现 AI 配置、连接测试、摘要和问答。
6. 实现 WorkManager 每日任务和失败补抓。
7. 实现备份导出、导入和密码加密。
8. 完成自动化测试、真机测试和 APK 构建。

## 16. 交付物

- 可安装的 Android APK。
- 完整 Android 源码。
- 备份导入导出格式说明。
- 安装、配置 AI 和使用说明。
- 测试报告。