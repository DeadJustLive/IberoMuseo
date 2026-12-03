package cl.duoc.iberomuseos.catalog.controller;

import cl.duoc.iberomuseos.catalog.model.CategoryEntity;
import cl.duoc.iberomuseos.catalog.model.ProductEntity;
import cl.duoc.iberomuseos.catalog.repository.CategoryRepository;
import cl.duoc.iberomuseos.catalog.repository.ProductRepository;
import cl.duoc.iberomuseos.catalog.service.CatalogImageService;
import cl.duoc.iberomuseos.catalog.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/catalog", "/api/v1/catalog"})
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Catálogo IberoMuseos", description = "Gestión CRUD de cursos, materiales de conservación, publicaciones y categorías")
public class CatalogController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CatalogService catalogService;
    private final CatalogImageService catalogImageService;

    @Operation(summary = "Consultar versión actual del catálogo para sincronización Smart-Sync")
    @GetMapping("/version")
    public ResponseEntity<Map<String, Object>> getCatalogVersion() {
        long total = productRepository.count();
        return ResponseEntity.ok(Map.of(
                "catalogVersion", "v2026.11.21",
                "updatedAt", Instant.now().toString(),
                "totalItems", total
        ));
    }

    @Operation(summary = "Listar ítems del catálogo con filtros opcionales")
    @GetMapping("/products")
    public ResponseEntity<List<ProductEntity>> listProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean featured
    ) {
        return ResponseEntity.ok(catalogService.getProducts(category, featured));
    }

    @Operation(summary = "Obtener detalle de un ítem por ID numérico")
    @GetMapping("/products/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "NOT_FOUND", "mensaje", "Ítem no encontrado con ID: " + id)));
    }

    @Operation(summary = "Buscar ítem por código (ej. CUR-001) o código de barras EAN-13")
    @GetMapping("/products/code/{code}")
    public ResponseEntity<?> getByCodeOrBarcode(@PathVariable String code) {
        return productRepository.findByCodeIgnoreCase(code)
                .or(() -> productRepository.findByBarcode(code))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "NOT_FOUND", "mensaje", "Ítem no encontrado: " + code)));
    }

    @Operation(summary = "Crear un nuevo ítem en el catálogo")
    @PostMapping("/products")
    public ResponseEntity<ProductEntity> createProduct(@RequestBody ProductEntity product) {
        if (product.getAvailable() == null) product.setAvailable(true);
        if (product.getFeatured() == null) product.setFeatured(false);
        if (product.getIsVirtual() == null) product.setIsVirtual("VIRTUAL".equalsIgnoreCase(product.getModality()));
        if (product.getWeightKg() == null) product.setWeightKg(0.0);
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.createProduct(product));
    }

    @Operation(summary = "Actualizar un ítem existente del catálogo")
    @PutMapping("/products/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody ProductEntity updated) {
        return productRepository.findById(id).<ResponseEntity<?>>map(existing -> {
            existing.setCode(updated.getCode());
            existing.setName(updated.getName());
            existing.setDescription(updated.getDescription());
            existing.setCategory(updated.getCategory());
            existing.setModality(updated.getModality());
            existing.setPriceClp(updated.getPriceClp());
            existing.setWeightKg(updated.getWeightKg());
            existing.setIsVirtual(updated.getIsVirtual());
            existing.setImageUrl(updated.getImageUrl());
            existing.setBarcode(updated.getBarcode());
            existing.setMeta(updated.getMeta());
            existing.setFeatured(updated.getFeatured());
            existing.setAvailable(updated.getAvailable());
            return ResponseEntity.ok(catalogService.updateProduct(existing));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "NOT_FOUND", "mensaje", "Ítem no encontrado con ID: " + id)));
    }

    @Operation(summary = "Eliminar un ítem del catálogo")
    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        return productRepository.findById(id).<ResponseEntity<?>>map(existing -> {
            catalogService.deleteProduct(existing);
            return ResponseEntity.ok(Map.of("deleted", true, "id", id));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "NOT_FOUND", "mensaje", "Ítem no encontrado con ID: " + id)));
    }

    @Operation(summary = "Listar categorías del catálogo")
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryEntity>> listCategories() {
        return ResponseEntity.ok(catalogService.getCategories());
    }

    @Operation(summary = "Subir archivo o descargar URL y optimizar imagen ligera JPEG para móvil")
    @PostMapping("/products/{id}/image")
    public ResponseEntity<?> uploadOrFetchImage(
            @PathVariable Long id,
            @RequestParam(required = false) MultipartFile file,
            @RequestParam(required = false) String imageUrl
    ) {
        return productRepository.findById(id).<ResponseEntity<?>>map(product -> {
            try {
                String publicPath;
                if (file != null && !file.isEmpty()) {
                    publicPath = catalogImageService.saveFromMultipart(product.getCode(), file);
                } else if (imageUrl != null && !imageUrl.isBlank()) {
                    publicPath = catalogImageService.downloadAndOptimizeFromUrl(product.getCode(), imageUrl);
                } else {
                    return ResponseEntity.badRequest().body(Map.of("error", "BAD_REQUEST", "mensaje", "Debes enviar 'file' o 'imageUrl'"));
                }
                product.setImageUrl(publicPath);
                return ResponseEntity.ok(catalogService.updateProduct(product));
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                        .body(Map.of("error", "IMAGE_PROCESSING_ERROR", "mensaje", ex.getMessage()));
            }
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "NOT_FOUND", "mensaje", "Ítem no encontrado con ID: " + id)));
    }

    @Operation(summary = "Servir imagen optimizada del catálogo")
    @GetMapping(value = "/images/{filename}", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> getOptimizedImage(@PathVariable String filename) throws Exception {
        byte[] bytes = catalogImageService.loadImage(filename);
        if (bytes == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(bytes);
    }
}
