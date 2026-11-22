# Native login and runtime access

The client restores the native login entry and checks runtime capabilities independently during client initialization, module activation, module event dispatch, NEL operations, the NEL connection callback, and skin requests. Removing only the login call no longer provides a working authorized native session.

## Signed leases

The server signs a 90-second lease with ECDSA P-256 / SHA-256 (64-byte IEEE P1363 signature). The DLL embeds only the corresponding public key and verifies it with Windows CNG. The signed bytes bind the account, hardware, session token, fresh 32-byte random client challenge, issue/expiry times, audience, and module/NEL/skin capabilities. A monotonic native deadline bounds the accepted lease even if the system clock changes afterward.

The login completion request (`t=12`) includes `cn`. The server returns `lp` (base64 payload) and `ls` (base64 signature) alongside the existing `t=19` login token. The client renews with `t=25` and a fresh challenge at approximately 30-second intervals; `t=26` carries the replacement lease. Reusing an old response, changing its fields, an invalid signature, or an expired lease does not grant access. The server rechecks account status, hardware and subscription on renewal and application requests.

Loss of transport or a valid lease suspends module execution and protected operations while the normal reconnect loop runs. Saved module settings are retained. No debugger checks, process termination tricks, or destructive response is used.

## Compatibility and rollout

**This change is not deployed to the production service.** The existing service JAR and process remain unchanged.

The candidate server remains compatible with old clients: a login completion without `cn` receives the original `t=19` response and keeps the existing session lifetime. Signed renewal and short lease enforcement apply only to a session that negotiated `cn`. An absent signing key does not disable legacy authentication; clients requesting signed authorization receive a clear error. Existing legacy clients do not gain the new local protection automatically.

The strengthened client requires signed authorization and deliberately refuses an old server's unsigned completion. Deploying it therefore requires the compatible candidate server to be rolled out first, at a time approved by the operator. Do not replace an active user's client with this candidate while the old production server is still running.

The server reads a DER PKCS#8 P-256 key from `SOUTHSIDE_ACCESS_KEY_FILE`, default `/etc/southside/access-lease.pk8`. This is server configuration only. A matching private key has been provisioned at that path on the existing host without restarting or updating the live service. It stays on the host, owned by `root:southside` with mode `640`; it is never bundled or committed. Back up that key securely before a future deployment. Changing it requires rebuilding the client's pinned verification key.

## Limits

Local code can ultimately be patched by someone controlling the machine. These layers raise the cost of deleting an entry point or forging a login response; private-key signatures and server-side checks protect service authorization. Compatibility with legacy clients intentionally preserves their existing protocol during the transition.

## Verification

The Java 25 client, native DLL, and Java 21 server distribution build successfully. Bounded manual verification invoked the compiled server lease issuer with a temporary local P-256 key, checked its 90-second lifetime, verified the resulting P1363 signature with Windows CNG, and confirmed an altered payload fails verification. The temporary verification key was removed. All 13 JNI exports pass the obfuscator's rebinding validation; the NEL exception injection is present in the remapped JAR.

No candidate server was deployed or restarted in production. Live old/new-client authentication, lease renewal/reconnect, and in-game skins/ignored packet behavior have not been exercised with this candidate. The production database query is read-only.
