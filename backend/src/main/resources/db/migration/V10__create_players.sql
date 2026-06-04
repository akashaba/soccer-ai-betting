CREATE TABLE players (
    id             BIGSERIAL PRIMARY KEY,
    name           VARCHAR(150) NOT NULL,
    team_id        BIGINT REFERENCES teams(id),
    position       VARCHAR(30),
    nationality    VARCHAR(100),
    date_of_birth  DATE,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
