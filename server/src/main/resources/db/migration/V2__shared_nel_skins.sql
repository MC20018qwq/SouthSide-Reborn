CREATE TABLE skin_cache (
    skin_id VARCHAR(64) NOT NULL,
    skin_mode SMALLINT NOT NULL CHECK (skin_mode IN (0, 1)),
    value TEXT NOT NULL,
    signature TEXT NOT NULL,
    created_at BIGINT NOT NULL,
    PRIMARY KEY (skin_id, skin_mode)
);

CREATE TABLE skin_sources (
    skin_id VARCHAR(64) NOT NULL,
    skin_mode SMALLINT NOT NULL CHECK (skin_mode IN (0, 1)),
    source_url VARCHAR(2048) NOT NULL,
    reported_by BIGINT REFERENCES accounts(id) ON DELETE SET NULL,
    first_seen BIGINT NOT NULL,
    last_seen BIGINT NOT NULL,
    next_attempt BIGINT NOT NULL,
    attempts INTEGER NOT NULL DEFAULT 0,
    last_error VARCHAR(255),
    PRIMARY KEY (skin_id, skin_mode)
);
CREATE INDEX skin_sources_pending ON skin_sources(next_attempt, first_seen);

CREATE TABLE skin_imports (
    digest VARCHAR(64) PRIMARY KEY,
    row_count INTEGER NOT NULL,
    imported_at BIGINT NOT NULL
);
