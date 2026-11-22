# 内置 NEL：服务端共享网易皮肤

客户端通过当前网易账号查询玩家皮肤；皮肤来源、生成队列和签名缓存统一存储在 Southside 服务端的 PostgreSQL。

## 数据流

1. 客户端按角色名和当前网易服务器 ID 查询 `skin_id`、`skin_mode`。
2. 通过已认证的原生 WSS 会话请求共享缓存。命中后直接返回 Mojang 签名的 `value` 和 `signature`。
3. 缓存缺失时，客户端通过网易接口取得 CDN 地址并上报。网易账号、密码、Cookie 和访问令牌均不在皮肤消息中发送。
4. 服务端把来源地址存入 PostgreSQL，后台依次下载 PNG、规范尺寸、调用 MineSkin 免费匿名 v2 队列。签名生成成功后写入共享缓存，所有客户端可复用。
5. 客户端间隔轮询生成状态，取得签名后更新现有 GameProfile 和纹理 supplier。Minecraft 负责加载纹理；新流程保留签名状态检查，不必重新进服。

客户端不再内置皮肤数据库，也不保存签名缓存文件；只有当前会话的内存缓存和 Minecraft 自身的纹理缓存。玩家实体、TAB 和使用 PlayerListEntry 的渲染共用这份结果。这里只影响当前客户端看到的皮肤，不修改网易账号的皮肤选择，不向游戏服务器广播。

## 协议与存储

复用现有 `/ws/secure` 原生认证连接，消息类型 23 为请求、24 为回复，包含请求 ID 关联结果。无需增加公网端口、域名或客户端环境变量。服务端先验证 Southside 登录会话，再处理皮肤请求。

数据库迁移 `V2__shared_nel_skins.sql` 新增：

- `skin_cache`：以 `(skin_id, skin_mode)` 为主键保存签名。
- `skin_sources`：记录客户端报告的 CDN 地址、报告者、发现时间、重试时间和生成次数。
- `skin_imports`：按 SHA-256 记录已导入的初始缓存，重启不会重复导入或覆盖新增数据。

生成任务采用 PostgreSQL 行锁和五分钟租约，服务重启后自动恢复未完成任务。遵守 MineSkin 限流、失败退避，并对客户端上报限额。生成占用专门的后台线程，不占用登录/IRC 工作线程。普通多人服务器不走网易皮肤流程。PlayerAppearance 仍可覆盖自己的皮肤/披风。

## 初始缓存与更新

2026-11-22 从用户提供的 `opennel.sql` **只提取 skin_cache 表**：16,410 条皮肤，全部已用 Mojang profileProperty 公钥验证 SHA1withRSA 签名。9 条 SQL 模型字段与签名载荷不一致，按已签名模型建立索引。

缓存资源位于服务端 `server/src/main/resources/skins/skin-cache.jsonl.gz`，约 10.2 MiB。服务端首次启动自动导入 PostgreSQL。原始 SQL、账号和卡密数据不进入项目或 JAR。

重新导入新的转储并构建：

```powershell
python -X utf8 tool/import-nel-skins.py C:\Users\winme\Downloads\opennel.sql
.\gradlew.bat :build :server:installDist --console=plain
```

部署新版 `server/build/install/southside-auth-server` 后重启 `southside-auth.service`，Flyway 自动升级结构，启动时导入新的缓存资源。客户端需使用同时构建的新版 JAR，内含支持皮肤消息的新原生 DLL。

## 查询共享数据

```sql
SELECT COUNT(*) AS signed_skins FROM skin_cache;
SELECT COUNT(*) AS collected_sources FROM skin_sources;
SELECT skin_id, skin_mode, attempts, last_error, next_attempt
FROM skin_sources s
WHERE NOT EXISTS (SELECT 1 FROM skin_cache c WHERE c.skin_id=s.skin_id AND c.skin_mode=s.skin_mode)
ORDER BY first_seen;
```

## 参考与验证范围

参考 EastSideNEL 的 `NeteaseSkinLookup.cs`、`SPlayerInfoUpdate.cs` 和网易皮肤 API 文档。MineSkin 接口依据官方 `https://github.com/MineSkin/docs/blob/main/spec/openapi.json`。

已验证初始缓存签名，以及实际 Java 图片下载/转换/MineSkin 免费队列返回签名的链路。客户端真实网易登录、角色查询及游戏内实体/TAB 显示仍需进服验证；编译成功不代表这些集成环节已验证。

## 2026-11-22 部署验证

新版服务端已部署到 `10.0.0.147:/opt/southside`，`southside-auth.service` 正常运行，监听 `10.0.0.147:8923`。V2 迁移和 16,410 条初始签名导入完成；旧服务端 JAR 备份保留在 `/opt/southside/backups`。

已使用转储中的真实皮肤 `10000`（签名中的细臂模型）完成服务端 CDN 下载、MineSkin 队列、签名落库，并再次以 Mojang 公钥验证新取回的签名。数据库当前有 16,410 条签名、1 条已完成的来源记录。该皮肤原签名另有备份，模型不匹配的探测来源已清理。

客户端和原生 DLL 构建通过，JAR 包含新增的 `skin0` JNI 导出对应 DLL，已确认客户端 JAR 不再包含皮肤种子库或 MineSkin 生成器。真实网易角色查询和游戏内显示仍未实测。

## 后续修复（尚未上线）

进服日志和运行进程的 JFR 异常记录确认：此前客户端把原生登录入口注释掉，导致 `Southside authentication connection is unavailable`，皮肤请求未能发往服务端。现已恢复登录入口，异常日志会解包 `CompletionException` 显示实际原因。

配套的新客户端采用原生签名授权，当前构建属于待上线版本。服务端支持旧客户端登录，但按要求暂不部署；线上现有用户不受影响。上线顺序与授权协议见 `access-leases.md`。

NEL 连接另外按所提供的断线报告处理 Via 的 `SET_ENTITY_DATA`：仅在内置 NEL 游戏连接中，遇到 1.20.5/1.20.6 → 1.21.4 的实体数据列表读取越界时丢弃该帧，限频记录日志并保留连接。其他包类型、普通服务器或其他异常继续使用原处理流程。丢弃该帧意味着对应实体的这次状态更新可能延后到后续有效包。
