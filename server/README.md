# Southside 登录与 IRC 服务

服务使用 Java 21 和 PostgreSQL。Flyway 在启动时创建账号、卡密和请求去重表。此服务处理 native 客户端的登录、注册、充值，以及认证后的 IRC 聊天、在线名单和游戏内状态同步。游戏内可用 `.irc users` 查看在线用户，`.irc chat <消息>` 或默认快捷前缀 `!` 发送聊天。在线状态保存在连接中，退出游戏世界会清除该连接的游戏 UUID，断开连接后会从名单中移除。

在 IRC 中发送 `$ zd 组队号`。在游戏聊天框中可输入 `.irc chat $ zd 123456`，也可用默认快捷写法 `!$ zd 123456`。IRC 服务端会把消息转成可点击的组队邀请。接收者点击「点击加入」时，Minecraft 会把 `/zd j 组队号` 发给当前游戏服务器；游戏服需要支持该命令。

客户端入口固定在 [`NativeAuth.cpp`](../src/main/native/auth/NativeAuth.cpp)。用域名连接时，客户端使用 Java 的默认信任库并校验域名；用 IP 直接连接时，客户端使用随包发布的 [CA 证书](../src/main/resources/wtf/southside/auth-ca.pem) 并校验证书里的 IP。

当前生产已迁移至 Windows 主机 `45.125.46.114`；管理 SSH 走 EasyTier `10.10.10.5`，只允许 `10.10.10.2`、`10.10.10.3`。2026-11-23 17:04（北京时间）上线直连入口 `wss://wss.fandmc.cn/ws/secure`，保留旧入口 `wss://wss.eastsidenel.online/ws/secure` 和旧版登录兼容。两个入口共用认证服务及数据库。使用 `C:\Southside\manage.ps1` 管理；旧 Linux 服务已停用。见 [远程管理说明](../docs/remote-server-management.md) 和 [双入口上线记录](../docs/deployments/2026-11-23-dual-wss.md)。

## 当前 Windows 双入口配置

Caddy 配置保存在 [deploy/windows/Caddyfile](deploy/windows/Caddyfile)。公网 443 直连接收新域名；仅回环监听的 8080 接收现有 Cloudflare Tunnel，并将 `CF-Connecting-IP` 转为单个 `X-Forwarded-For`，转发到同一认证进程的 `127.0.0.1:8081`。公网入口覆盖来源头，不信任客户端提供的代理地址。当前认证配置为 `SOUTHSIDE_PORT=8081`、`SOUTHSIDE_REVERSE_PROXY=true`、`SOUTHSIDE_CLOUDFLARE_TUNNEL=false`、`SOUTHSIDE_ALLOW_LEGACY_LOGIN=true`。旧 Tunnel 仍在运行；后续与旧版登录统一停用。

## 仅通过 Cloudflare Tunnel 发布 WSS 的通用配置

以下为单 Tunnel 的独立部署方式，不应覆盖上面的生产双入口配置。

在认证服务所在主机运行 `cloudflared`。公网客户端连接 `wss://auth.example.com/ws/secure`（默认 443）；Cloudflare 负责公网证书和 WebSocket 转发，隧道将请求交给本机 `http://127.0.0.1:13789/ws/secure`。`auth.example.com` 是示例，部署时换成已托管到 Cloudflare 的域名。PostgreSQL 仍供认证服务在内网访问。

1. 使用 [Cloudflare 的创建 Tunnel 指南](https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/get-started/create-remote-tunnel/) 在认证服务主机上安装 `cloudflared` 并绑定 Tunnel。隧道由主机主动连出；按指南放行所需的出站 `7844`。
2. 将更新后的 Java 服务配置为 `SOUTHSIDE_BIND=127.0.0.1`、`SOUTHSIDE_PORT=13789`、`SOUTHSIDE_CLOUDFLARE_TUNNEL=true`。这个本机入口应移除 `SOUTHSIDE_TLS_KEYSTORE` 和 `SOUTHSIDE_TLS_PASSWORD_FILE`，公网 TLS 由 Cloudflare 终止。仅在 `cloudflared` 和 Java 服务位于同一台主机、且本机入口不对外开放时启用 Tunnel 模式；服务只接受本机代理提供的 `CF-Connecting-IP` 作为登录限流地址。
3. 在 Tunnel 的 **Published application** 路由中填入实际域名，路径匹配 `^/ws/secure$`，服务类型选 **HTTP**，地址 `127.0.0.1:13789`。路径会原样转发。域名需要有已生效的 Cloudflare 边缘 HTTPS 证书，区域的 WebSockets 开关保持开启；此路径不能套用要求浏览器交互的 Access 登录页或挑战。
4. 域名与 Tunnel 就绪后，将实际 `wss://<域名>/ws/secure` 写入 `NativeAuth.cpp` 并重新打包。先确认公网的 TLS 和 `101 Switching Protocols`，再用新客户端确认登录、IRC 和重连。成功后撤销原来的认证端口公网映射，并检查同一源站的其他公网映射；旧客户端仍会连原 IP，需要换包。

