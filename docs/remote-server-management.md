# 远程服务管理

2026-11-22 23:47（北京时间）已迁移至 Windows Server 2022 主机 `45.125.46.114`，SSH 用户为 `Administrator`。2026-11-23 已接入 EasyTier，管理地址改为 `10.10.10.5`，仅允许 `10.10.10.2` 和 `10.10.10.3`；公网 SSH/RDP 已关闭。2026-11-23 17:04（北京时间）新增直连入口 `wss://wss.fandmc.cn/ws/secure`，同时保留 `wss://wss.eastsidenel.online/ws/secure` 的 Cloudflare Tunnel，两个入口连接同一认证进程和数据库。旧入口与旧版登录留到后续统一停用。

旧主机 `10.0.0.147` 的认证服务、Cloudflare Tunnel、nginx 和 PostgreSQL 已停止并取消开机启动；SSH 和原文件保留。迁移记录及备份位置见 [Windows 迁移记录](deployments/2026-11-22-windows-migration.md)。

## 连接与日常操作

先连接 EasyTier 的 `pueh` 网络，确认本机为 `10.10.10.2` 或 `10.10.10.3`，再连接并按提示输入密码：

```powershell
ssh Administrator@10.10.10.5
```

连接后的默认命令行可以直接运行以下命令：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File C:\Southside\manage.ps1 status
powershell -NoProfile -ExecutionPolicy Bypass -File C:\Southside\manage.ps1 restart
powershell -NoProfile -ExecutionPolicy Bypass -File C:\Southside\manage.ps1 logs
```

`restart` 先停止 Tunnel、Web，再重启认证，依次启动 Web 和 Tunnel；当前客户端会断线并重连。`stop` 停止两种入口和认证，保留数据库；`start` 按数据库、认证、Web、Tunnel 的顺序启动。`SOUTHSIDE_REVERSE_PROXY=true` 时启动 Web，同时启动所有未设为 Disabled 的 Tunnel 服务。EasyTier 独立运行，认证重启不会中断管理网络。

持续看认证日志：

```powershell
powershell -NoProfile -Command "Get-Content -LiteralPath C:\Southside\logs\southside-auth.err.log -Tail 100 -Wait"
```

Ctrl+C 退出日志，`exit` 退出 SSH。

## 服务与目录

| 内容 | 位置或名称 |
| --- | --- |
| 根目录 | `C:\Southside` |
| 认证服务 | `SouthsideAuth`，LocalService 账号 |
| 数据库服务 | `SouthsidePostgreSQL`，NetworkService 账号 |
| 隧道服务 | `SouthsideTunnel`，LocalService 账号，目前继续运行 |
| 直连 WSS 服务 | `SouthsideWeb`，LocalService 账号，运行/自动启动 |
| EasyTier 服务 | `EasyTier`，LocalSystem，自动启动 |
| EasyTier 配置 | `C:\EasyTier\easytier.toml`，含密钥，仅管理员可读 |
| 发行 JAR 和依赖 | `C:\Southside\app\lib` |
| Java / PostgreSQL / cloudflared | `C:\Southside\runtime` |
| 数据库文件 | `C:\Southside\data` |
| 管理命令配置 | `C:\Southside\config\auth.json` |
| 认证服务配置 | `C:\Southside\services\southside-auth.xml` |
| 签名私钥 | `C:\Southside\config\access-lease.pk8` |
| Cloudflare Tunnel 令牌 | `C:\Southside\config\cloudflared.token` |
| 认证日志 | `C:\Southside\logs\southside-auth.err.log` |
| 隧道日志 | `C:\Southside\logs\cloudflared.log` |
| 备份 | `C:\Southside\backups` |

数据库、认证、Web、Tunnel 均自动启动并配置故障恢复。认证监听 `127.0.0.1:8081`，PostgreSQL 监听 `127.0.0.1:5432`；新域名通过 Caddy 的 443 入口接入。旧 Tunnel 继续连接本机 `127.0.0.1:8080`，由 Caddy 转到同一认证进程。关闭 SSH 窗口不会停止服务。备份、配置和私钥仅供管理员维护，勿加入仓库。

## EasyTier 管理网络与直连域名状态

固定地址 `10.10.10.5/24`，网卡 `et_3_qlqe`。Windows 防火墙仅允许 `.2`、`.3` 从该网卡访问管理端口，其他节点不能访问。公网只保留业务入口 TCP 80/443，以及 EasyTier TCP/UDP 11010、UDP 11011；系统必要的 DHCP/ICMP 规则保留。RPC 管理接口只监听 `127.0.0.1:15888`。默认入站为阻止，旧的公网 SSH、RDP、WinRM、发现等允许规则已禁用。

SSH 使用 `Administrator@10.10.10.5`，远程桌面使用 `10.10.10.5:3389`。查看网络或重启 EasyTier（重启会暂时中断管理连接）：

```powershell
C:\EasyTier\easytier-cli.exe peer
C:\EasyTier\easytier-cli.exe route
powershell -NoProfile -Command "Restart-Service EasyTier"
```

`wss.fandmc.cn` 已通过机房放行、取得可信证书并上线。新域名直接到 `45.125.46.114`，不经过 Cloudflare；旧域名继续使用现有 Tunnel。两者均验证了 TLS、WebSocket 101、ping/pong 和认证程序的错误响应。客户端 DLL 已硬编码新域名，旧包仍可通过旧域名连接。部署、备份与验证范围见 [双入口上线记录](deployments/2026-11-23-dual-wss.md)。

EasyTier 会自动创建网卡允许规则。已额外按固定本机地址 `10.10.10.5` 明确阻止 `.2`、`.3` 以外的所有 IPv4 来源，避免网卡重新创建或自动规则覆盖来源限制；IPv6 的 SSH/RDP/SMB/WinRM/RPC 管理端口另设阻止规则。`.2` 重新 SSH 登录已验证，`.3` 和其他节点未逐台实测。

## 查看用户与发卡

查看用户：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File C:\Southside\manage.ps1 users
```

