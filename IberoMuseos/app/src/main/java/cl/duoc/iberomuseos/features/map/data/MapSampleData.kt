// @pca:start
// @id(feature.map.sampledata)
// @kind(util)
// @limit(lines: 100)
// @contract(data: museums)
// @relates(feature.map.model)
// @relates(feature.map.viewmodel)
// @desc(Muestra sintética de museos iberoamericanos con coordenadas válidas, alineada con virtual_museums.json)
// @pca:end
package cl.duoc.iberomuseos.features.map.data

import cl.duoc.iberomuseos.features.map.model.VirtualMuseum

/**
 * Muestra sintética de respaldo (T06-01): lista inmutable de museos de
 * Iberoamérica con coordenadas válidas, alineada con `assets/data/virtual_museums.json`.
 * Se usa como fallback cuando el asset viene vacío y en previews/tests JVM.
 */
object MapSampleData {
    val museums: List<VirtualMuseum> = listOf(
        VirtualMuseum(
            id = "CL-MNBA",
            name = "Museo Nacional de Bellas Artes",
            city = "Santiago",
            country = "Chile",
            countryCode = "CL",
            typology = "Arte Contemporáneo",
            latitude = -33.4357,
            longitude = -70.6432,
            description = "Principal pinacoteca de Chile, en el Parque Forestal de Santiago.",
            virtualVisitUrl = "https://www.mnba.gob.cl/",
            imageUrl = null,
        ),
        VirtualMuseum(
            id = "AR-MNBA",
            name = "Museo Nacional de Bellas Artes",
            city = "Buenos Aires",
            country = "Argentina",
            countryCode = "AR",
            typology = "Arte",
            latitude = -34.5840,
            longitude = -58.3930,
            description = "Institución de arte argentina, del siglo XIX al contemporáneo.",
            virtualVisitUrl = "https://www.bellasartes.gob.ar/",
            imageUrl = null,
        ),
        VirtualMuseum(
            id = "MX-MNA",
            name = "Museo Nacional de Antropología",
            city = "Ciudad de México",
            country = "México",
            countryCode = "MX",
            typology = "Arqueología",
            latitude = 19.4260,
            longitude = -99.1860,
            description = "Arte prehispánico de México en el Bosque de Chapultepec.",
            virtualVisitUrl = "https://www.mna.inah.gob.mx/",
            imageUrl = null,
        ),
        VirtualMuseum(
            id = "PE-MALI",
            name = "Museo de Arte de Lima",
            city = "Lima",
            country = "Perú",
            countryCode = "PE",
            typology = "Arte",
            latitude = -12.0605,
            longitude = -77.0368,
            description = "Arte peruano precolombino y contemporáneo en el Palacio de la Exposición.",
            virtualVisitUrl = "https://mali.pe/",
            imageUrl = null,
        ),
        VirtualMuseum(
            id = "CO-MNC",
            name = "Museo Nacional de Colombia",
            city = "Bogotá",
            country = "Colombia",
            countryCode = "CO",
            typology = "Historia",
            latitude = 4.6155,
            longitude = -74.0705,
            description = "Museo más antiguo de Colombia: historia, arte y arqueología.",
            virtualVisitUrl = "https://museonacional.gov.co/",
            imageUrl = null,
        ),
        VirtualMuseum(
            id = "ES-PRADO",
            name = "Museo Nacional del Prado",
            city = "Madrid",
            country = "España",
            countryCode = "ES",
            typology = "Arte",
            latitude = 40.4138,
            longitude = -3.6921,
            description = "Referente universal del arte europeo en el Paseo del Prado.",
            virtualVisitUrl = "https://www.museodelprado.es/",
            imageUrl = null,
        ),
    )
}
