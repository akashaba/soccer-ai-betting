CREATE TABLE predictions (
    id                     BIGSERIAL PRIMARY KEY,
    match_id               BIGINT NOT NULL REFERENCES matches(id),
    home_win_probability   DECIMAL(6,4),
    draw_probability       DECIMAL(6,4),
    away_win_probability   DECIMAL(6,4),
    model_version          VARCHAR(20),
    confidence             VARCHAR(20),
    created_at             TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_prediction_match UNIQUE (match_id)
);
