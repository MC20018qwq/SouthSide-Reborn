# EasyTier management and direct WSS preparation — 2026-11-23

> 后续状态：2026-11-23 17:04（北京时间）已上线 `wss.fandmc.cn`，保留 `wss.eastsidenel.online` 和旧版登录。参见 [双入口上线记录](2026-11-23-dual-wss.md)。下文保留当天早先的准备和网络检查记录，其中“未上线/待过白”描述是当时状态。

## Initial production snapshot

The Windows production host remains `45.125.46.114`, with PostgreSQL and auth running unchanged. SSH and RDP are now private, through EasyTier `10.10.10.5`. Only `10.10.10.2` and `10.10.10.3` are allowed to reach management services.

The requested direct endpoint is `wss://wss.codexus.today/ws/secure`. Its A record points to this host, but the hosting network intercepts the domain before requests reach Caddy. As of this operation, direct WSS is **not live**. The existing endpoint passed a public TLS/WebSocket 101 and ping/pong check at 12:32 China Standard Time. `SouthsideTunnel` remains running to preserve the current production login endpoint; Caddy is stopped with Manual startup pending domain approval.

## EasyTier installed

- Official Windows x64 release `2.6.4-8428a89d`, release archive SHA-256 `27af91e270e554709b048bd32327fefd2dfce5062ae1e8701af7550c6f525f84`, checked against the publisher's GitHub release asset digest.
- Root `C:\EasyTier`, Windows service `EasyTier`, LocalSystem account, Automatic startup and restart-on-failure.
- Configuration `C:\EasyTier\easytier.toml` preserves the provided hostname, instance name and ID, network identity, peers, fixed `10.10.10.5/24`, listeners and `et_3_qlqe` device name. The network secret is not in this repository.
- RPC management is explicitly bound to `127.0.0.1:15888` using service command-line arguments and a loopback RPC whitelist. The initial TOML-only setting was not honored by this release. After a service restart, the actual listener was verified at 12:33:55 China Standard Time and private SSH reauthenticated. CLI and service logs remain local to the protected installation.
- TCP/UDP `11010` and UDP `11011` are allowed for `easytier-core.exe`.
- Configuration validation passed. The Windows service started at 12:23:56 China Standard Time. Peer and route inspection confirmed direct connectivity to `10.10.10.2` and the configured network.

## Firewall change and validation

At 12:25 China Standard Time, 55 prior inbound allow rules were disabled. This includes public SSH, RDP, WinRM, discovery and application rules. All firewall profiles are enabled with default inbound Block.

Allowed application ingress:

| Scope | Protocol/ports | Rule restrictions |
| --- | --- | --- |
| Public WSS and certificate validation | TCP 80,443 | Caddy executable |
| EasyTier transport | TCP 11010; UDP 11010,11011 | EasyTier executable |
| Private management | TCP/UDP and ICMP echo | Local `10.10.10.5`, interface `et_3_qlqe`, remote `10.10.10.2` or `10.10.10.3` |

Necessary system DHCP and ICMP rules remain. Explicit public-interface blocks also cover SSH, RPC, SMB, RDP, WinRM and Windows management/discovery ports. PostgreSQL/auth remain loopback-only. No new public database port was opened.

Before restricting public SSH, a separate SSH connection to `10.10.10.5` authenticated successfully and showed remote source `10.10.10.2`. A temporary five-minute firewall rollback task was armed during the change and removed after a fresh private connection and external checks passed.

Manual observations at 12:26 China Standard Time:

- Private `10.10.10.5:22` authenticated; private `10.10.10.5:3389` accepted TCP.
- Public `45.125.46.114:22`, `3389`, `445`, `5985` timed out.
- Public 80,443 and TCP11010 accepted connections while Caddy was running. Caddy was subsequently stopped pending domain approval.
- `.3` is included in the effective firewall rule but was not online for a connection check. Other peer denial is established by the inspected policy, not by an actual connection attempt from another peer.
- Automatic service startup is configured; no server reboot was performed. RDP TCP connectivity was verified without starting a graphical login session.

Use `ssh Administrator@10.10.10.5` and RDP `10.10.10.5:3389` from either allowed node. See [remote management](../remote-server-management.md).

## Direct WSS prepared

