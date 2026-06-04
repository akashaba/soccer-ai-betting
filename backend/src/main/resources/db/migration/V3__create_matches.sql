CREATE TABLE matches (
    id               BIGSERIAL PRIMARY KEY,
    competition_id   BIGINT NOT NULL REFERENCES competitions(id),
    home_team_id     BIGINT NOT NULL REFERENCES teams(id),
    away_team_id     BIGINT NOT NULL REFERENCES teams(id),
    match_date       TIMESTAMP NOT NULL,
    season           VARCHAR(10),
    status           VARCHAR(30) DEFAULT 'SCHEDULED',
    -- Full-time scores
    home_score       INT,
    away_score       INT,
    -- Half-time scores
    hthg             INT,
    htag             INT,
    htr              VARCHAR(1),
    -- Shots
    hs               INT,
    as_shots         INT,
    hst              INT,
    ast              INT,
    -- Fouls / corners / cards
    hf               INT,
    af               INT,
    hc               INT,
    ac               INT,
    hy               INT,
    ay               INT,
    hr               INT,
    ar               INT,
    -- Derived
    result           VARCHAR(1),  -- H, D, A
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_match UNIQUE (competition_id, home_team_id, away_team_id, match_date)
);

CREATE INDEX idx_matches_date ON matches(match_date);
CREATE INDEX idx_matches_home_team ON matches(home_team_id);
CREATE INDEX idx_matches_away_team ON matches(away_team_id);
CREATE INDEX idx_matches_status ON matches(status);
