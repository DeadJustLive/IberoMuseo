package cl.duoc.iberomuseos.catalog.repository;

import cl.duoc.iberomuseos.catalog.model.MuseumEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MuseumRepository extends JpaRepository<MuseumEntity, String> {
    List<MuseumEntity> findByCountryIgnoreCase(String country);
}