- Caddy `2.11.9` Windows amd64; release ZIP SHA-256 `ad93112d335ee687100c4c9f11bced16ca590377976b7fe7883882b9e797e472`, verified against the publisher's release digest.
- Runtime `C:\Southside\runtime\caddy.exe`; service `SouthsideWeb` runs as LocalService. It is currently **Stopped / Manual**.
- Configuration `C:\Southside\config\Caddyfile`, certificate/account storage `C:\Southside\caddy-data`, diagnostics `C:\Southside\logs\southside-web.err.log`.
- Caddy configuration validates; it routes only `/ws/secure` to `127.0.0.1:8080`, returns 404 for other paths, and overwrites `X-Forwarded-For` with its TCP peer. It removes incoming `CF-Connecting-IP`.
- The backend adds `SOUTHSIDE_REVERSE_PROXY`, trusting one numeric `X-Forwarded-For` address only on a loopback connection. Existing Cloudflare mode remains separately supported. This code compiled but is **staged, not yet deployed**.
- Staged backend/configuration: `C:\Southside\staging\direct-wss`. Candidate flags: `SOUTHSIDE_REVERSE_PROXY=true`, `SOUTHSIDE_CLOUDFLARE_TUNNEL=false`. Current production configuration is unchanged.
- Client native endpoint is hardcoded to `wss://wss.codexus.today/ws/secure`; no environment override was added.
- `gradlew.bat :server:distZip remapJar --offline` passed. The candidate JAR embeds the newly built DLL, with its optimized URL fragments inspected. The backend archive changes are limited to AuthServer, ServerConfig and ServerMain classes.
- Client candidate: `build/libs/southside-3.0.0-codexus-direct-wss-20261123.jar`, SHA-256 `6eede190918d938a71779dc0bf572408e52564217dd80f363ddf391b6c2bd890`.
- Server candidate SHA-256 `0b7a7b879c00baa72d1c42d13efa5f55d5bf01029a36f53a16c95f8d9b98aec7`.

The new client candidate cannot authenticate until the new domain becomes reachable and production is switched. The old hardcoded-domain clients will need replacement after the Tunnel is retired.

## External blocker and next cutover

Direct public HTTP to `45.125.46.114` with Host `wss.codexus.today` returns status 404, `Server: Apache`, and the page title **“很抱歉，请联系机房域名过白”**. The same request with the IP as Host reaches Caddy and returns 308. A server-local request for the domain also returns Caddy's 308. Public TLS using SNI `wss.codexus.today` is reset. This isolates the observed block to the domain-aware hosting ingress, before the configured origin.

Let's Encrypt HTTP-01 failed because it received the hosting 404; TLS-ALPN validation failed with connection reset. No trusted domain certificate was issued. Caddy was stopped to avoid repeating these failed validations.

The operator needs the hosting provider to allow `wss.codexus.today` in its HTTP Host / TLS SNI domain whitelist. After that:

1. Start `SouthsideWeb` and confirm certificate issuance plus public TLS hostname validation.
2. Make a fresh production backup; stop the old Tunnel and auth, deploy the staged backend and both candidate configurations, restart auth and web, and verify a public WebSocket handshake plus ping/pong through the new endpoint.
3. Set `SouthsideWeb` to Automatic and `SouthsideTunnel` to Disabled only after the direct path succeeds. Use the new client candidate for actual login/IRC verification.

Do not switch to unencrypted WS, bypass certificate checks, or change to an unrelated public port to conceal the hosting restriction. Do not enable both old Tunnel traffic and the direct-only proxy-header configuration at the same time.

## Backups and recovery

Before installation, current binaries, configuration, service definitions and database were saved at:

- Server: `C:\Southside\backups\before-direct-wss-20261123-0415Z`.
- Local: `F:\Southside-Direct-WSS-20261123`.

`installation.zip` SHA-256: `8b5fe18f918ca6e62387dc10df8bdf39990480a5514d5c61301693e3c1cabac2`.

`southside.dump` SHA-256: `29b4e6b5e8e0f64b9718bb362f6fa5e9806d4baf31a01166efa57805dcf6ef35`; the PostgreSQL 17 dump decoded successfully. This is an online pre-change snapshot; the domain preparation has not changed production database rows.

The server backup also contains the exported pre-change `firewall.wfw`, original rule inventory, disabled-rule inventory and final state. Local copies are `firewall-before.wfw`, `firewall-before.json`, `private-access-verification.json` and `final-state.json`. These locations are protected; installation/configuration archives include credentials.

If EasyTier management becomes unavailable, use the provider's console. Restoring `firewall.wfw` is an emergency recovery action that reopens the previous public management rules; it is not part of normal operation. There is no pending automatic rollback task. No Git commit or push was requested or performed.
