ALTER TABLE predictions
    ALTER COLUMN confidence TYPE DECIMAL(6,4)
    USING NULLIF(confidence, '')::DECIMAL(6,4);
