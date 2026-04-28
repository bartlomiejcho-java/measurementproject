package pl.app.measurement.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "city")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CityEntity {

    @Id
    @Column(name = "city_id")
    private UUID id;

    @Column(name = "region_id", nullable = false)
    private UUID regionId;

    @Column(name = "city_name", nullable = false)
    private String cityName;

    @Column(name = "region_name", nullable = false)
    private String regionName;

    @Column(name = "country", nullable = false)
    private String country;

    @Column(name = "enriched_at", nullable = false)
    private Instant enrichedAt;
}
