CREATE TABLE users (
 id VARCHAR(36) PRIMARY KEY, username VARCHAR(64) NOT NULL UNIQUE, password_hash VARCHAR(256) NOT NULL,
 banned BOOLEAN NOT NULL DEFAULT FALSE, hwid VARCHAR(64),
 expires_at BIGINT NOT NULL DEFAULT 0 CHECK(expires_at>=-1), created_at BIGINT NOT NULL
);
CREATE TABLE sessions (
 id VARCHAR(36) PRIMARY KEY, user_id VARCHAR(36) NOT NULL REFERENCES users(id),
 public_key VARCHAR(256) NOT NULL, hwid VARCHAR(64) NOT NULL, access_hash VARCHAR(64) NOT NULL UNIQUE,
 refresh_hash VARCHAR(64) NOT NULL UNIQUE, access_until BIGINT NOT NULL, refresh_until BIGINT NOT NULL,
 revoked_at BIGINT, version VARCHAR(64) NOT NULL,
 risk TEXT NOT NULL, created_at BIGINT NOT NULL
);
CREATE INDEX sessions_user_idx ON sessions(user_id);
CREATE TABLE refresh_history (token_hash VARCHAR(64) PRIMARY KEY, session_id VARCHAR(36) NOT NULL REFERENCES sessions(id), expires_at BIGINT NOT NULL);
CREATE TABLE card_batches (id VARCHAR(36) PRIMARY KEY, duration_seconds BIGINT NOT NULL CHECK(duration_seconds>=0),
 permanent BOOLEAN NOT NULL, note VARCHAR(512) NOT NULL, created_at BIGINT NOT NULL,
 CHECK(permanent OR duration_seconds>0));
CREATE TABLE cards (id VARCHAR(36) PRIMARY KEY, code_hash VARCHAR(64) NOT NULL UNIQUE,
 batch_id VARCHAR(36) NOT NULL REFERENCES card_batches(id), state VARCHAR(8) NOT NULL CHECK(state IN ('UNUSED','USED','VOID')),
 redeemed_by VARCHAR(36) REFERENCES users(id), redeemed_at BIGINT,
 CHECK((state='USED' AND redeemed_by IS NOT NULL AND redeemed_at IS NOT NULL) OR (state<>'USED' AND redeemed_by IS NULL AND redeemed_at IS NULL)));
CREATE TABLE audit_log (id VARCHAR(36) PRIMARY KEY, actor VARCHAR(128) NOT NULL, action VARCHAR(64) NOT NULL,
 target VARCHAR(128) NOT NULL, detail VARCHAR(1024) NOT NULL, created_at BIGINT NOT NULL);
CREATE INDEX audit_time_idx ON audit_log(created_at);
CREATE TABLE client_versions (version VARCHAR(64) PRIMARY KEY, min_protocol INT NOT NULL, enabled BOOLEAN NOT NULL, updated_at BIGINT NOT NULL);
CREATE TABLE request_nonces (nonce VARCHAR(64) PRIMARY KEY, expires_at BIGINT NOT NULL);
CREATE INDEX nonce_expiry_idx ON request_nonces(expires_at);
CREATE TABLE challenges (id VARCHAR(64) PRIMARY KEY, username VARCHAR(64) NOT NULL, key_hash VARCHAR(64) NOT NULL,
 ip VARCHAR(128) NOT NULL, expires_at BIGINT NOT NULL);
