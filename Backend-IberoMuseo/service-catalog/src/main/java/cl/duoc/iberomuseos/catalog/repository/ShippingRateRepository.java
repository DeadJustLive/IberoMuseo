package cl.duoc.iberomuseos.catalog.repository;

import cl.duoc.iberomuseos.catalog.model.ShippingRateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShippingRateRepository extends JpaRepository<ShippingRateEntity, String> {
}
