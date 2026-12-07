# DailyHot Android App Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a local-first Android app that shows five Chinese hotlists, stores daily snapshots and favorites, and lets the user configure an OpenAI-compatible model for summaries and contextual Q&A.

**Architecture:** A single-module Kotlin Android app using Compose, MVVM, Room, WorkManager, DataStore, Hilt, OkHttp, and Kotlinx Serialization. Hotlist source adapters normalize each platform into one model; all persistence is local; AI requests go directly from the app to the user-configured endpoint.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Room, WorkManager, Hilt, DataStore, Android Keystore, OkHttp, Kotlinx Serialization, Jsoup, JUnit, MockWebServer, Compose UI tests.

**Spec:** `docs/superpowers/specs/2026-12-07-dailyhot-design.md`

## Global Constraints

- Platform: Android only, minSdk 26.
- No Obsidian integration, backend service, account system, cloud database, or cloud sync.
- Five sources: 微博、百度、抖音、今日头条、B站。
- Each source keeps at most 12 non-ad items and preserves source rank and heat.
- All app data stays on the local device except hotlist requests and user-approved AI requests.
- API Key is encrypted with Android Keystore and is excluded from backups.
- AI must not invent news facts; when evidence is unavailable, it must say so.
- Favorites are created only from hotlist items, never from arbitrary external URLs.
- Use Material 3 defaults; do not add custom branding, analytics, ads, or tracking SDKs.
- Every task must end with passing tests for its scope and a git commit.

---

### Task 1: Build Environment and Compose Shell

**Files:**
- Create: `.gitignore`
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts`
- Create: `gradle.properties`
- Create: `gradle/libs.versions.toml`
- Create: `gradle/wrapper/gradle-wrapper.properties`
- Create: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`
- Create: `app/build.gradle.kts`
- Create: `app/proguard-rules.pro`
- Create: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/com/hongyang/dailyhot/DailyHotApp.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/MainActivity.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/theme/Color.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/theme/Theme.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/theme/Type.kt`
- Test: `app/src/test/java/com/hongyang/dailyhot/SmokeTest.kt`

**Interfaces:**
- Produces: package `com.hongyang.dailyhot`, application class `DailyHotApp`, Compose activity `MainActivity`.
- Produces: `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, `applicationId = "com.hongyang.dailyhot"`.

- [ ] **Step 1: Install build tools**

Run:
```powershell
winget install --id Microsoft.OpenJDK.17 --exact --accept-package-agreements --accept-source-agreements
New-Item -ItemType Directory -Force D:\Android\Sdk\cmdline-tools | Out-Null
curl.exe -L https://dl.google.com/android/repository/commandlinetools-win-13114758_latest.zip -o D:\Android\cmdline-tools.zip
Expand-Archive D:\Android\cmdline-tools.zip D:\Android\Sdk\cmdline-tools -Force
Move-Item D:\Android\Sdk\cmdline-tools\cmdline-tools D:\Android\Sdk\cmdline-tools\latest
```

Set `JAVA_HOME` and `ANDROID_HOME`, then run:
```powershell
& D:\Android\Sdk\cmdline-tools\latest\bin\sdkmanager.bat --licenses
& D:\Android\Sdk\cmdline-tools\latest\bin\sdkmanager.bat "platform-tools" "platforms;android-35" "build-tools;35.0.0"
```

- [ ] **Step 2: Write the failing smoke test**

```kotlin
package com.hongyang.dailyhot

import org.junit.Assert.assertEquals
import org.junit.Test

class SmokeTest {
    @Test
    fun packageName_isStable() {
        assertEquals("com.hongyang.dailyhot", BuildConfig.APPLICATION_ID)
    }
}
```

- [ ] **Step 3: Run the test to verify the initial failure**

Run: `.\gradlew.bat testDebugUnitTest --tests com.hongyang.dailyhot.SmokeTest`
Expected: Gradle files or test sources are missing before scaffolding is completed.

- [ ] **Step 4: Create the Gradle/Compose shell**

