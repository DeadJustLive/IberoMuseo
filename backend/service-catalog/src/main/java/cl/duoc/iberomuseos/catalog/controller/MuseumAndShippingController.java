package cl.duoc.iberomuseos.catalog.controller;

import cl.duoc.iberomuseos.catalog.model.MuseumEntity;
import cl.duoc.iberomuseos.catalog.model.ShippingRateEntity;
import cl.duoc.iberomuseos.catalog.repository.MuseumRepository;
import cl.duoc.iberomuseos.catalog.repository.ShippingRateRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Museos Virtuales y Tarifas Courier", description = "Directorio georreferenciado de museos y tarifas de envío")
public class MuseumAndShippingController {

    private final MuseumRepository museumRepository;
    private final ShippingRateRepository shippingRateRepository;

    @Operation(summary = "Listar museos virtuales de Iberoamérica (opcional: filtro por país)")
    @GetMapping("/museums")
    public ResponseEntity<List<MuseumEntity>> listMuseums(@RequestParam(required = false) String country) {
        if (country != null && !country.isBlank()) {
            return ResponseEntity.ok(museumRepository.findByCountryIgnoreCase(country));
        }
        return ResponseEntity.ok(museumRepository.findAll());
    }

    @Operation(summary = "Obtener detalle de un museo por ID")
    @GetMapping("/museums/{id}")
    public ResponseEntity<?> getMuseum(@PathVariable String id) {
        return museumRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "NOT_FOUND", "mensaje", "Museo no encontrado: " + id)));
    }

    @Operation(summary = "Registrar un nuevo museo virtual")
    @PostMapping("/museums")
    public ResponseEntity<MuseumEntity> createMuseum(@RequestBody MuseumEntity museum) {
        return ResponseEntity.status(HttpStatus.CREATED).body(museumRepository.save(museum));
    }

    @Operation(summary = "Actualizar un museo virtual existente")
    @PutMapping("/museums/{id}")
    public ResponseEntity<?> updateMuseum(@PathVariable String id, @RequestBody MuseumEntity museum) {
        return museumRepository.findById(id)
                .<ResponseEntity<?>>map(existing -> {
                    if (museum.getName() != null) existing.setName(museum.getName());
                    if (museum.getCity() != null) existing.setCity(museum.getCity());
                    if (museum.getCountry() != null) existing.setCountry(museum.getCountry());
                    if (museum.getCountryCode() != null) existing.setCountryCode(museum.getCountryCode());
                    if (museum.getTypology() != null) existing.setTypology(museum.getTypology());
                    if (museum.getLatitude() != null) existing.setLatitude(museum.getLatitude());
                    if (museum.getLongitude() != null) existing.setLongitude(museum.getLongitude());
                    if (museum.getDescription() != null) existing.setDescription(museum.getDescription());
                    if (museum.getVirtualVisitUrl() != null) existing.setVirtualVisitUrl(museum.getVirtualVisitUrl());
                    if (museum.getImageUrl() != null) existing.setImageUrl(museum.getImageUrl());
                    return ResponseEntity.ok(museumRepository.save(existing));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "NOT_FOUND", "mensaje", "Museo no encontrado: " + id)));
    }

    @Operation(summary = "Eliminar un museo virtual por ID")
    @DeleteMapping("/museums/{id}")
    public ResponseEntity<?> deleteMuseum(@PathVariable String id) {
        if (!museumRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NOT_FOUND", "mensaje", "Museo no encontrado: " + id));
        }
        museumRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }

    @Operation(summary = "Consultar tarifas maestras de couriers (Starken, Chilexpress, DHL)")
    @GetMapping("/shipping/rates")
    public ResponseEntity<List<ShippingRateEntity>> listShippingRates() {
        return ResponseEntity.ok(shippingRateRepository.findAll());
    }
}
