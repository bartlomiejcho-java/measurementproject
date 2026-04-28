INSERT INTO city (city_id, region_id, city_name, region_name, country, enriched_at)
VALUES ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
        'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
        'Ruda Śląska', 'Śląskie', 'Poland', now());

INSERT INTO measurement (sensor_id, city_id, pm10, co, no2, measured_at)
VALUES (gen_random_uuid(),
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
        0.27, 12.39, 21.24, now() - interval '60 seconds');

INSERT INTO measurement (sensor_id, city_id, pm10, co, no2, measured_at)
VALUES (gen_random_uuid(),
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
        0.28, 12.40, 22.24, now() - interval '120 seconds');

INSERT INTO measurement (sensor_id, city_id, pm10, co, no2, measured_at)
VALUES (gen_random_uuid(),
        'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
        0.29, 12.41, 23.24, now() - interval '180 seconds');
