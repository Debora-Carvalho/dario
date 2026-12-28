UPDATE missao
SET xp =
    CASE
        WHEN xp <= 10 THEN 5
        WHEN xp <= 20 THEN 10
        WHEN xp <= 30 THEN 15
        ELSE 20
    END;

ALTER TABLE missao
    ADD CONSTRAINT chk_missao_xp_range
        CHECK (xp BETWEEN 5 AND 20);
