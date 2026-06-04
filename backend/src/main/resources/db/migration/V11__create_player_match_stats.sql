CREATE TABLE player_match_stats (
    id                  BIGSERIAL PRIMARY KEY,
    player_id           BIGINT NOT NULL REFERENCES players(id),
    match_id            BIGINT NOT NULL REFERENCES matches(id),
    minutes_played      INT,
    goals               INT DEFAULT 0,
    assists             INT DEFAULT 0,
    shots               INT DEFAULT 0,
    shots_on_target     INT DEFAULT 0,
    xg                  DECIMAL(5,3),
    xa                  DECIMAL(5,3),
    yellow_cards        INT DEFAULT 0,
    red_cards           INT DEFAULT 0,
    is_starter          BOOLEAN DEFAULT FALSE,
    CONSTRAINT uq_player_match UNIQUE (player_id, match_id)
);

CREATE INDEX idx_pms_player ON player_match_stats(player_id);
CREATE INDEX idx_pms_match ON player_match_stats(match_id);
