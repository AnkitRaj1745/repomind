CREATE TABLE users (
                       id            BIGSERIAL PRIMARY KEY,
                       github_id     BIGINT       NOT NULL UNIQUE,
                       login         VARCHAR(100) NOT NULL,
                       name          VARCHAR(200),
                       avatar_url    VARCHAR(500),
                       created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
                       last_login_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);