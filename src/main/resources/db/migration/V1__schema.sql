CREATE TABLE city (
    city_id      UUID PRIMARY KEY,
    region_id    UUID NOT NULL,
    city_name    VARCHAR(200) NOT NULL,
    region_name  VARCHAR(200) NOT NULL,
    country      VARCHAR(100) NOT NULL,
    enriched_at  TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_city_region ON city(region_id);

CREATE TABLE city_enrichment_queue (
    city_id        UUID PRIMARY KEY,
    first_seen_at  TIMESTAMPTZ NOT NULL,
    last_attempt   TIMESTAMPTZ,
    attempts       INT NOT NULL DEFAULT 0,
    last_error     TEXT
);

CREATE TABLE measurement (
    id          BIGSERIAL PRIMARY KEY,
    sensor_id   UUID NOT NULL,
    city_id     UUID NOT NULL,
    pm10        NUMERIC(10,3) NOT NULL CHECK (pm10 >= 0),
    co          NUMERIC(10,3) NOT NULL CHECK (co   >= 0),
    no2         NUMERIC(10,3) NOT NULL CHECK (no2  >= 0),
    measured_at TIMESTAMPTZ NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_sensor_measured UNIQUE (sensor_id, measured_at)
);
CREATE INDEX idx_meas_city_time ON measurement (city_id, measured_at DESC);
CREATE INDEX idx_meas_time      ON measurement (measured_at);
