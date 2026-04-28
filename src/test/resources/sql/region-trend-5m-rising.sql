INSERT INTO city (city_id, region_id, city_name, region_name, country, enriched_at)
VALUES ('eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
        'ffffffff-ffff-ffff-ffff-ffffffffffff',
        'Gliwice', 'Śląskie', 'PL', now());

-- 5 consecutive months ending one month ago. Each month gets two measurements
-- (first and last day at 12:00 UTC). CO rises strictly month-by-month, PM10 stays flat.
INSERT INTO measurement (sensor_id, city_id, pm10, co, no2, measured_at)
SELECT gen_random_uuid(),
       'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
       5, 10 + offset_idx, 1,
       (date_trunc('month', now() AT TIME ZONE 'UTC') - ((5 - offset_idx) || ' month')::interval)::timestamp + interval '12 hours'
FROM generate_series(0, 4) AS offset_idx;

INSERT INTO measurement (sensor_id, city_id, pm10, co, no2, measured_at)
SELECT gen_random_uuid(),
       'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
       5, 10 + offset_idx, 1,
       (date_trunc('month', now() AT TIME ZONE 'UTC') - ((4 - offset_idx) || ' month')::interval)::timestamp - interval '12 hours'
FROM generate_series(0, 4) AS offset_idx;