Tunnel 能让认证服务不再接收公网直连。若别的端口仍暴露在同一个公网 IP，或攻击直接打已公开的旧 IP，Tunnel 不会保护这条线路；必要时关闭不再使用的转发，并在迁移完成后更换公网 IP。

## 使用 Docker Compose 部署

进入 `server` 目录，把 `.env.example` 复制为 `.env`，设置随机且足够长的 `SOUTHSIDE_DB_PASSWORD`，然后运行：

```sh
docker compose up -d --build
docker compose logs -f auth
```

默认只在主机的 `127.0.0.1:13789` 发布服务，PostgreSQL 不映射主机端口。正式部署可用反向代理终止 TLS，将 `/ws/secure` 原样转发到本机 `13789`，并保留 WebSocket Upgrade。PostgreSQL 数据保存在 `postgres-data` 卷里，请定期备份该数据库。

### 账号和卡密

```sh
docker compose exec auth /opt/southside/bin/southside-auth-server create-user example 30
docker compose exec -T auth /opt/southside/bin/southside-auth-server issue-card 30 5
docker compose exec -T auth /opt/southside/bin/southside-auth-server list-users
```

`issue-card DAYS [COUNT]` 生成一次性卡密，注册和充值都能使用。天数从实际兑换时算起；充值会从现有到期时间和当前时间中较晚的一个起算。`forever` 代表永久卡。明文只在发卡时输出，数据库只存摘要，发卡后请立即保存明文。卡密仅在发卡所用的数据库里有效。

注册卡密校验由 `AccountStore.java` 中的布尔常量 `VALIDATE_REGISTRATION_CARD` 控制，默认 `false`，注册接受任意卡密，不消耗卡密，直接创建永久账号（`expires_at` 为 `NULL`）；设为 `true` 后，注册时校验并兑换卡密，按卡密设置有效期。修改后需重新打包并重启服务端。充值仍需有效卡密。

## 直接运行发行包

在仓库根目录执行 `gradlew.bat :server:distZip`，zip 在 `server/build/distributions`。将整个包解压，保留 `bin` 和 `lib`。应用需要 Java 21 或以上，以及一个可用的 PostgreSQL 数据库。连接参数通过服务端环境变量提供：

| 变量 | 值 |
| --- | --- |
| `SOUTHSIDE_DB_URL` | `jdbc:postgresql://127.0.0.1:5432/southside` |
| `SOUTHSIDE_DB_USER` | 数据库用户，需要在目标 schema 创建和修改表的权限 |
| `SOUTHSIDE_DB_PASSWORD` | 数据库密码 |
| `SOUTHSIDE_BIND` | 默认 `127.0.0.1` |
| `SOUTHSIDE_PORT` | 默认 `13789` |
| `SOUTHSIDE_CLOUDFLARE_TUNNEL` | 默认 `false`；同机、独享的 Tunnel 回环入口可设为 `true` |
| `SOUTHSIDE_REVERSE_PROXY` | 默认 `false`；普通本机反向代理设为 `true`，只信任回环连接的单个 `X-Forwarded-For` 地址，代理必须覆盖该请求头 |
| `SOUTHSIDE_ALLOW_LEGACY_LOGIN` | 默认 `true`，兼容旧客户端；设为 `false` 后拒绝旧版登录，新版签名授权保持可用。修改后重启服务生效 |
| `SOUTHSIDE_TLS_KEYSTORE` | 启用 WSS 时使用的服务端 PKCS#12 密钥库路径 |
| `SOUTHSIDE_TLS_PASSWORD_FILE` | 启用 WSS 时使用的密钥库密码文件路径，密码在首行 |

启用 WSS 时必须同时设置这两个 TLS 路径。直接发布 WSS 时，密钥库和密码文件应只允许 root 和 Southside 服务账号读取。PostgreSQL 仍只供本机访问。服务端证书必须带有客户端所用的 IP 或域名。

用 `bin\southside-auth-server.bat serve`（Windows）或 `bin/southside-auth-server serve` 启动。将 `serve` 换成 `--help` 可看迁移、发卡、账号启停和解绑设备命令。

