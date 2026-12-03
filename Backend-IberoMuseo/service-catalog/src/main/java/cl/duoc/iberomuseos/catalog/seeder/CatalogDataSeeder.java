package cl.duoc.iberomuseos.catalog.seeder;

import cl.duoc.iberomuseos.catalog.model.CategoryEntity;
import cl.duoc.iberomuseos.catalog.model.MuseumEntity;
import cl.duoc.iberomuseos.catalog.model.ProductEntity;
import cl.duoc.iberomuseos.catalog.model.ShippingRateEntity;
import cl.duoc.iberomuseos.catalog.repository.CategoryRepository;
import cl.duoc.iberomuseos.catalog.repository.MuseumRepository;
import cl.duoc.iberomuseos.catalog.repository.ProductRepository;
import cl.duoc.iberomuseos.catalog.repository.ShippingRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogDataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final MuseumRepository museumRepository;
    private final ShippingRateRepository shippingRateRepository;

    @Override
    public void run(String... args) {
        seedCategories();
        seedProducts();
        seedMuseums();
        seedShippingRates();
    }

    private void seedCategories() {
        if (categoryRepository.count() == 0) {
            log.info("Sembrando categorías de IberoMuseos...");
            categoryRepository.saveAll(List.of(
                    new CategoryEntity(null, "CURSOS", "Cursos y Diplomados", "Formación virtual certificada en museografía y conservación", "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9d/Hampisch_Interior_of_a_gallery_of_paintings.jpg/960px-Hampisch_Interior_of_a_gallery_of_paintings.jpg", true),
                    new CategoryEntity(null, "MATERIALES", "Materiales de Conservación", "Insumos libres de ácido y herramientas de resguardo patrimonial", "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=600&q=80", true),
                    new CategoryEntity(null, "PUBLICACIONES", "Publicaciones y Libros", "Manuales técnicos, catálogos y ediciones académicas", "https://images.unsplash.com/photo-1532012164546-f432f2e3777a?auto=format&fit=crop&w=600&q=80", true),
                    new CategoryEntity(null, "MERCHANDISING", "Merchandising Patrimonial", "Objetos culturales y recuerdos institucionales", "https://images.unsplash.com/photo-1513519245088-029294015ca4?auto=format&fit=crop&w=600&q=80", true)
            ));
        }
    }

    private void seedProducts() {
        if (productRepository.count() == 0) {
            log.info("Sembrando catálogo inicial completo de IberoMuseos...");
            productRepository.saveAll(List.of(
                    ProductEntity.builder()
                            .code("CUR-001")
                            .name("Curso: Museografía Contemporánea")
                            .description("Programa de formación sobre el diseño de exposiciones y el guion museográfico contemporáneo.")
                            .category("CURSOS")
                            .modality("VIRTUAL")
                            .priceClp(45000)
                            .weightKg(0.0)
                            .isVirtual(true)
                            .imageUrl("https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?auto=format&fit=crop&w=600&q=75")
                            .barcode("7804072178888")
                            .meta("40 horas · Certificado")
                            .featured(true)
                            .available(true)
                            .build(),

                    ProductEntity.builder()
                            .code("CUR-002")
                            .name("Curso: Conservación Preventiva de Colecciones")
                            .description("Buenas prácticas de control ambiental, manipulación y almacenaje para resguardar colecciones.")
                            .category("CURSOS")
                            .modality("VIRTUAL")
                            .priceClp(38000)
                            .weightKg(0.0)
                            .isVirtual(true)
                            .imageUrl("https://images.unsplash.com/photo-1518998053901-5348d3961a04?auto=format&fit=crop&w=600&q=75")
                            .barcode("7808859278686")
                            .meta("32 horas · Certificado")
                            .featured(false)
                            .available(true)
                            .build(),

                    ProductEntity.builder()
                            .code("MAT-001")
                            .name("Caja de Conservación Libre de Ácido")
                            .description("Contenedor rígido de cartón microcorrugado pH neutro 35x25x10 cm para resguardo documental.")
                            .category("MATERIALES")
                            .modality("ENVIO_FISICO")
                            .priceClp(14900)
                            .weightKg(0.85)
                            .isVirtual(false)
                            .imageUrl("file:///android_asset/images/libros/pub-003.jpg")
                            .barcode("7800000002012")
                            .meta("0.85 kg · pH Neutro")
                            .featured(true)
                            .available(true)
                            .build(),

                    ProductEntity.builder()
                            .code("MAT-002")
                            .name("Kit Básico de Limpieza Textil")
                            .description("Instrumental museológico con brochas de pelo suave y guantes de nitrilo sin polvo.")
                            .category("MATERIALES")
                            .modality("ENVIO_FISICO")
                            .priceClp(32000)
                            .weightKg(1.10)
                            .isVirtual(false)
                            .imageUrl("file:///android_asset/images/libros/pub-004.jpg")
                            .barcode("7800000002029")
                            .meta("1.10 kg · 12 piezas")
                            .featured(false)
                            .available(true)
                            .build(),

                    ProductEntity.builder()
                            .code("PUB-001")
                            .name("Manual de Museología Contemporánea")
                            .description("Texto de referencia académica sobre curaduría, diseño museográfico y mediación de audiencias.")
                            .category("PUBLICACIONES")
                            .modality("ENVIO_FISICO")
                            .priceClp(22500)
                            .weightKg(1.20)
                            .isVirtual(false)
                            .imageUrl("file:///android_asset/images/libros/pub-001.jpg")
                            .barcode("7800000003019")
                            .meta("1.20 kg · 340 págs.")
                            .featured(true)
                            .available(true)
                            .build(),

                    ProductEntity.builder()
                            .code("PUB-002")
                            .name("Catálogo Patrimonial Iberoamericano")
                            .description("Compendio ilustrado de obras maestras de la red de museos iberoamericanos.")
                            .category("PUBLICACIONES")
                            .modality("ENVIO_FISICO")
                            .priceClp(24000)
                            .weightKg(0.85)
                            .isVirtual(false)
                            .imageUrl("file:///android_asset/images/libros/pub-002.jpg")
                            .barcode("7800000003026")
                            .meta("0.85 kg · 280 págs.")
                            .featured(false)
                            .available(true)
                            .build(),

                    ProductEntity.builder()
                            .code("MER-001")
                            .name("Bolsa Tote Institucional Museo de los Museos")
                            .description("Bolsa de algodón orgánico 320g con estampado patrimonial de la red IberoMuseos.")
                            .category("MERCHANDISING")
                            .modality("ENVIO_FISICO")
                            .priceClp(9900)
                            .weightKg(0.25)
                            .isVirtual(false)
                            .imageUrl("file:///android_asset/images/mercancia/tote-bag.jpg")
                            .barcode("7800000004016")
                            .meta("0.25 kg · Algodón 320g")
                            .featured(true)
                            .available(true)
                            .build(),

                    ProductEntity.builder()
                            .code("MER-002")
                            .name("Gorra Bordada Red IberoMuseos")
                            .description("Gorra institucional de sarga de algodón con emblema patrimonial bordado.")
                            .category("MERCHANDISING")
                            .modality("ENVIO_FISICO")
                            .priceClp(14990)
                            .weightKg(0.25)
                            .isVirtual(false)
                            .imageUrl("file:///android_asset/images/mercancia/gorra.jpg")
                            .barcode("7800000004023")
                            .meta("0.25 kg · Talla única")
                            .featured(false)
                            .available(true)
                            .build()
            ));
        }
    }

    private void seedMuseums() {
        if (museumRepository.count() == 0) {
            log.info("Sembrando museos virtuales iberoamericanos...");
            museumRepository.saveAll(List.of(
                    new MuseumEntity("CL-MNBA", "Museo Nacional de Bellas Artes", "Santiago", "Chile", "CL", "Arte Contemporáneo", -33.4357, -70.6432, "Principal pinacoteca de Chile en el Parque Forestal.", "https://www.mnba.gob.cl/", "https://images.unsplash.com/photo-1554907984-15263bfd63bd?auto=format&fit=crop&w=900&q=80"),
                    new MuseumEntity("AR-MNBA", "Museo Nacional de Bellas Artes", "Buenos Aires", "Argentina", "AR", "Arte", -34.5840, -58.3930, "Institución de arte referente en Argentina.", "https://www.bellasartes.gob.ar/", "https://images.unsplash.com/photo-1518998053901-5348d3961a04?auto=format&fit=crop&w=900&q=80"),
                    new MuseumEntity("MX-MNA", "Museo Nacional de Antropología", "Ciudad de México", "México", "MX", "Arqueología", 19.4260, -99.1860, "Mayor colección de arte prehispánico de México.", "https://www.mna.inah.gob.mx/", "https://images.unsplash.com/photo-1582555172866-f73bb12a2ab3?auto=format&fit=crop&w=900&q=80"),
                    new MuseumEntity("ES-PRADO", "Museo Nacional del Prado", "Madrid", "España", "ES", "Arte", 40.4138, -3.6921, "Referente universal del arte europeo en el Paseo del Prado.", "https://www.museodelprado.es/", "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?auto=format&fit=crop&w=900&q=80"),
                    new MuseumEntity("PE-MALI", "Museo de Arte de Lima", "Lima", "Perú", "PE", "Arte", -12.0605, -77.0368, "Arte peruano desde la época precolombina hasta la contemporánea.", "https://mali.pe/", "https://images.unsplash.com/photo-1582555172866-f73bb12a2ab3?auto=format&fit=crop&w=900&q=80")
            ));
        }
    }

    private void seedShippingRates() {
        if (shippingRateRepository.count() == 0) {
            log.info("Sembrando tarifas courier de IberoMuseos...");
            shippingRateRepository.saveAll(List.of(
                    new ShippingRateEntity("STARKEN", "Starken", 3500, 200, 30, "CHILE", "2-4 días hábiles", "Cobertura nacional (Chile)"),
                    new ShippingRateEntity("CHILEXPRESS", "Chilexpress", 4200, 350, 15, "CHILE", "1-3 días hábiles", "Cobertura nacional (Chile)"),
                    new ShippingRateEntity("DHL", "DHL", 12000, 800, 50, "IBEROAMERICA", "5-8 días hábiles", "Cobertura Iberoamérica")
            ));
        }
    }
}