Use AGP `8.7.3`, Kotlin `2.0.21`, Compose BOM `2024.12.01`, Hilt `2.52`, Room `2.6.1`, WorkManager `2.10.0`, OkHttp `4.12.0`, Kotlinx Serialization `1.7.3`, Jsoup `1.18.3`, KSP `2.0.21-1.0.28`.

`MainActivity.kt` must render a Material 3 `Scaffold` with the title `今日热榜` and text `正在准备热榜数据`.

- [ ] **Step 5: Run tests and build**

Run:
```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```
Expected: tests pass and `app/build/outputs/apk/debug/app-debug.apk` exists.

- [ ] **Step 6: Commit**

```powershell
git add .
git commit -m "chore: scaffold DailyHot Android app"
```

### Task 2: Domain Models, Room Database, and Repositories

**Files:**
- Create: `app/src/main/java/com/hongyang/dailyhot/domain/model/HotSource.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/domain/model/HotItem.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/domain/model/SourceStatus.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/domain/model/Favorite.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/domain/model/AiConversation.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/DailyHotDatabase.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/entity/DailySnapshotEntity.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/entity/HotItemEntity.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/entity/SourceStatusEntity.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/entity/FavoriteEntity.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/entity/AiConversationEntity.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/entity/AiMessageEntity.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/dao/HotlistDao.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/dao/FavoriteDao.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/local/dao/AiDao.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/repository/HotlistRepository.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/repository/FavoriteRepository.kt`
- Test: `app/src/test/java/com/hongyang/dailyhot/domain/NormalizeTitleTest.kt`
- Test: `app/src/androidTest/java/com/hongyang/dailyhot/data/local/DatabaseTest.kt`

**Interfaces:**
- Produces: `enum class HotSource { WEIBO, BAIDU, DOUYIN, TOUTIAO, BILIBILI }`
- Produces: `data class HotItem(val id: Long, val date: String, val source: HotSource, val rank: Int, val title: String, val heat: Long, val url: String, val fetchedAt: Long, val isEntertainment: Boolean, val relevanceTags: List<String>)`
- Produces: `fun normalizeTitle(value: String): String`
- Produces: `HotlistRepository.snapshots(): Flow<List<DailySnapshotEntity>>`
- Produces: `HotlistRepository.itemsForDate(date: String): Flow<List<HotItemEntity>>`
- Produces: `FavoriteRepository.toggle(item: HotItemEntity, note: String = ""): Boolean`
- Produces: `FavoriteRepository.favorites(): Flow<List<FavoriteEntity>>`

- [ ] **Step 1: Write the failing normalization tests**

```kotlin
package com.hongyang.dailyhot.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class NormalizeTitleTest {
    @Test
    fun removesWhitespaceAndPunctuationCaseInsensitively() {
        assertEquals("国务院安委会挂牌督办26死隧道事故", normalizeTitle("国务院安委会挂牌督办 26死隧道事故"))
    }

    @Test
    fun doesNotMergeDifferentTitles() {
        assertEquals("新能源车销量增长", normalizeTitle("新能源车销量增长"))
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `.\gradlew.bat testDebugUnitTest --tests com.hongyang.dailyhot.domain.NormalizeTitleTest`
Expected: FAIL because `normalizeTitle` does not exist.

- [ ] **Step 3: Implement data model and database**

`normalizeTitle` keeps Chinese characters and ASCII alphanumerics, lowercases ASCII, and strips punctuation and whitespace.

Define Room entities with the unique constraints from the spec:

```kotlin
@Entity(tableName = "hot_items", indices = [
    Index(value = ["date", "source", "rank"], unique = true),
    Index(value = ["date", "source", "normalizedTitle"], unique = true),
    Index(value = ["date", "source"])
])
data class HotItemEntity(
    @PrimaryKey val id: Long,
    val date: String,
    val source: String,
    val rank: Int,
    val title: String,
    val normalizedTitle: String,
    val heat: Long,
    val url: String,
    val fetchedAt: Long,
    val isEntertainment: Boolean,
    val relevanceTags: String
)
```

`FavoriteRepository.toggle` inserts when absent and deletes when present. Re-favoriting an existing source/title updates latest rank, heat, and date.

- [ ] **Step 4: Run unit tests and instrumentation tests**

Run:
```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```
Expected: normalization tests pass; database CRUD and unique constraints pass on an emulator or device. If no device is connected, record that instrumentation tests are pending and run `assembleDebug`.

- [ ] **Step 5: Commit**

```powershell
git add .
git commit -m "feat: add local hotlist data model"
```

### Task 3: Five Hotlist Source Adapters

**Files:**
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/HotSourceAdapter.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/HttpClientFactory.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/WeiboSourceAdapter.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/BaiduSourceAdapter.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/DouyinSourceAdapter.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/ToutiaoSourceAdapter.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/BilibiliSourceAdapter.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/ContentClassifier.kt`
- Create: `app/src/test/resources/fixtures/weibo.json`
- Create: `app/src/test/resources/fixtures/baidu.json`
- Create: `app/src/test/resources/fixtures/douyin.json`
- Create: `app/src/test/resources/fixtures/toutiao.json`
- Create: `app/src/test/resources/fixtures/bilibili.json`
- Test: `app/src/test/java/com/hongyang/dailyhot/data/remote/SourceAdapterTest.kt`

