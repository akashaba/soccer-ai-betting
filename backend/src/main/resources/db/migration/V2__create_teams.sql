CREATE TABLE teams (
    id             BIGSERIAL PRIMARY KEY,
    name           VARCHAR(150) NOT NULL,
    short_name     VARCHAR(50),
    tla            VARCHAR(10),
    competition_id BIGINT REFERENCES competitions(id),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_team_name_competition UNIQUE (name, competition_id)
);