## 历史 Linux/systemd 部署的远程发卡

新的 Windows 部署使用 `manage.ps1 issue-card`，见 [远程管理说明](../docs/remote-server-management.md)。以下脚本仅适用于旧 Linux 部署，旧生产服务目前已停止。

使用 `python server/tools/remote_cards.py issue --count 100 --days forever`，从仓库根目录运行并按提示输入 SSH 密码。脚本通过 SSH 调用当前部署的原生发卡命令，保存 TXT，并核验数据库中的期限和兑换状态。支持断线后的 `recover` 下载。完整用法见 [SSH 发卡说明](../docs/card-issuance.md)。

## 共享网易皮肤

旧版内置 NEL 客户端通过现有认证 WSS 连接查询和上报皮肤来源；新版客户端直接下载并应用皮肤，服务端保留以下接口供旧版使用。服务端使用 PostgreSQL 保存 `skin_cache`（签名）、`skin_sources`（CDN 来源及持久化生成队列）、`skin_imports`（缓存导入记录），统一调用 MineSkin 免费接口生成缺失签名。无需新增公网端口。

首次启动自动执行 V2 迁移并导入服务端自带的 16,410 条签名缓存。也可先运行 `bin/southside-auth-server import-skins` 完成迁移和导入，再重启在线服务。重复导入不会覆盖已收集的新皮肤。已报告但未完成的任务在服务重启后继续处理；失败退避，认证/IRC 工作线程不等待皮肤生成。

客户端不保存签名数据库，只保留会话内存缓存；部署时需要更新配套客户端 JAR，其中包含支持皮肤消息的新原生 DLL。导入工具、数据流和管理查询见 [网易皮肤说明](../docs/nel-skins.md)。

## 原生签名授权（已上线）

生产版本支持原生短期签名授权与续期，同时保留旧客户端的登录协议。私钥路径由服务端 `SOUTHSIDE_ACCESS_KEY_FILE` 指定；当前 Windows 部署使用 `C:\Southside\config\access-lease.pk8`，沿用迁移前的密钥，不进入客户端或仓库。详见 [授权与上线说明](../docs/access-leases.md) 和 [迁移记录](../docs/deployments/2026-11-22-windows-migration.md)。

旧版登录开关当前同时写在 `C:\Southside\config\auth.json` 和 `C:\Southside\services\southside-auth.xml` 中（历史 Linux 部署使用 `/etc/southside/auth.env`）：

```dotenv
SOUTHSIDE_ALLOW_LEGACY_LOGIN=true
```

`true` 同时接受旧协议和新版签名协议；`false` 要求登录完成包携带有效签名授权挑战，旧版会收到更新客户端提示。该值默认 `true`，仅服务端读取。需要停用旧版时手动改为 `false`，按 [远程管理说明](../docs/remote-server-management.md) 同步两份配置，再执行 `C:\Southside\manage.ps1 restart` 生效；不需要重新编译。重启会使已有连接断开并重新登录，届时旧版无法重新进入。关闭旧版前请确认已配置签名私钥并分发新版客户端。

2026-11-22 Windows 迁移沿用旧生产 JAR；2026-11-23 已上线支持反向代理的新版服务端，直连域名 `wss.fandmc.cn` 与旧域名 `wss.eastsidenel.online` 同时接入一套认证进程和数据库。`SOUTHSIDE_ALLOW_LEGACY_LOGIN=true`，旧域名及 Tunnel 保留，后续与旧版登录一起停用。详见 [双入口上线记录](../docs/deployments/2026-11-23-dual-wss.md)。

## 登录后云端实现包

新版 `cloud` 客户端通过现有认证 WSS 会话下载配对实现包，服务端设置 `SOUTHSIDE_CLOUD_DIRECTORY`。只向完成新版签名登录的会话下发，旧客户端接口、旧域名和旧版登录兼容继续保留。文件必须使用其 SHA-256 命名并授予服务账号读取权限；更新后重启认证加载目录。构建、发布配对和实测范围见 [云端加载说明](../docs/cloud-runtime.md)。

加密云端构建使用 `<SHA-256>.bin` 和同名 `.key`（32字节）配对；构建ID是密文SHA-256。认证启动时验证密钥与AES-GCM标签，只在完成签名登录后通过v2签名清单下发密钥。已有 `.jar` 构建继续使用v1，旧客户端及旧域名不受格式升级影响。两种格式共用最多16个构建的上限；该目录只能由认证服务读取，不能映射到公开静态文件路由。
