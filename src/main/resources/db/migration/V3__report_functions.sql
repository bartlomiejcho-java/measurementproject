CREATE OR REPLACE FUNCTION report_worst_cities_pm10(
    month_start TIMESTAMPTZ,
    month_end   TIMESTAMPTZ
) RETURNS TABLE (out_city_name VARCHAR, out_region_name VARCHAR, out_avg_pm10 NUMERIC) AS $$
BEGIN
    RETURN QUERY
    WITH eligible AS (
        SELECT m.city_id
        FROM measurement m
        WHERE m.measured_at >= month_start AND m.measured_at < month_end
        GROUP BY m.city_id
        HAVING bool_or(m.measured_at::date = month_start::date)
           AND bool_or(m.measured_at::date = (month_end - INTERVAL '1 day')::date)
    )
    SELECT c.city_name, c.region_name, AVG(m.pm10)::NUMERIC(10,3)
    FROM measurement m
    JOIN city c     ON c.city_id = m.city_id
    JOIN eligible e ON e.city_id = m.city_id
    WHERE m.measured_at >= month_start AND m.measured_at < month_end
    GROUP BY c.city_name, c.region_name
    ORDER BY AVG(m.pm10) DESC
    LIMIT 10;
END;
$$ LANGUAGE plpgsql STABLE;

CREATE OR REPLACE FUNCTION region_rising_trend_5m(
    p_region_id UUID,
    p_ref_date  TIMESTAMPTZ
) RETURNS TABLE (out_city_name VARCHAR, out_indicator VARCHAR) AS $$
DECLARE
    m1_start TIMESTAMPTZ := date_trunc('month', p_ref_date) - INTERVAL '5 months';
    m1_end   TIMESTAMPTZ := m1_start + INTERVAL '1 month';
    m2_start TIMESTAMPTZ := m1_end;
    m2_end   TIMESTAMPTZ := m2_start + INTERVAL '1 month';
    m3_start TIMESTAMPTZ := m2_end;
    m3_end   TIMESTAMPTZ := m3_start + INTERVAL '1 month';
    m4_start TIMESTAMPTZ := m3_end;
    m4_end   TIMESTAMPTZ := m4_start + INTERVAL '1 month';
    m5_start TIMESTAMPTZ := m4_end;
    m5_end   TIMESTAMPTZ := m5_start + INTERVAL '1 month';
BEGIN
    RETURN QUERY
    WITH per_month AS (
        SELECT
            c.city_id,
            c.city_name,
            CASE
                WHEN m.measured_at >= m1_start AND m.measured_at < m1_end THEN 1
                WHEN m.measured_at >= m2_start AND m.measured_at < m2_end THEN 2
                WHEN m.measured_at >= m3_start AND m.measured_at < m3_end THEN 3
                WHEN m.measured_at >= m4_start AND m.measured_at < m4_end THEN 4
                WHEN m.measured_at >= m5_start AND m.measured_at < m5_end THEN 5
            END AS month_idx,
            m.measured_at,
            m.co,
            m.pm10
        FROM city c
        JOIN measurement m ON m.city_id = c.city_id
        WHERE c.region_id = p_region_id
          AND m.measured_at >= m1_start AND m.measured_at < m5_end
    ),
    aggregated AS (
        SELECT city_id, city_name, month_idx,
               AVG(co)   AS avg_co,
               AVG(pm10) AS avg_pm10,
               bool_or(measured_at::date = (CASE month_idx
                    WHEN 1 THEN m1_start WHEN 2 THEN m2_start WHEN 3 THEN m3_start
                    WHEN 4 THEN m4_start WHEN 5 THEN m5_start END)::date) AS has_first,
               bool_or(measured_at::date = (CASE month_idx
                    WHEN 1 THEN m1_end - INTERVAL '1 day'
                    WHEN 2 THEN m2_end - INTERVAL '1 day'
                    WHEN 3 THEN m3_end - INTERVAL '1 day'
                    WHEN 4 THEN m4_end - INTERVAL '1 day'
                    WHEN 5 THEN m5_end - INTERVAL '1 day' END)::date) AS has_last
        FROM per_month
        WHERE month_idx IS NOT NULL
        GROUP BY city_id, city_name, month_idx
    ),
    eligible AS (
        SELECT city_id, city_name
        FROM aggregated
        GROUP BY city_id, city_name
        HAVING COUNT(*) = 5
           AND bool_and(has_first)
           AND bool_and(has_last)
    ),
    pivoted AS (
        SELECT a.city_id, a.city_name,
               MAX(CASE WHEN month_idx = 1 THEN avg_co   END) AS co1,
               MAX(CASE WHEN month_idx = 2 THEN avg_co   END) AS co2,
               MAX(CASE WHEN month_idx = 3 THEN avg_co   END) AS co3,
               MAX(CASE WHEN month_idx = 4 THEN avg_co   END) AS co4,
               MAX(CASE WHEN month_idx = 5 THEN avg_co   END) AS co5,
               MAX(CASE WHEN month_idx = 1 THEN avg_pm10 END) AS pm1,
               MAX(CASE WHEN month_idx = 2 THEN avg_pm10 END) AS pm2,
               MAX(CASE WHEN month_idx = 3 THEN avg_pm10 END) AS pm3,
               MAX(CASE WHEN month_idx = 4 THEN avg_pm10 END) AS pm4,
               MAX(CASE WHEN month_idx = 5 THEN avg_pm10 END) AS pm5
        FROM aggregated a
        JOIN eligible e USING (city_id)
        GROUP BY a.city_id, a.city_name
    )
    SELECT p.city_name, 'CO'::VARCHAR
    FROM pivoted p
    WHERE p.co2 > p.co1 AND p.co3 > p.co2 AND p.co4 > p.co3 AND p.co5 > p.co4
    UNION ALL
    SELECT p.city_name, 'PM10'::VARCHAR
    FROM pivoted p
    WHERE p.pm2 > p.pm1 AND p.pm3 > p.pm2 AND p.pm4 > p.pm3 AND p.pm5 > p.pm4;
END;
$$ LANGUAGE plpgsql STABLE;