生成 100 张永久卡并保存 TXT：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File C:\Southside\manage.ps1 issue-card -Days forever -Count 100 -OutputFile C:\Southside\cards-permanent.txt
```

文件名必须未使用，父目录必须存在；发卡是实际写库操作。迁移过程没有新增卡密。下载到本机时，在本机终端执行：

```powershell
scp Administrator@10.10.10.5:C:/Southside/cards-permanent.txt .
```

`server/tools/remote_cards.py` 使用 Linux/systemd 路径，不能直接用于新的 Windows 主机；新的管理入口是 `manage.ps1`。

## 后续统一停用旧入口和旧版登录

目前 `SOUTHSIDE_ALLOW_LEGACY_LOGIN=true`，旧域名和旧客户端兼容均继续保留，并沿用原签名私钥。只有决定统一淘汰旧版时，才执行下面的操作：同步两份登录配置，停用旧 Tunnel，再重启。此处只是后续操作说明，本次部署未停用旧入口。

```powershell
$configPath = 'C:\Southside\config\auth.json'
$servicePath = 'C:\Southside\services\southside-auth.xml'
$config = Get-Content -LiteralPath $configPath -Raw | ConvertFrom-Json
$config.SOUTHSIDE_ALLOW_LEGACY_LOGIN = 'false'
$config | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath $configPath -Encoding UTF8
[xml]$service = Get-Content -LiteralPath $servicePath -Raw
$setting = $service.service.env | Where-Object { $_.name -eq 'SOUTHSIDE_ALLOW_LEGACY_LOGIN' }
if ($null -eq $setting) { throw 'Legacy-login service setting is missing' }
$setting.SetAttribute('value', 'false')
$service.Save($servicePath)
Stop-Service SouthsideTunnel
Set-Service SouthsideTunnel -StartupType Disabled
& C:\Southside\manage.ps1 restart
```

恢复兼容时两处改回 `true`，将 `SouthsideTunnel` 改回 Automatic，再执行管理脚本的 `restart`。修改 `auth.json` 单独不会改变 Windows 服务的环境变量；服务启动读取 XML。关闭旧版后，旧客户端重连会被拒绝。

## 更新与恢复

更新发行包前备份 `app\lib`、`config`、`services` 和 PostgreSQL 数据库；不要仅复制正在运行的 PostgreSQL `data` 目录当作一致性备份。按 Tunnel、Web、认证的顺序停止服务后替换整套 JAR，保留签名私钥、数据库配置和 Tunnel 令牌，再启动并检查日志及公网握手。

迁移后新机可能已接受注册、充值和其他写入，不能直接启动旧机的旧数据库恢复服务。回迁前必须先停止新机入口，备份最新数据，准备兼容 PostgreSQL 17 的恢复环境并核对数据后再切换；旧 PostgreSQL 14 不能直接使用 PostgreSQL 17 的数据目录。任意时刻只启用一个生产 Tunnel 来源，避免两套数据库分别接收写入。
