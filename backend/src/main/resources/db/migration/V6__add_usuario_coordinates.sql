ALTER TABLE usuario
ADD COLUMN latitude DOUBLE PRECISION,
ADD COLUMN longitude DOUBLE PRECISION;

ALTER TABLE usuario
ADD CONSTRAINT chk_usuario_latitude
    CHECK (latitude IS NULL OR latitude BETWEEN -90 AND 90);

ALTER TABLE usuario
ADD CONSTRAINT chk_usuario_longitude
    CHECK (longitude IS NULL OR longitude BETWEEN -180 AND 180);