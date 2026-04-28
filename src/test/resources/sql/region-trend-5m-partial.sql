INSERT INTO city (city_id, region_id, city_name, region_name, country, enriched_at)
VALUES ('99999999-9999-9999-9999-999999999999',
        '88888888-8888-8888-8888-888888888888',
        'Katowice', 'Śląskie', 'PL', now());

-- One mid-month measurement per month for 5 consecutive months ending one month ago.
INSERT INTO measurement (sensor_id, city_id, pm10, co, no2, measured_at)
SELECT gen_random_uuid(),
       '99999999-9999-9999-9999-999999999999',
       1 + offset_idx, 10 + offset_idx, 1,
       (date_trunc('month', now() AT TIME ZONE 'UTC') - ((5 - offset_idx) || ' month')::interval)::timestamp + interval '14 days 12 hours'
FROM generate_series(0, 4) AS offset_idx;
