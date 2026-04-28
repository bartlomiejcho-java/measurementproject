package pl.app.measurement.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "measurement",
       uniqueConstraints = @UniqueConstraint(name = "uq_sensor_measured", columnNames = {"sensor_id", "measured_at"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeasurementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sensor_id", nullable = false)
    private UUID sensorId;

    @Column(name = "city_id", nullable = false)
    private UUID cityId;

    @Column(name = "pm10", nullable = false)
    private BigDecimal pm10;

    @Column(name = "co", nullable = false)
    private BigDecimal co;

    @Column(name = "no2", nullable = false)
    private BigDecimal no2;

    @Column(name = "measured_at", nullable = false)
    private Instant measuredAt;

    @Column(name = "received_at", nullable = false, insertable = false, updatable = false)
    private Instant receivedAt;
}
