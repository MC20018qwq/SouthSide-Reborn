# Southside 服务端

这是 Southside-Reborn 的独立 Java 21 服务端项目。服务端与 Fabric 模组分开构建，使用 HikariCP、Flyway 和 H2；生产环境可改用已包含的 PostgreSQL 驱动。

## 固定部署

地址、端口、TLS 证书、公钥、数据库连接和管理员凭证全部固定在 server/src/main/java/dev/southside/server/LocalSetup.java，没有 properties、环境变量、启动参数或外部地址覆盖入口。客户端固定直连 https://127.0.0.1:8443，服务只监听 127.0.0.1:8443。连接不经过系统代理或 localhost 名称解析；证书包含该 IP，仍检查证书、主机身份和公钥 pin。

客户端凭证只写入模组配置目录下的 configs/auth.dat，只保存设备密钥和 refresh token，不保存密码，不调用 PowerShell、DPAPI 或系统浏览器。机器码不写入额外配置文件。

当前服务端私钥、TLS 密钥库和管理员凭证按要求内置于 LocalSetup.java；数据库和日志位于 %LOCALAPPDATA%/Southside-Service。服务端源码及服务端分发包包含这些凭证，不能随客户端分发。客户端只包含公有信任信息。

## 构建和启动

在仓库根目录使用 Java 21：

    server\gradlew.bat -p server installDist --no-daemon --max-workers=1
    server\build\install\southside-service\bin\southside-service.bat local

首次启动会在空 H2 库中执行唯一的 V1__identity.sql。需要重置开发库时，先停止服务，再删除部署目录中的 identity.mv.db 后重新启动；账号、会话和卡密全部清空。只保留这一份直接创建最终结构的脚本。

空库没有已启用的版本。通过管理 CLI 提交 {"action":"release","version":"2.3.3","minProtocol":1,"enabled":true} 后，该版本才可兑换及获得启动数据。本次重建已完成该操作。

客户端使用 Fabric 1.21.4、Windows x64。登录窗口使用 JDK 自带 AWT/Swing，不额外打包 UI 库，不需要网页运行时。所有控件统一深色，并显式选择能显示中文的系统字体，优先使用微软雅黑。当前工作区的客户端构建和 fabric.mod.json 已要求 Java 25，独立服务端仍使用 Java 21。把新的 southside-2.3.3.jar 放进 mods 后移除重复旧包。启动先出现简洁的独立窗口，导航只有登录和注册。登录或恢复登录后，有有效时间并取得启动数据就自动关闭窗口、继续 Minecraft 初始化；时间不足则弹出卡密输入框，只能兑换或退出游戏。兑换成功后自动继续启动。恢复期间表单保持禁用，完成后才允许手动输入。没有账户管理页、改密/退出账号按钮、单独的卡密导航或 .account 命令。

## 管理 CLI

管理操作走同一个 HTTPS /v1/exchange，使用独立管理员密钥、Ed25519 请求签名、nonce 和时间窗口。卡密原文只在生成响应中返回一次，数据库只存 SHA-256 哈希。

    server\build\install\southside-service\bin\southside-service.bat local-admin 请求.json 新输出.json

输出文件必须不存在，CLI 不覆盖旧文件。支持的管理动作有 cards.create、cards.void、batch.void、users、user.ban、kick、release、releases、sessions 和 audit。

| action | 请求字段 | 含义 |
|---|---|---|
| cards.create | count、seconds、permanent、note | 1–1000 张；永久卡使用 seconds=0；返回批次和卡密原文 |
| cards.void / batch.void | id | 作废单卡或批次中的未用卡 |
| users | prefix | 查询最多 100 个账号，包括 hwid、expires_at |
| user.ban | id、banned | 按用户 UUID 封禁或解封 |
| kick | id | 吊销指定用户全部有效会话 |
| release | version、minProtocol、enabled | 允许或禁用版本，无 JAR 哈希字段 |
| releases | 无 | 查询当前版本策略 |
| sessions | id | 查询指定用户的脱敏会话 |
| audit | 可选 before（Unix 毫秒） | 返回最近 200 条脱敏业务操作记录 |

系统没有客户端换绑接口。新账号注册时写入 users.hwid，旧账号未绑定时在首次登录写入；机器码不一致会拒绝登录，只有管理员直接修改数据库中的 users.hwid 才能换绑。

## 协议概要