**Interfaces:**
- Produces: `interface HotSourceAdapter { val source: HotSource; suspend fun fetch(): List<HotItem> }`
- Produces: `ContentClassifier.isEntertainment(title: String): Boolean`
- Produces: `ContentClassifier.relevanceTags(title: String): List<String>`

- [ ] **Step 1: Write failing adapter tests**

```kotlin
package com.hongyang.dailyhot.data.remote

import com.hongyang.dailyhot.domain.model.HotSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SourceAdapterTest {
    @Test
    fun weiboFixture_returnsNormalizedItems() = runTest {
        val items = WeiboSourceAdapter(FixtureHttpClient("weibo.json")).fetch()
        assertEquals(HotSource.WEIBO, items.first().source)
        assertEquals(12, items.size)
        assertTrue(items.all { it.url.startsWith("https://") })
    }

    @Test
    fun baiduFixture_filtersAds() = runTest {
        val items = BaiduSourceAdapter(FixtureHttpClient("baidu.json")).fetch()
        assertEquals(12, items.size)
        assertTrue(items.none { it.title.contains("广告") })
    }
}
```

Repeat equivalent tests for Douyin, Toutiao, and Bilibili using the committed fixtures.

- [ ] **Step 2: Run tests to verify they fail**

Run: `.\gradlew.bat testDebugUnitTest --tests com.hongyang.dailyhot.data.remote.SourceAdapterTest`
Expected: FAIL because adapters do not exist.

- [ ] **Step 3: Implement each adapter**

Each adapter must:
1. Request its public JSON endpoint with the correct `Referer` and mobile browser User-Agent.
2. Parse only real hotlist entries.
3. Drop entries with blank title or explicit advertising markers.
4. Keep at most 12 items.
5. Construct a clickable URL from the source response or a source-specific search URL.
6. Map the source response into the shared `HotItem` type.
7. Return an empty list only for a valid empty response; throw a typed exception for HTTP, parse, or schema errors.

Implement `ContentClassifier` with the keyword groups from the existing `.agents/hotlist/hotlist.py`: `考公/时政`, `考研/教育`, `AI/科技`, `学习/知识管理`, `游戏`, `效率/工具`.

- [ ] **Step 4: Run adapter tests**

Run: `.\gradlew.bat testDebugUnitTest --tests com.hongyang.dailyhot.data.remote.SourceAdapterTest`
Expected: PASS for all five adapters.

- [ ] **Step 5: Commit**

```powershell
git add .
git commit -m "feat: add five hotlist source adapters"
```

### Task 4: Snapshot Repository, Today Screen, and History Screen

