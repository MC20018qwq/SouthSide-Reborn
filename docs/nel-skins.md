# 内置 NEL：客户端直连网易皮肤

当前客户端直接使用已登录的网易账号查询玩家皮肤，从网易 CDN 下载 PNG，然后通过 Mixin 覆盖当前玩家条目的材质。此流程不请求 Southside 皮肤服务、不调用 MineSkin，也不需要 Mojang 皮肤签名。

## 当前数据流

1. 在 NEL 玩家列表 ADD_PLAYER 处理后查询当前服务器角色的 `skin_id` 和 `skin_mode`。
2. 通过网易 `user-item-download-v2` 取得资源 URL，由客户端直接从网易 CDN 下载，限制响应大小并验证 PNG 尺寸。
3. 在后台线程解码图片，将符合比例的高清图片采样为 64 像素宽，复用 Minecraft 的皮肤处理方法转换 64×32 旧版布局及基础层透明度。
4. 在渲染线程注册 `NativeImageBackedTexture`；玩家条目的动态 supplier 返回本地材质及网易提供的粗臂/细臂模型。玩家实体、TAB 等共用同一条目。
5. 同会话相同皮肤共用下载与材质；断开游戏或关闭 NEL 中转时释放 GPU 材质，阻止旧请求在新会话中应用。失败后保留默认皮肤并在后续查询重试。

本地皮肤不会写入 GameProfile 的签名属性，也不会标记成 Mojang 已签名材质；普通服务器的皮肤认证逻辑保持原样。NEL 的回退使用默认皮肤，不再为了回退向 Mojang 请求原有的签名皮肤。PlayerAppearance 模块仍可覆盖自己的皮肤和披风。此改变只影响当前客户端看到的外观，不向游戏服务器或其他客户端广播。

客户端旧的 `NelSkinServer`、`SignedSkin` 和 Java/JNI 皮肤请求入口已经移除。共享服务端及 PostgreSQL 数据保留，供仍使用旧版的客户端访问，本轮不需要部署或重启服务端。Southside 登录与 IRC 仍使用原认证流程，只有皮肤传输与之解除关联。

日志标记：

- `NEL skin session registered ... (direct CDN textures)`：已进入当前直连皮肤流程。
- `NEL direct skin loaded ...`：已完成网易 PNG 下载、转换及本地材质注册。
- `NEL direct skin applied ...`：玩家条目的材质 supplier 已更新。
- `NEL skin lookup found no matching Java skin ...`：网易查询未返回匹配的普通 Java 皮肤。
- `NEL skin for ... is unavailable ...`：网易查询或本地加载失败。

## 当前构建验证

Java 编译、原生 DLL 构建及最终 `:remapJar` 通过。检查最终产物确认旧共享皮肤类和 JNI `skin0` 导出已移除；新 PNG 转换 invoker 已映射到 `method_65863`，玩家列表刷新与协议异常钩子的 refmap 均存在，内嵌 DLL 与本次原生构建一致。对照本地 Minecraft 字节码，实体与 TAB 都从 PlayerListEntry 读取材质。未启动游戏验证网易查询、GPU 上传或最终显示，因此不把构建通过视为游戏实测成功。

客户端：`build/libs/southside-3.0.0-nel-direct-skins-20261122.jar`；SHA-256：`b300901b17d7d12852fd0b01bee89704f3090c3f322cfe462360979472e36b68`。此前的认证连接维护改动和实体数据异常忽略分支也包含在此包中。

## 旧版共享服务方案与历史排查记录

以下内容记录此前实现与诊断，不代表当前客户端仍使用共享签名服务。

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

## 登录依赖修复（服务端已上线）

进服日志和运行进程的 JFR 异常记录确认：此前客户端把原生登录入口注释掉，导致 `Southside authentication connection is unavailable`，皮肤请求未能发往服务端。现已恢复登录入口，异常日志会解包 `CompletionException` 显示实际原因。

配套的新客户端采用原生签名授权。兼容新旧客户端的服务端已于北京时间 2026-11-22 14:18 部署，旧版登录开关保持 `true`；备份和校验记录见 `deployments/2026-11-22-signed-access.md`，授权协议见 `access-leases.md`。

NEL 连接另外按所提供的断线报告处理 Via 的 `SET_ENTITY_DATA`：仅在内置 NEL 游戏连接中，遇到 1.20.5/1.20.6 → 1.21.4 的实体数据列表读取越界时丢弃该帧，限频记录日志并保留连接。其他包类型、普通服务器或其他异常继续使用原处理流程。丢弃该帧意味着对应实体的这次状态更新可能延后到后续有效包。