公共协议定义只有一份：protocol/src/main/java/dev/southside/wire/Wire.java。请求字段为 v、op、ts、nonce、key、body、sig；签名覆盖版本、操作、时间、nonce、设备公钥和 body 摘要。客户端检查 TLS 主机名、证书及固定公钥；服务端检查 Ed25519 请求签名、±60 秒时间窗口和数据库 nonce 唯一性。

主要操作包括 challenge、register、login、refresh、redeem、bootstrap、heartbeat、password、logout 和 ticket。访问租约较短，客户端定期 heartbeat；账号封禁、会话吊销或到期后，下一次请求立即失效。没有有效订阅和会话时，服务端不会下发启动资源。

| op | body 字段 | 行为 |
|---|---|---|
| challenge | username | 领取绑定账号、公钥和 IP 的 60 秒单次挑战 |
| register | username、password、code、challenge、hwid、version、risk | 强制有效卡密；同一事务创建账号、绑定机器码、兑换并返回登录会话。密码 1–128 位，无字符组合要求，Argon2id 存储 |
| login | username、password、challenge、hwid、version、risk | 绑定或检查 HWID，返回会话；未激活账号仍可兑换 |
| refresh | refresh、hwid、version、risk | 原子轮换访问和刷新令牌 |
| bootstrap / heartbeat | access、hwid、risk | 核验授权，返回签名短租约；bootstrap 另带资源 |
| redeem | access、code | 检查版本后兑换卡密、更新 users.expires_at |
| password | access、oldPassword、newPassword | 改密并吊销全部会话 |
| logout / ticket | access | 吊销当前会话或取得 15 秒单次 IRC 票据 |

访问凭证 120 秒，刷新凭证绝对期限 30 天，客户端每 30 秒轮换并续期。响应包含 payload 和 sig，payload 绑定 nonce 与 serverTime；启动数据另外绑定 sid、device、version 和 expires。断网不会延长租约。IRC 使用 WSS /v1/stream，X-Southside-Ticket 头携带单次票据，消息含 v、type 和严格递增 seq；服务端决定账号名称并下发在线列表。

## 数据和卡密规则

最终业务表只有 users、sessions、refresh_history、card_batches、cards、audit_log、client_versions、request_nonces 和 challenges。不存在 devices、subscriptions、permissions、user_roles、role_permissions 或 roles 表，也不存在 users.failures、users.locked_until、users.rebinds 字段。

users.expires_at 使用 Unix 秒：0 表示未激活，正数表示到期时间，-1 表示永久。时长卡从 max(当前时间,原到期时间) 继续累加；永久卡把账号设置为永久。卡密状态只能从 UNUSED 变成 USED 或 VOID，已使用卡记录兑换账号和时间。

注册表单只有账号、密码、卡密，不显示长度说明，不要求确认密码。缺少卡密返回 CARD_REQUIRED，格式错误返回 CARD_FORMAT，卡密已用、作废或不存在返回 CARD_UNAVAILABLE；失败时建号、绑定、卡密及会话变更全部回滚。成功后客户端接收注册响应中的会话并自动获取启动数据，认证窗口关闭后继续启动，无需再手动登录。已有账号到期仍在登录后弹出兑换或退出对话框。注册事务已经提交但响应丢失或启动数据下载失败时，账号和已兑换时间仍保留，可直接用该账号登录。

完整字段、类型、索引和约束见单独交付的《最终数据库表结构.md》，原始定义以 V1__identity.sql 为准。

## 运维

当前限流按 IP、账号及操作在单进程内存中计数，密码计算同时最多两路。失败计数、指数退避和持久化临时锁定已随相关账号字段删除，没有转存到其他表或文件。nonce 和 challenge 仍存数据库；IRC 票据与在线列表保存在服务内存，多节点部署需要另行实现共享状态。

H2 备份前先停止服务，再复制数据库。更换部署机器或迁移 PostgreSQL 时，修改服务端固定路径、连接和客户端固定端点及信任信息后重新编译。若使用 TLS 反向代理，客户端 pin 必须对应代理证书，后端只对代理开放；禁止在日志中记录请求正文及凭证头，并在代理层限制连接数与速率。PostgreSQL 可用 pg_dump 备份；当前只完成 H2 本地部署。

## 安全边界

服务端权威地决定账号、HWID、订阅、卡密、会话和版本。TLS 固定、签名、nonce 和短租约能防止普通代理篡改、重放、卡密双花和失效会话继续调用服务；不能阻止被修改的客户端读取自己的运行内存、伪造 HWID、复制已授权资源或在服务端私钥泄露后伪造服务。本轮按要求没有加入混淆，也没有编写或运行自动化测试；验证只采用编译、打包和本机服务启动检查。