**Files:**
- Create: `app/src/main/java/com/hongyang/dailyhot/domain/usecase/FetchTodayHotlistUseCase.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/domain/usecase/SaveSnapshotUseCase.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/repository/HotlistRepositoryImpl.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/worker/DailySnapshotWorker.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/worker/WorkScheduler.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/navigation/AppDestination.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/navigation/DailyHotNavHost.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/components/SourceFilterRow.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/components/HotItemCard.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/today/TodayViewModel.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/today/TodayScreen.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/history/HistoryViewModel.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/history/HistoryScreen.kt`
- Test: `app/src/test/java/com/hongyang/dailyhot/domain/SnapshotMergeTest.kt`
- Test: `app/src/androidTest/java/com/hongyang/dailyhot/ui/TodayScreenTest.kt`

**Interfaces:**
- Produces: `FetchTodayHotlistUseCase.invoke(date: String): FetchResult`
- Produces: `data class FetchResult(val items: List<HotItem>, val statuses: List<SourceStatus>)`
- Produces: `SaveSnapshotUseCase.invoke(result: FetchResult)`
- Produces: `TodayViewModel.state: StateFlow<TodayUiState>`
- Produces: five-tab `DailyHotNavHost`.

- [ ] **Step 1: Write the failing snapshot merge test**

```kotlin
@Test
fun failedSource_doesNotDeleteExistingSuccessData() = runTest {
    val existing = listOf(hotItem(source = HotSource.WEIBO, rank = 1))
    val result = FetchResult(
        items = emptyList(),
        statuses = listOf(SourceStatus(HotSource.WEIBO, Status.FAILED, "timeout"))
    )
    val merged = mergeSnapshot(existing, result)
    assertEquals(1, merged.items.size)
    assertEquals(Status.FAILED, merged.statuses.single().status)
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `.\gradlew.bat testDebugUnitTest --tests com.hongyang.dailyhot.domain.SnapshotMergeTest`
Expected: FAIL because `mergeSnapshot` does not exist.

- [ ] **Step 3: Implement repository and screens**

`FetchTodayHotlistUseCase` launches all five adapters concurrently with `supervisorScope`, converts exceptions into `SourceStatus.FAILED`, and returns successful items plus statuses.

`SaveSnapshotUseCase` transactionally writes snapshot, statuses, and items. It never deletes existing successful items when the same source fails.

`TodayScreen` renders:
- date and updated time
- refresh button
- five source chips
- source status strip
- list of cards
- favorite action hook
- AI summary and question actions are visible but disabled until Task 6 wires the AI repository

`HistoryScreen` uses a date picker plus list; selecting a date loads that date's snapshot and shows an empty state when absent.

- [ ] **Step 4: Add WorkManager scheduling**

Schedule a unique periodic work named `daily-snapshot` with a 24-hour interval and network connectivity constraint. The worker calls `FetchTodayHotlistUseCase` and `SaveSnapshotUseCase`; it returns `Result.retry()` on transient network failure and `Result.success()` after a completed snapshot attempt.

- [ ] **Step 5: Run tests and build**

Run:
```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```
Expected: merge tests, adapter tests, and normalization tests pass; APK builds.

- [ ] **Step 6: Commit**

```powershell
git add .
git commit -m "feat: add daily snapshots and hotlist screens"
```

### Task 5: Favorites and Notes

**Files:**
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/favorites/FavoritesViewModel.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/favorites/FavoritesScreen.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/favorites/FavoriteDetailScreen.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/repository/FavoriteRepositoryImpl.kt`
- Modify: `app/src/main/java/com/hongyang/dailyhot/ui/components/HotItemCard.kt`
- Test: `app/src/test/java/com/hongyang/dailyhot/domain/FavoriteDeduplicationTest.kt`
- Test: `app/src/androidTest/java/com/hongyang/dailyhot/ui/FavoritesScreenTest.kt`

**Interfaces:**
- Produces: `FavoritesViewModel.state: StateFlow<FavoritesUiState>`
- Produces: `FavoriteRepository.setNote(id: Long, note: String)`
- Produces: `FavoriteRepository.remove(id: Long)`

