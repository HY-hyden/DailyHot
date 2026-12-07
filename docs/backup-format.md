# 备份格式

DailyHot 备份是一个 ZIP 文件。

## 未加密备份

```text
manifest.json
payload.json
```

## 加密备份

```text
manifest.json
payload.enc
```

`manifest.json` 包含：

- `schemaVersion`：归档格式版本，当前为 1
- `createdAt`：创建时间
- `encrypted`：是否加密

`payload.enc` 使用 PBKDF2 派生密钥和 AES-256-GCM 加密。密码不会保存在备份中。

## 数据范围

备份包含：

- 每日快照
- 热榜新闻
- 来源抓取状态
- 收藏与备注
- 个人感想与标签
- 为兼容旧版本保留的 AI 会话字段

不包含：

- API Key
- Android Keystore 密钥
- 应用内部缓存

## 导入规则

- 导入前校验 manifest、版本和密码。
- 数据结构在数据库事务中写入。
- 校验失败时保留现有数据。
- 同一日期和来源的数据按主键覆盖，其他历史数据保留。