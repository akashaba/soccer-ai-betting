CREATE TABLE market_predictions (
    id                  BIGSERIAL PRIMARY KEY,
    match_id            BIGINT NOT NULL REFERENCES matches(id),
    market_type         VARCHAR(100) NOT NULL,
    selection           VARCHAR(100) NOT NULL,
    model_probability   DECIMAL(6,4),
    bookmaker_odds      DECIMAL(6,2),
    implied_probability DECIMAL(6,4),
    value_edge          DECIMAL(6,4),
    confidence          VARCHAR(20),
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_market_pred UNIQUE (match_id, market_type, selection)
);

CREATE INDEX idx_market_pred_match ON market_predictions(match_id);
CREATE INDEX idx_market_pred_edge ON market_predictions(value_edge);
