# Windows production migration — 2026-11-22

The operator authorized moving Southside production to `45.125.46.114` and stopping the previous deployment after backup. The original public endpoint remains `wss://wss.eastsidenel.online/ws/secure`.

## Cutover

All times below are UTC / China Standard Time (UTC+8), on November 22, 2026.

- 15:46:05 / 23:46:05: old Cloudflare connector, auth and nginx stopped; auth PID became zero. New auth was also stopped before replacing its initial snapshot.
- 15:46:07 / 23:46:07: final frozen database dump completed and decoded successfully.
- 15:47:09 / 23:47:09: new auth started after final restore and complete table/sequence comparison.
- 15:47:33 / 23:47:33: new Cloudflare connector registered and received the existing hostname route. All four connections registered by 15:47:36.
- 15:48:09 / 23:48:09: public TLS hostname validation and HTTP WebSocket upgrade returned `101 Switching Protocols`, with a valid `Sec-WebSocket-Accept`.
- 15:48:44 / 23:48:44: old auth, cloudflared, nginx, PostgreSQL umbrella and PostgreSQL 14 cluster confirmed stopped and disabled. The old cluster's `start.conf` is `manual`.
- 15:51:37 / 23:51:37: new service status, configuration, listeners, production files and backup checksums rechecked.

The new connector was started only after the old connector and auth were stopped. The initial online dump was replaced by a final frozen dump; the two servers did not accept production traffic simultaneously.

## New installation

- Windows Server 2022 Datacenter x64; SSH `Administrator@45.125.46.114`.
- Root `C:\Southside`; application JARs in `C:\Southside\app\lib`.
- Temurin JRE 21.0.13.1+2; PostgreSQL 17.12; cloudflared 2026.11.1; WinSW 2.12.0.
- `SouthsidePostgreSQL` runs as NetworkService; `SouthsideAuth` and `SouthsideTunnel` run as LocalService. All are Running, Automatic, with failure recovery configured.
- PostgreSQL listens only on `127.0.0.1:5432`; auth listens only on `127.0.0.1:8080`.
- Existing remotely managed Tunnel routes the original hostname to `http://127.0.0.1:8080`. It uses HTTP/2 transport, with four registered connections. No nginx is required on the new host.
- `SOUTHSIDE_CLOUDFLARE_TUNNEL=true`; `SOUTHSIDE_ALLOW_LEGACY_LOGIN=true`.
- All 14 production JARs are byte-for-byte identical to the frozen old installation. Main JAR SHA-256: `27be7c881dd5e21a19595fdb696dfc28397d7fe687e0f09d8f418f62d49e8eb8`.
- The original access signing private key, database application credentials and Tunnel token were retained. The signing-key hash matches the old backup. No credentials are stored in this record.
- Current local client/server work was not built into this deployment. This migration does not commit or push repository changes.

## Data verification

Before new auth started, every table's row count and deterministic hash of the sorted JSON row hashes matched the old frozen database. The public sequence metadata and values also matched, including `accounts_id_seq.last_value=116`.

| Table | Rows | Fingerprint |
| --- | ---: | --- |
| `accounts` | 62 | `0741950154dc9e81b30c9d023a7133ca` |
| `activation_cards` | 118 | `cc96b67589c7aed370fe31dedc2991ca` |
| `flyway_schema_history` | 2 | `2965d6ef664cb557a398dbcdb402b00a` |
| `request_replays` | 0 | `d41d8cd98f00b204e9800998ecf8427e` |
| `skin_cache` | 16,497 | `9f6f670e6e12edec10799368e1bf92ec` |
| `skin_imports` | 1 | `74e8d7937a8c440fc2c1317bb12c69c2` |
| `skin_sources` | 90 | `bbd786de52a268e49d5ca1734613c2e2` |

These are frozen cutover counts, not live totals after new production writes. Database roles were prepared on the new cluster; the application account connects successfully and Flyway validates the same two migrations without applying changes.

## Backups

Initial complete installation/configuration and online database snapshot:

- Old host: `/opt/southside/backups/before-windows-migration-20261122-153308Z`.
- Local workstation: `F:\Southside-Migration-20261122\old-backup`.
- New host: `C:\Southside\backups`.

Final frozen database, globals, table fingerprints and PostgreSQL configuration:

- Old host: `/opt/southside/backups/final-windows-cutover-20261122-154605Z`.
- Local workstation: `F:\Southside-Migration-20261122\final-backup`.
- New host: `C:\Southside\backups\final-cutover`.

The initial archives passed gzip checks and the dumps passed `pg_restore --list` plus full decoding. The final dump was actually restored into PostgreSQL 17 and compared before activating auth. SHA-256 was checked after transfer. Backup directories contain database credentials, account data and private keys; filesystem access is restricted to administrators, with service accounts granted only their runtime/configuration access.

| Final backup file | Bytes | SHA-256 |
| --- | ---: | --- |
| `southside.dump` | 10,841,238 | `6a2a87ef0674aeafa4592fe0461c7b7bdfae84a393e967eb7c4c36dc1f976879` |
| `postgres-globals.sql` | 765 | `bad47883702767ff344f36ea5b5afb728d822d0652caa23df2bb3d52ecd7e66b` |
| `fingerprints.json` | 915 | `e47b3065f06b573125a37cf4c12abc3a437265cbb345e4598fc4c6591ff48eb2` |
| `database-contents.txt` | 2,354 | `1ea6d44e666df48962ec92446f13674cf859c6f4af5cbca5383f73e67ee0ff22` |
| `postgres-configuration.tar.gz` | 13,040 | `fec8ea6dc9435b0634119068068f5c9894c4f76c190dac30e46c5ed80fdcb272` |

`final-backup-manifest.json` and `deployment-verification.json` are in local staging; the new backup directory also contains `manifest.json`, `restored-fingerprints.json` and `deployment-verification.json`.

## Verification limits

- Verified database restoration, every table and sequence, unchanged production binaries/signing key, Flyway startup, loopback listeners, Windows service status, Tunnel registration and public TLS/WebSocket handshake.
- At 15:51:37 UTC there were no auth warnings/errors and no Tunnel error entries. There were zero completed client-authentication entries after deployment, so this migration has not established a successful real client login.
- Legacy and signed client login, IRC messaging, lease renewal/reconnect, and in-game skins were not exercised in a game session during this migration. The enabled compatibility flag is not proof that both protocols have been manually exercised.
- Automatic startup and recovery are configured and inspected; the machine was not rebooted and no failure was injected.
- No cards were issued and no existing accounts were edited for verification.

## Operations and rollback

Use `C:\Southside\manage.ps1`; see [remote administration](../remote-server-management.md) for status, restart, logs, users and card issuance. Its syntax and `status` action were checked on the new host. The Linux `remote_cards.py` helper does not target the new Windows layout.

Old SSH and files remain available, but old auth/Tunnel/database services must stay stopped. The old auth wrapper returned status 143 when terminated; the zero PID confirmed exit, and its failed state was cleared after retirement.

Do not restart the old snapshot as production after the new service may have accepted writes. A return migration must first stop new ingress/auth, capture the current database, restore into a compatible PostgreSQL environment and verify the current data before switching the connector. PostgreSQL 17 data directories cannot be opened by the old PostgreSQL 14 server; a downgrade must not be assumed to work. Keep exactly one production connector enabled during any subsequent cutover.
