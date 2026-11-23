# Native login and runtime access

The client restores the native login entry and checks runtime capabilities independently during client initialization, module activation, module event dispatch, NEL operations, and the NEL connection callback. Direct local skin rendering does not use the authorization transport. Removing only the login call no longer provides a working authorized native session.

## Signed leases

The server signs a 90-second lease with ECDSA P-256 / SHA-256 (64-byte IEEE P1363 signature). The DLL embeds only the corresponding public key and verifies it with Windows CNG. The signed bytes bind the account, hardware, session token, fresh 32-byte random client challenge, issue/expiry times, audience, and module/NEL/skin capabilities. A monotonic native deadline bounds the accepted lease even if the system clock changes afterward.

The login completion request (`t=12`) includes `cn`. The server returns `lp` (base64 payload) and `ls` (base64 signature) alongside the existing `t=19` login token. The client renews with `t=25` and a fresh challenge at approximately 30-second intervals; `t=26` carries the replacement lease. Reusing an old response, changing its fields, an invalid signature, or an expired lease does not grant access. The server rechecks account status, hardware and subscription on renewal and application requests.

A transient loss of transport keeps the previously verified lease until its original monotonic expiration while the reconnect loop runs. Reconnecting the same account and connection timeouts do not clear that lease or extend it. An explicit authentication rejection, a server policy close (1008), invalid signed authorization, or starting a different login flow clears it immediately; expiration still suspends module execution and protected operations. IRC chat and presence always require a live authenticated transport. Saved module settings are retained. Authorization handling does not explicitly close the Minecraft game connection or NEL relay. No debugger checks, process termination tricks, or destructive response is used.

## Compatibility and rollout

**Deployed to production on 2026-11-22 at 06:18 UTC (14:18 China Standard Time).** The service at `10.0.0.147` runs the signed-access server with `SOUTHSIDE_ALLOW_LEGACY_LOGIN=true`. See [the deployment record](deployments/2026-11-22-signed-access.md) for the backup, artifact checksum, verification and rollback command.

The server remains compatible with old clients by default (`SOUTHSIDE_ALLOW_LEGACY_LOGIN=true`): a login completion without `cn` receives the original `t=19` response and keeps the existing session lifetime. Signed renewal and short lease enforcement apply only to a session that negotiated `cn`. An absent signing key does not disable legacy authentication; clients requesting signed authorization receive a clear error. Existing legacy clients do not gain the new local protection automatically.

Set the server-only boolean `SOUTHSIDE_ALLOW_LEGACY_LOGIN=false` in `/etc/southside/auth.env` and restart `southside-auth.service` when legacy access should end. No rebuild is needed. The server rejects an unsigned completion before marking the session authenticated, issuing its login token, or joining IRC. New signed clients use the same verification and renewal path in either mode. A present but invalid challenge never falls back to legacy mode. The setting is read at startup; existing sockets disconnect on restart and old clients then fail to log in again. The live host explicitly sets this option to `true` in `/etc/southside/auth.env`.

The strengthened client requires signed authorization and deliberately refuses an old server's unsigned completion. The compatible server is now deployed, so the server prerequisite for this client is satisfied. Rolling the server back to the previous unsigned version would prevent strengthened clients from completing authentication.

The server reads a DER PKCS#8 P-256 key from `SOUTHSIDE_ACCESS_KEY_FILE`, default `/etc/southside/access-lease.pk8`. This is server configuration only. The deployed service loads the existing matching private key at that path. It stays on the host, owned by `root:southside` with mode `640`; it is never bundled or committed. The key is included in the root-only configuration backup made before this deployment. Changing it requires rebuilding the client's pinned verification key.

## Limits

Local code can ultimately be patched by someone controlling the machine. These layers raise the cost of deleting an entry point or forging a login response; private-key signatures and server-side checks protect service authorization. Compatibility with legacy clients intentionally preserves their existing protocol during the transition.

## Verification

The Java 25 client, native DLL, and Java 21 server distribution build successfully. Bounded manual verification invoked the compiled server lease issuer with a temporary local P-256 key, checked its 90-second lifetime, verified the resulting P1363 signature with Windows CNG, and confirmed an altered payload fails verification. The temporary verification key was removed. All 13 JNI exports pass the obfuscator's rebinding validation; the NEL exception injection is present in the remapped JAR.

Production startup validated both existing Flyway migrations and required no schema changes. The deployed JAR checksum matches the build, the process owns port 8923, and the public Cloudflare WebSocket endpoint returned HTTP 101. Existing clients completed authentication after restart, with four completion log entries observed by 06:20:59 UTC. The startup configuration explicitly enables legacy login, and the service can read the signing key whose public key matches the DLL. The authentication log does not distinguish signed from legacy sessions, so these reconnects do not establish that both protocol variants were exercised. A complete strengthened-client login, signed renewal/reconnect, and in-game skins/ignored packet behavior remain unverified in a real game session.


## Transient authentication disconnects (2026-11-22)

The previous native path revoked a still-valid lease in both `disconnected()` and the start of `request()`. Because module enabled checks and event dispatch use `access()`, this immediately suspended running modules during each transport reconnection. The NEL encryption-request callback also requires that capability; it runs during game login, not as a periodic play-state check. This coupling is confirmed in source, but the available 15:29:45 disconnect report describes the separate Via entity-data error, so it does not prove the cause of the subsequently reported kick.

The client now distinguishes transport authentication from local capabilities backed by the already verified lease. Only reconnecting the same saved account may retain it, and the original deadline remains unchanged. Network errors and timeouts preserve only the remaining signed time; actual protocol/authentication rejection still revokes it. No Minecraft disconnect handler or relay shutdown was added or removed. A prolonged outage can still exhaust the lease and suspend protected functionality; this change is not an indefinite offline authorization mode.
