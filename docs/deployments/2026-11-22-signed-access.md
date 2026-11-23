# Signed-access server deployment — 2026-11-22

Historical deployment record: production moved to Windows later on November 22. For the active host and current operations, see [Windows migration](2026-11-22-windows-migration.md) and [remote administration](../remote-server-management.md).

Deployed with operator authorization at **06:18 UTC / 14:18 China Standard Time** to `10.0.0.147`, service `southside-auth.service`.

## Active deployment

- Main JAR: `/opt/southside/lib/southside-auth-server.jar`.
- SHA-256: `27be7c881dd5e21a19595fdb696dfc28397d7fe687e0f09d8f418f62d49e8eb8`.
- `SOUTHSIDE_ALLOW_LEGACY_LOGIN=true` is explicit in `/etc/southside/auth.env`.
- `SOUTHSIDE_ACCESS_KEY_FILE=/etc/southside/access-lease.pk8` uses the existing matching key, owned by `root:southside`, mode `640`.
- All 13 dependency JARs and the account/card implementation match the previous deployment.
- The two existing migration scripts have identical SQL. V2 differs only in its final line ending; Flyway validated both checksums and reported no migration necessary.
- The server package was built after `ab2f7f0` with the additional legacy-login switch. This record does not imply those local changes have been committed or pushed.

## Backup made before replacement

`/opt/southside/backups/before-access-leases-20261122-061127Z`

The backup directory is owned by root with mode `700`; archives and database files have mode `600`.

- `installation.tar.gz`: previous installation, including launchers and all libraries; existing backups and staging are excluded.
- `configuration.tar.gz`: `/etc/southside` (including environment, TLS files and access signing key), systemd unit and drop-ins.
- `southside.dump`: PostgreSQL custom-format dump of database `southside`.
- `postgres-globals.sql`: PostgreSQL roles/global objects; treat as a secret backup.
- `database-contents.txt`, `manifest.json`, `service-state.txt`: dump inventory, file checksums and original service state.
- `deployment.json`, `verification.json`: deployment time, active JAR checksum, initial service state and subsequent verification.
- `rollback.sh`: restores the previous main JAR and authentication environment, then restarts the service.

The PostgreSQL dump was read successfully with `pg_restore --list` and fully decoded with `pg_restore --file=/dev/null`. Both gzip archives passed integrity checks; required members and the old JAR checksum were verified. This is backup validation, not a database restore rehearsal. The backup stays on this host; no off-host copy was made.

Previous main JAR SHA-256: `67d1c1b1d1eca93c3fab03432822e583153785d840152291feb5d15b2287c2a8`.

## Rollback

As root on the server:

```bash
/opt/southside/backups/before-access-leases-20261122-061127Z/rollback.sh
systemctl status southside-auth.service --no-pager
journalctl -u southside-auth.service -n 50 --no-pager
```

The script restores the backed-up main JAR and `/etc/southside/auth.env`. It leaves the current database intact, preserving accounts and other changes made after the backup. It does not restore systemd units or TLS files because the rollout did not change them. The old server supports legacy clients; strengthened clients require the new signed-access server. Keep this limitation in mind when choosing to roll back. The rollback script passed `bash -n`; no rollback was necessary during deployment.

## Verification and limits

- `southside-auth.service` is enabled and active/running; deployment PID was `425088`, with zero automatic restarts.
- The process owns `10.0.0.147:8923`, and the live JAR matches the candidate SHA-256.
- Startup reports `Legacy client login allowed: true`, validates both Flyway migrations, and reports schema version 2 is up to date.
- The service user can read the signing key; the derived public key matches the strengthened client's pinned public key. The key was not regenerated.
- The public `wss://wss.eastsidenel.online/ws/secure` endpoint completed TLS and returned `101 Switching Protocols`. The bounded curl probe ended at its eight-second deadline after the successful upgrade; it sent no authentication message.
- Existing clients completed authentication after restart, with four completion log entries observed by 06:20:59 UTC. At that check the same process was running with zero automatic restarts and no logged warnings/errors or authentication rejections. These entries do not identify the negotiated protocol, so they do not prove both legacy and signed login variants have been exercised.
- Read-only database checks found 60 accounts and 16,410 skin-cache rows, with both migration history entries successful.
- Full strengthened-client authentication, lease renewal/reconnect, actual in-game skin rendering, and the narrow ignored-packet behavior have not been verified in a real game session. The user's installed game JAR was not changed by this deployment.

## Disable legacy login later

Change only this line in `/etc/southside/auth.env`:

```dotenv
SOUTHSIDE_ALLOW_LEGACY_LOGIN=false
```

Then run `systemctl restart southside-auth.service`. The service reads the flag at startup; legacy clients will be rejected after reconnecting, while signed clients retain the new login path.
