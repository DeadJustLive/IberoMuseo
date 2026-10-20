// @pca:start
// @id(feature.map.sampledata)
// @kind(util)
// @limit(lines: 100)
// @contract(data: museums)
// @relates(feature.map.model)
// @relates(feature.map.viewmodel)
// @desc(Muestra sintética de museos iberoamericanos con coordenadas válidas y fotografías arquitectónicas, alineada con virtual_museums.json)
// @pca:end
package cl.duoc.iberomuseos.features.map.data

import cl.duoc.iberomuseos.features.map.model.VirtualMuseum

/**
 * Muestra sintética de respaldo (T06-01): lista inmutable de museos de
 * Iberoamérica con coordenadas válidas y fotografías reales de arquitectura museal.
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
            description = "Principal pinacoteca de Chile, con colecciones de arte chileno, latinoamericano y europeo en el Parque Forestal de Santiago.",
            virtualVisitUrl = "https://www.mnba.gob.cl/",
            imageUrl = "https://images.unsplash.com/photo-1554907984-15263bfd63bd?auto=format&fit=crop&w=900&q=80",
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
            description = "Institución de arte argentina, con acervo que abarca desde el siglo XIX hasta el arte contemporáneo.",
            virtualVisitUrl = "https://www.bellasartes.gob.ar/",
            imageUrl = "https://images.unsplash.com/photo-1518998053901-5348d3961a04?auto=format&fit=crop&w=900&q=80",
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
            description = "Resguarda la mayor colección de arte prehispánico de México en el emblemático edificio del Bosque de Chapultepec.",
            virtualVisitUrl = "https://www.mna.inah.gob.mx/",
            imageUrl = "https://images.unsplash.com/photo-1582555172866-f73bb12a2ab3?auto=format&fit=crop&w=900&q=80",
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
            description = "Arte peruano precolombino, colonial y contemporáneo emplazado en el histórico Palacio de la Exposición.",
            virtualVisitUrl = "https://mali.pe/",
            imageUrl = "https://images.unsplash.com/photo-1582555172866-f73bb12a2ab3?auto=format&fit=crop&w=900&q=80",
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
            description = "El museo más antiguo de Colombia: historia, arte y arqueología que recorren la memoria del país.",
            virtualVisitUrl = "https://museonacional.gov.co/",
            imageUrl = "https://images.unsplash.com/photo-1544967082-d9d25d867d66?auto=format&fit=crop&w=900&q=80",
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
            description = "Referente universal del arte europeo con obras maestras de Velázquez, Goya y El Greco en el Paseo del Prado.",
            virtualVisitUrl = "https://www.museodelprado.es/",
            imageUrl = "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?auto=format&fit=crop&w=900&q=80",
        ),
    )
}
