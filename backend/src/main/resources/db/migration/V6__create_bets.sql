CREATE TABLE bets (
    id         BIGSERIAL PRIMARY KEY,
    match_id   BIGINT NOT NULL REFERENCES matches(id),
    market     VARCHAR(100) NOT NULL,
    selection  VARCHAR(100),
    stake      DECIMAL(10,2) NOT NULL,
    odds       DECIMAL(6,2) NOT NULL,
    result     VARCHAR(20) DEFAULT 'PENDING',  -- WIN, LOSS, VOID, PENDING
    profit     DECIMAL(10,2),
    placed_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    settled_at TIMESTAMP
);

CREATE INDEX idx_bets_match_id ON bets(match_id);
CREATE INDEX idx_bets_result ON bets(result);
