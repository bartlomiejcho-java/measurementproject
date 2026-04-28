INSERT INTO city (city_id, region_id, city_name, region_name, country, enriched_at)
VALUES ('cccccccc-cccc-cccc-cccc-cccccccccccc',
        'dddddddd-dddd-dddd-dddd-dddddddddddd',
        'X', 'Y', 'PL', now());

INSERT INTO measurement (sensor_id, city_id, pm10, co, no2, measured_at)
VALUES (gen_random_uuid(),
        'cccccccc-cccc-cccc-cccc-cccccccccccc',
        1, 1, 1, now() - interval '60 seconds');
