CREATE TABLE team_match_features (
    id                    BIGSERIAL PRIMARY KEY,
    match_id              BIGINT NOT NULL REFERENCES matches(id),
    team_id               BIGINT NOT NULL REFERENCES teams(id),
    is_home               BOOLEAN NOT NULL,
    -- Last 10
    matches_played_last10 INT,
    wins_last10           INT,
    draws_last10          INT,
    losses_last10         INT,
    goals_scored_last10   INT,
    goals_conceded_last10 INT,
    avg_goals_scored      DECIMAL(5,2),
    avg_goals_conceded    DECIMAL(5,2),
    clean_sheets          INT,
    failed_to_score       INT,
    -- Over rates
    over_1_5_rate         DECIMAL(5,4),
    over_2_5_rate         DECIMAL(5,4),
    over_3_5_rate         DECIMAL(5,4),
    over_4_5_rate         DECIMAL(5,4),
    -- Market rates
    btts_rate             DECIMAL(5,4),
    scored_first_rate     DECIMAL(5,4),
    conceded_first_rate   DECIMAL(5,4),
    first_half_goal_rate  DECIMAL(5,4),
    second_half_goal_rate DECIMAL(5,4),
    win_by_2_plus_rate    DECIMAL(5,4),
    lose_by_2_plus_rate   DECIMAL(5,4),
    created_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_tmf_match_team UNIQUE (match_id, team_id)
);