- [ ] **Step 1: Write the failing deduplication test**

```kotlin
@Test
fun sameSourceAndNormalizedTitle_updatesExistingFavorite() = runTest {
    val repo = InMemoryFavoriteRepository()
    repo.toggle(hotItem(title = "AI 新模型发布", date = "2026-12-07"))
    repo.toggle(hotItem(title = "AI新模型发布", date = "2026-12-08"))
    assertEquals(1, repo.favorites().first().size)
    assertEquals("2026-12-08", repo.favorites().first().single().latestListedDate)
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `.\gradlew.bat testDebugUnitTest --tests com.hongyang.dailyhot.domain.FavoriteDeduplicationTest`
Expected: FAIL because favorite persistence and deduplication are missing.

- [ ] **Step 3: Implement favorites**

Add a star action to `HotItemCard`. When tapped, toggle favorite and show a snackbar `已收藏` or `已取消收藏`.

`FavoritesScreen` supports:
- source filter chips
- keyword search
- list sorted by `favoriteAt` descending
- a detail editor with a multiline note and save button
- AI actions disabled until Task 6

- [ ] **Step 4: Run tests**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: all unit tests pass, including favorite deduplication and snapshot tests.

- [ ] **Step 5: Commit**

```powershell
git add .
git commit -m "feat: add hotlist favorites and notes"
```

### Task 6: AI Configuration, Summaries, and Contextual Q&A

**Files:**
- Create: `app/src/main/java/com/hongyang/dailyhot/data/settings/AiSettings.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/settings/SettingsRepository.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/security/SecretStore.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/OpenAiCompatibleClient.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/data/remote/NewsContentExtractor.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/domain/usecase/GenerateSummaryUseCase.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/domain/usecase/AskAiQuestionUseCase.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/settings/SettingsViewModel.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/settings/SettingsScreen.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/ai/AiViewModel.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/ai/AiScreen.kt`
- Modify: `app/src/main/java/com/hongyang/dailyhot/ui/components/HotItemCard.kt`
- Test: `app/src/test/java/com/hongyang/dailyhot/data/remote/OpenAiCompatibleClientTest.kt`
- Test: `app/src/test/java/com/hongyang/dailyhot/domain/AiContextTest.kt`
- Test: `app/src/androidTest/java/com/hongyang/dailyhot/ui/AiScreenTest.kt`

**Interfaces:**
- Produces: `data class AiSettings(val baseUrl: String, val model: String, val temperature: Double, val maxTokens: Int)`
- Produces: `interface SecretStore { suspend fun saveApiKey(value: String); suspend fun readApiKey(): String?; suspend fun clear() }`
- Produces: `OpenAiCompatibleClient.testConnection(settings: AiSettings, apiKey: String): Result<Unit>`
- Produces: `OpenAiCompatibleClient.summarize(settings, apiKey, context): Result<String>`
- Produces: `OpenAiCompatibleClient.chat(settings, apiKey, messages): Result<String>`
- Produces: `GenerateSummaryUseCase.invoke(item: HotItemEntity): Result<String>`
- Produces: `AskAiQuestionUseCase.invoke(context: AiContext, question: String): Result<String>`

- [ ] **Step 1: Write the failing AI client tests**

```kotlin
@Test
fun chat_sendsOpenAiCompatiblePayloadAndParsesContent() = runTest {
    val server = MockWebServer()
    server.enqueue(MockResponse().setBody("""{"choices":[{"message":{"content":"测试回答"}}]}"""))
    val client = OpenAiCompatibleClient(OkHttpClient(), server.url("/v1/").toString())
    val result = client.chat(
        settings = AiSettings("unused", "test-model", 0.3, 1200),
        apiKey = "secret",
        messages = listOf(AiMessage("user", "今天的 AI 新闻有哪些？"))
    )
    assertEquals("测试回答", result.getOrThrow())
    assertEquals("Bearer secret", server.takeRequest().getHeader("Authorization"))
}
```

- [ ] **Step 2: Write the failing context trimming test**

```kotlin
@Test
fun contextKeepsTopRankedItemsWhenLimitIsExceeded() {
    val items = (1..100).map { hotItem(rank = it, title = "新闻$it") }
    val selected = trimContext(items, maxItems = 50, maxCharacters = 12_000)
    assertEquals(50, selected.size)
    assertEquals(1, selected.first().rank)
}
```

- [ ] **Step 3: Run tests to verify they fail**

Run: `.\gradlew.bat testDebugUnitTest --tests com.hongyang.dailyhot.data.remote.OpenAiCompatibleClientTest --tests com.hongyang.dailyhot.domain.AiContextTest`
Expected: FAIL because AI client and context trimming do not exist.

- [ ] **Step 4: Implement AI settings and secure key storage**

Settings screen fields:
- Base URL
- API Key
- Model
- Temperature
- Max output tokens
- Test connection
- Save

Encrypt the API key with an AES-GCM key stored in Android Keystore. Persist only the encrypted ciphertext in DataStore. Never log the key or include it in database entities.

- [ ] **Step 5: Implement summaries and Q&A**

Summary flow:
1. Try `NewsContentExtractor.extract(url)` with Jsoup.
2. Build a prompt containing title, source, rank, heat, URL, and extracted text when available.
3. State in the prompt that the model must not invent facts.
4. Save the returned summary to the favorite or summary cache.

Q&A flow:
1. Load the selected context: today, a historical date, or favorites.
2. Trim to 50 items or 12,000 characters.
3. Add source titles and links to the context.
4. Require the model to say `当前上下文没有相关信息` when evidence is absent.
5. Save user and assistant messages to Room.

- [ ] **Step 6: Run tests**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: all unit tests pass, including AI payload, error classification, and context trimming.

- [ ] **Step 7: Commit**

```powershell
git add .
git commit -m "feat: add configurable AI summaries and Q&A"
```

### Task 7: Backup, Import, and Migration

**Files:**
- Create: `app/src/main/java/com/hongyang/dailyhot/backup/BackupManifest.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/backup/BackupArchive.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/backup/BackupSerializer.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/backup/BackupCrypto.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/backup/BackupRepository.kt`
- Create: `app/src/main/java/com/hongyang/dailyhot/ui/settings/BackupSection.kt`
- Modify: `app/src/main/java/com/hongyang/dailyhot/ui/settings/SettingsViewModel.kt`
- Test: `app/src/test/java/com/hongyang/dailyhot/backup/BackupRoundTripTest.kt`
- Test: `app/src/test/java/com/hongyang/dailyhot/backup/BackupValidationTest.kt`

**Interfaces:**
- Produces: `BackupRepository.export(uri: Uri, password: String?): Result<Unit>`
- Produces: `BackupRepository.import(uri: Uri, password: String?): ImportResult`
- Produces: `ImportResult.Success(importedFavorites: Int, importedSnapshots: Int)`
- Produces: `ImportResult.Failure(message: String, preservedExistingData: Boolean)`

- [ ] **Step 1: Write the failing round-trip test**

```kotlin
@Test
fun exportThenImport_preservesFavoritesAndSnapshots() = runTest {
    val repo = InMemoryBackupRepository(sampleData())
    val archive = repo.encodeForTest(password = "test-password")
    val imported = repo.decodeForTest(archive, password = "test-password")
    assertEquals(2, imported.favorites.size)
    assertEquals(3, imported.snapshots.size)
    assertNull(imported.apiKey)
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `.\gradlew.bat testDebugUnitTest --tests com.hongyang.dailyhot.backup.BackupRoundTripTest`
Expected: FAIL because backup serialization does not exist.

- [ ] **Step 3: Implement the ZIP backup format**

Create a ZIP containing:
- `manifest.json`
- `snapshots.json`
- `hot_items.json`
- `source_statuses.json`
- `favorites.json`
- `ai_conversations.json`
- `settings.json`

`manifest.json` includes schema version `1`, app version, and creation timestamp. Do not serialize the API Key. When a password is provided, encrypt the ZIP payload with AES-256-GCM using PBKDF2-derived key material.

- [ ] **Step 4: Implement import validation**

Validate required files, JSON shape, and schema version before touching the database. Import in a Room transaction. On any failure, roll back and return `ImportResult.Failure(..., preservedExistingData = true)`.

- [ ] **Step 5: Add UI actions**

Settings screen adds:
- `导出备份`
- `导入备份`
- `设置备份密码`
- `清除全部数据`

Use Android Storage Access Framework file pickers; do not request broad storage permission.

- [ ] **Step 6: Run tests**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: backup round-trip, wrong password, corrupted ZIP, and database preservation tests pass.

- [ ] **Step 7: Commit**

```powershell
git add .
git commit -m "feat: add encrypted local backup and restore"
```

### Task 8: Final UX, Testing, and APK

**Files:**
- Modify: `app/src/main/java/com/hongyang/dailyhot/ui/navigation/DailyHotNavHost.kt`
- Modify: `app/src/main/java/com/hongyang/dailyhot/ui/today/TodayScreen.kt`
- Modify: `app/src/main/java/com/hongyang/dailyhot/ui/history/HistoryScreen.kt`
- Modify: `app/src/main/java/com/hongyang/dailyhot/ui/favorites/FavoritesScreen.kt`
- Modify: `app/src/main/java/com/hongyang/dailyhot/ui/ai/AiScreen.kt`
- Modify: `app/src/main/java/com/hongyang/dailyhot/ui/settings/SettingsScreen.kt`
- Create: `README.md`
- Create: `docs/backup-format.md`
- Create: `docs/user-guide.md`
- Test: `app/src/androidTest/java/com/hongyang/dailyhot/ui/NavigationTest.kt`
- Test: `app/src/androidTest/java/com/hongyang/dailyhot/ui/EndToEndTest.kt`

**Interfaces:**
- Produces: five bottom-navigation destinations: `today`, `history`, `favorites`, `ai`, `settings`.
- Produces: release-ready debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

- [ ] **Step 1: Add final navigation and accessibility**

Ensure all five bottom destinations are reachable, all icon buttons have content descriptions, long titles wrap correctly, and every loading/error/empty state has visible text.

- [ ] **Step 2: Add UI tests**

Navigation test:
```kotlin
@Test
fun bottomNavigation_reachesAllFiveDestinations() {
    composeRule.setContent { DailyHotApp() }
    listOf("今日", "历史", "收藏", "AI", "设置").forEach { label ->
        composeRule.onNodeWithText(label).performClick()
        composeRule.onNodeWithText(label).assertExists()
    }
}
```

End-to-end test:
- open Today
- toggle a favorite
- open Favorites
- verify the item appears
- open Settings
- verify AI configuration fields exist
- verify backup buttons exist

- [ ] **Step 3: Run full verification**

Run:
```powershell
.\gradlew.bat clean testDebugUnitTest assembleDebug
```
Expected: build succeeds, all unit tests pass, APK exists.

If an Android device or emulator is available, run:
```powershell
.\gradlew.bat connectedDebugAndroidTest
```
Expected: all instrumentation and Compose UI tests pass.

- [ ] **Step 4: Manual device test**

Verify on an Android 8+ device:
- all five sources load or show precise failures
- history retains previous days
- favorite and note persist after app restart
- invalid AI Key shows a useful error
- valid AI settings produce a summary
- AI Q&A with no matching context says there is no information
- export creates a ZIP
- import restores on a clean install

- [ ] **Step 5: Document and commit**

Write installation, AI configuration, backup, and known limitations in `README.md` and `docs/user-guide.md`.

```powershell
git add .
git commit -m "docs: add setup and usage guide"
```

- [ ] **Step 6: Produce the APK**

Copy the APK to:
```text
D:\AndroidProjects\DailyHot\DailyHot-debug.apk
```

Report the absolute path, test command results, and any unverified device-only checks.