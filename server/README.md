# Southside 登录与 IRC 服务

服务使用 Java 21 和 PostgreSQL。Flyway 在启动时创建账号、卡密和请求去重表。此服务处理 native 客户端的登录、注册、充值，以及认证后的 IRC 聊天、在线名单和游戏内状态同步。游戏内可用 `.irc users` 查看在线用户，`.irc chat <消息>` 或默认快捷前缀 `!` 发送聊天。在线状态保存在连接中，退出游戏世界会清除该连接的游戏 UUID，断开连接后会从名单中移除。

在 IRC 中发送 `$ zd 组队号`。在游戏聊天框中可输入 `.irc chat $ zd 123456`，也可用默认快捷写法 `!$ zd 123456`。IRC 服务端会把消息转成可点击的组队邀请。接收者点击「点击加入」时，Minecraft 会把 `/zd j 组队号` 发给当前游戏服务器；游戏服需要支持该命令。

客户端地址固定在 [`NativeAuth.cpp`](../src/main/native/auth/NativeAuth.cpp)：`wss://125.106.145.234:8923/ws/secure`。路由器把公网 TCP `8923` 转发给 `10.0.0.147:8923`。客户端仅为这条连接信任随包发布的 [CA 证书](../src/main/resources/wtf/southside/auth-ca.pem)，并校验证书中的服务端 IP。换公网 IP 时，需要重签服务端证书、更新固定地址并重新打包；同一 CA 和 IP 下续签服务端证书，无需更新客户端。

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

## 直接运行发行包

在仓库根目录执行 `gradlew.bat :server:distZip`，zip 在 `server/build/distributions`。将整个包解压，保留 `bin` 和 `lib`。应用需要 Java 21 或以上，以及一个可用的 PostgreSQL 数据库。连接参数通过服务端环境变量提供：

| 变量 | 值 |
| --- | --- |
| `SOUTHSIDE_DB_URL` | `jdbc:postgresql://127.0.0.1:5432/southside` |
| `SOUTHSIDE_DB_USER` | 数据库用户，需要在目标 schema 创建和修改表的权限 |
| `SOUTHSIDE_DB_PASSWORD` | 数据库密码 |
| `SOUTHSIDE_BIND` | 默认 `127.0.0.1` |
| `SOUTHSIDE_PORT` | 默认 `13789`，当前公网入口使用 `8923` |
| `SOUTHSIDE_TLS_KEYSTORE` | 启用 WSS 时使用的服务端 PKCS#12 密钥库路径 |
| `SOUTHSIDE_TLS_PASSWORD_FILE` | 启用 WSS 时使用的密钥库密码文件路径，密码在首行 |

启用 WSS 时必须同时设置这两个 TLS 路径。在当前公网主机上，密钥库和密码文件放在 `/etc/southside/tls/`，只允许 root 和 Southside 服务账号读取。PostgreSQL 仍只供本机访问。服务端证书必须带有客户端所用的 IP 或域名。

用 `bin\southside-auth-server.bat serve`（Windows）或 `bin/southside-auth-server serve` 启动。将 `serve` 换成 `--help` 可看迁移、发卡、账号启停和解绑设备命令。