## 玩家列表刷新与这次复现日志

用户提供的 `Downloads/latest (5).log` 记录了 2026-11-22 14:20–14:23 的会话，14:21:57 连接内置端口 6445，随后数次出现 `Profile contained invalid signature for textures property`。该警告没有标明属性来自上游游戏服务器还是 NEL 返回，因此不能据此认定 MineSkin 的签名错误。该客户端的认证服务经过启动器本地代理，这也只是环境线索，尚未证明是原因。

同时读取线上刚生成的两张皮肤，使用 Mojang `profilePropertyKeys` 验证原始 `value/signature`，两者均有效。没有修改签名内容、取消签名校验或更换验签公钥。

EastSideNEL Git 历史：

- `4cfb031` 在 1.20.6 `PlayerInfoUpdate`（0x3E）的 properties 中先写入 `textures`、value、signed=true 和 signature，再保留其余属性。文件还定义了完整玩家信息补发及 0x3D Remove + 0x3E Add 刷新函数，但当时请求成功分支仅写缓存，并未调用这两个函数。
- `8ea6487` 删除了上述未调用的刷新函数，保留缓存查询及玩家信息包属性注入。

本次客户端调整把查询启动时机接到已解码的 `PlayerListS2CPacket` ADD_PLAYER 处理之后，并对当前实际存在的 `PlayerListEntry` 重新绑定动态材质 supplier。Minecraft 对重复 ADD_PLAYER 使用 `putIfAbsent`，所以直接操作当前条目可以更新已经记住默认/旧材质的条目，同时保留它的 TAB、延迟、游戏模式和聊天会话。处理的是 Via 转换后的当前客户端对象，不向 1.21.4 连接手写 1.20.6 包 ID。

返回的签名皮肤先放入单独的 GameProfile 交给标准 Minecraft 皮肤加载器；下载和验签完成后才回写当前 profile 并应用材质。只替换 textures 属性，保持 MineSkin 的 value/signature 原文。加载结果不再被默认皮肤静默掩盖：空结果、下载失败、45 秒内未完成或 secure=false 都会记录明确原因，并缩短此玩家的下一次查询等待。超时观察使用共享 future 的副本，不取消 Minecraft 或其他模块的原始加载任务。

日志现在可区分：

- `NEL skin session registered ... (player-list refresh)`：已进入这版内置 NEL 皮肤流程。
- `NEL skin lookup found no matching Java skin ...`：网易查询没有匹配到普通 Java 皮肤。
- `NEL signed skin received ...`：收到了共享服务端的签名数据。
- `NEL skin applied ...`：Minecraft 已返回通过签名校验、完成加载的材质，条目已应用。
- `NEL skin for ...: ...`：签名接受、下载或加载阶段失败/超时。

原始记录不足以确定这次复现的最终失败阶段。新的日志用于完成这一步定位；构建与产物检查不能替代游戏内显示验证。


本轮 `:remapJar` 构建通过；产物中玩家条目的 `texturesSupplier` 已映射为 `field_45607`，新玩家列表钩子、刷新接口、加载超时处理和原生 DLL 均已检查。抽取的真实贴图在本机通过 HTTP/HTTPS 均返回 200。未在复现者机器验证实体/TAB 的最终显示。

提供给复现者的客户端为 `build/libs/southside-3.0.0-nel-skin-refresh-20261122.jar`，SHA-256 为 `932a0b50c8c05da258178fa724ada5fea75d9b2b2ca862c19fabde16d4e5a6cf`。这是客户端候选修复与诊断包，不能把构建或签名校验通过当成实际显示已经恢复。

## 桌面复现日志：认证连接中断（2026-11-22 15:14–15:18）

`C:/Users/winme/Desktop/latest.log` 为 UTF-8，包含本轮 `player-list refresh` 标记。共记录 5 次 IRC 断开和 5 次重连；皮肤请求有 5 次 `authentication connection closed` 和 9 次 signed access unavailable。15:17:45 收到 huaysh 的签名，但日志结束前尚无其加载结果。15:18:12 收到 white_duckgg 的签名，15:18:13 出现 `NEL skin applied ... (model SLIM)`。这证明此次至少一条皮肤查询、验签和材质应用流程成功，不能据此断言其他玩家均已显示。

