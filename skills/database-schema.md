# Database Design

Tables

competitions
------------
id
name
country

teams
------------
id
name
league

matches
------------
id
competition_id
home_team_id
away_team_id
match_date
home_score
away_score

odds
------------
id
match_id
home_odds
draw_odds
away_odds

predictions
------------
id
match_id
home_win_probability
draw_probability
away_win_probability

bets
------------
id
match_id
market
stake
odds
result
profit



CREATE TABLE team_match_features (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL,
    team_id BIGINT NOT NULL,
    last_10_goals_scored INT,
    last_10_goals_conceded INT,
    avg_goals_scored DECIMAL(5,2),
    avg_goals_conceded DECIMAL(5,2),
    over_1_5_rate DECIMAL(5,2),
    over_2_5_rate DECIMAL(5,2),
    over_3_5_rate DECIMAL(5,2),
    btts_rate DECIMAL(5,2),
    scored_first_rate DECIMAL(5,2),
    win_by_2_plus_rate DECIMAL(5,2)
);

CREATE TABLE head_to_head_features (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL,
    home_team_id BIGINT NOT NULL,
    away_team_id BIGINT NOT NULL,
    h2h_matches_count INT,
    h2h_avg_goals DECIMAL(5,2),
    h2h_over_1_5_rate DECIMAL(5,2),
    h2h_over_2_5_rate DECIMAL(5,2),
    h2h_btts_rate DECIMAL(5,2),
    h2h_home_win_rate DECIMAL(5,2),
    h2h_away_win_rate DECIMAL(5,2)
);

CREATE TABLE market_predictions (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL,
    market_type VARCHAR(100) NOT NULL,
    selection VARCHAR(100) NOT NULL,
    model_probability DECIMAL(6,4),
    bookmaker_odds DECIMAL(6,2),
    implied_probability DECIMAL(6,4),
    value_edge DECIMAL(6,4),
    confidence VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);