package pl.app.measurement.adapter.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.app.measurement.adapter.out.persistence.entity.CityEntity;

import java.util.UUID;

public interface CityJpaRepository extends JpaRepository<CityEntity, UUID> {
}