只读检查线上服务：认证服务仍是 PID 425088，自动重启数 0；Cloudflare Tunnel 和 nginx 未在这段时间重启，隧道日志无对应错误记录。服务端也记录了多次认证完成。没有日志不等于链路没有丢包，现有客户端日志亦未说明每次主动重连的具体原因。

客户端连接维护原先在仅 5 秒没有收到文本/Pong 时主动清理连接；复现中的请求中断发生在维护线程，因此这一阈值存在放大短暂网络延迟的风险。本轮将空闲阈值改为 30 秒，收到服务端 Ping 也计入活跃时间；签名授权仍独立按原有效期检查。新增断线日志区分空闲超时、传输关闭、授权失效、续签失败和远端关闭码。

共享皮肤请求改为在原本三分钟的总时限内等待已认证连接恢复，传输中断或单次请求超时后重试，不立即落入玩家的一分钟失败缓存。总时限采用单调时钟；退出 NEL 会话后停止重试。最多同时发出 16 个皮肤请求，为服务端每连接 32 条待处理消息上限留出空间。正常服务端错误仍按原逻辑处理，没有改动服务端协议或解除授权检查。

`:remapJar` 构建通过（37 秒），没有添加测试代码。此轮仅检查日志、读取服务端状态和构建客户端，没有重启或部署服务端；新包的真实重连与游戏内表现尚未实测。

## 国内独立皮肤节点（待确定目标服务器）

建议把签名查询和来源上报迁为独立 HTTPS 接口，让签名缓存、后台 MineSkin 生成队列和图片缓存由皮肤服务负责，避免查询生命周期跟随 IRC 连接中断。客户端保留登录授权，皮肤服务应独立验证短期访问凭证，不为每张皮肤同步请求登录服务。

当前客户端把签名交给 Minecraft 的皮肤加载器，最终图片仍从签名指定的 `textures.minecraft.net` 下载。只迁签名接口并不能加速这一段。需要加速图片时，应在可信国内节点缓存 Mojang 原始图片，并在已验证签名之后通过单独的下载路由访问缓存；不得改写签名 value 中的 URL。此方案尚未实现或部署，需确定国内服务器、HTTPS 域名和对旧客户端的兼容入口。

本轮客户端：`build/libs/southside-3.0.0-nel-skin-reconnect-20261122.jar`；SHA-256：`17711e290315d8aab3b6fbaaa7f21161f3a7e603e5e6b160dc6f699bef1c8317`。

## 15:29:45 断线报告：实体数据类型表越界

`C:/Users/winme/Desktop/disconnect-2026-11-22_15.29.45-client.txt` 记录了 Via 将 1.20.5/1.20.6 的 `SET_ENTITY_DATA` 转为 1.21.4 时发生 `ArrayIndexOutOfBoundsException: Index 37 out of bounds for length 31`。异常最上层是 `AbstractEntityDataTypes.byId`，向下经过 `EntityDataType.getType` 和 `EntityDataListType.read`。这次报告指向游戏协议转换，不能归因于皮肤签名或认证连接。

此前忽略条件只接受带 `exceeds writerIndex` 的实体数据列表越界，因此确定没有覆盖本次类型表越界。现将匹配函数调整为 `isMalformedEntityData`，保留原有截断列表识别，并增加：数组越界发生在 `AbstractEntityDataTypes.byId`、同时位于 `EntityDataType.getType` 和 `EntityDataListType.read` 路径。仍要求 DecoderException、Via InformativeException 中完全匹配的包类型/协议组合、当前 Play 监听器以及已注册的内置 NEL 回环连接。

命中后沿用原来丢弃失败帧、保留连接的处理，日志改为 `NEL ignored malformed Via entity metadata; connection retained (...)`，每十秒最多打印一次。没有猜测类型 37 对应何种有效数据，也没有改写实体状态；该帧包含的实体状态更新会丢失，可能要等后续有效更新。这是按要求补全忽略分支，并未修正上游包格式或证明类型编号异常的来源。

`:remapJar` 构建通过（38 秒）。检查最终 JAR，确认新增类型表越界分支、Mixin 注册和 `exceptionCaught` 的生成 refmap 均存在；未在实际服务器再次触发异常验证保持连接。此包也包含此前玩家皮肤刷新与认证连接重试改动。

客户端：`build/libs/southside-3.0.0-nel-metadata-fix-20261122.jar`；SHA-256：`7ccd2a7bd2bbe1904da61a57cf32ad6e328a140a1d6c5ff9ae756b8621d1e726`。
