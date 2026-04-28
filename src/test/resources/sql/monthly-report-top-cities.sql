INSERT INTO city (city_id, region_id, city_name, region_name, country, enriched_at)
VALUES ('11111111-1111-1111-1111-111111111111',
        '22222222-2222-2222-2222-222222222222',
        'Warszawa', 'Mazowieckie', 'PL', now());

INSERT INTO measurement (sensor_id, city_id, pm10, co, no2, measured_at)
VALUES (gen_random_uuid(),
        '11111111-1111-1111-1111-111111111111',
        23.2, 1, 1,
        (date_trunc('month', now() AT TIME ZONE 'UTC') - interval '1 month')::timestamp + interval '12 hours');

INSERT INTO measurement (sensor_id, city_id, pm10, co, no2, measured_at)
VALUES (gen_random_uuid(),
        '11111111-1111-1111-1111-111111111111',
        23.2, 1, 1,
        date_trunc('month', now() AT TIME ZONE 'UTC')::timestamp - interval '12 hours');
