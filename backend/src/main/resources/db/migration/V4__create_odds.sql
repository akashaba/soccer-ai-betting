CREATE TABLE odds (
    id              BIGSERIAL PRIMARY KEY,
    match_id        BIGINT NOT NULL REFERENCES matches(id),
    bookmaker       VARCHAR(50) DEFAULT 'B365',
    home_odds       DECIMAL(6,2),
    draw_odds       DECIMAL(6,2),
    away_odds       DECIMAL(6,2),
    over_2_5_odds   DECIMAL(6,2),
    under_2_5_odds  DECIMAL(6,2),
    btts_yes_odds   DECIMAL(6,2),
    btts_no_odds    DECIMAL(6,2),
    is_closing      BOOLEAN DEFAULT FALSE,
    recorded_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_odds_match_bookmaker_closing UNIQUE (match_id, bookmaker, is_closing)
);

CREATE INDEX idx_odds_match_id ON odds(match_id);
