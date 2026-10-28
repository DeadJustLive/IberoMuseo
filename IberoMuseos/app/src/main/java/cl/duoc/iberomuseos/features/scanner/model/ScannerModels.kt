// @pca:start
// @id(feature.scanner.model)
// @kind(model)
// @limit(lines: 120)
// @contract(models: ScannerType, LabBarcodeOption, HeritageQrPayload, LabQrOption, parseHeritageQr)
// @desc(Modelos de dominio del escaner hibrido: modos EAN-13 vs QR patrimonial, presets de laboratorio y parser JSON)
// @pca:end
package cl.duoc.iberomuseos.features.scanner.model

import com.google.gson.JsonParser

enum class ScannerType(val label: String) {
    BARCODE_EAN13("EAN-13 Tienda"),
    HERITAGE_QR("QR Patrimonial (JSON)")
}

enum class LabBarcodeOption(val ean13: String, val label: String, val catalogItemId: String?) {
    JAPANESE_PAPER("7800000002012", "EAN-13 Papel Japón · 7800000002012", "material-001"),
    MUSEOGRAPHY_COURSE("7800000001015", "EAN-13 Curso Museografía · 7800000001015", "course-001"),
    BOOK_CONSERVATION("9789561234567", "EAN-13 Libro Conservación · 9789561234567", "publication-002"),
    KIT_RESTORATION("7804567890123", "EAN-13 Kit Restauración · 7804567890123", "material-002"),
    INVALID_CODE("0009998887776", "Código inválido / no encontrado · 0009998887776", null),
}

data class HeritageQrPayload(
    val inventoryId: String,
    val title: String,
    val institution: String,
    val yearOrPeriod: String,
    val conservationStatus: String,
    val catalogItemId: String?,
    val notes: String,
    val rawJson: String = ""
)

enum class LabQrOption(
    val label: String,
    val rawJson: String,
) {
    PAINTING_RESTORE(
        label = "Ficha Restauración · Retrato Siglo XIX",
        rawJson = """{"inventoryId":"CL-MNBA-2026-089","title":"Retrato de la Marquesa de Montepío","institution":"Museo Nacional de Bellas Artes","yearOrPeriod":"1845 (Siglo XIX)","conservationStatus":"Estable - Requiere limpieza de barniz","catalogItemId":"material-001","notes":"Tratamiento sugerido con Papel Japón y solventes neutros."}"""
    ),
    HISTORIC_MANUSCRIPT(
        label = "Manuscrito · Códice Virreinal",
        rawJson = """{"inventoryId":"PE-MNAAHP-DOC-12","title":"Códice Colonial Virreinal","institution":"Museo Nacional de Arqueología","yearOrPeriod":"1620 (Siglo XVII)","conservationStatus":"Frágil - Desacidificación pendiente","catalogItemId":"publication-002","notes":"Consultar guía técnica de conservación preventiva de papel."}"""
    ),
    TEOTIHUACAN_VESSEL(
        label = "Cerámica · Vasija Policromada",
        rawJson = """{"inventoryId":"MX-MNA-CER-405","title":"Vasija Policromada Teotihuacana","institution":"Museo Nacional de Antropología","yearOrPeriod":"450 d.C.","conservationStatus":"Restaurado - Exposición permanente","catalogItemId":"course-001","notes":"Obra clasificada. Ver curso de Museografía y Montaje."}"""
    ),
    INVALID_CORRUPT(
        label = "QR corrupto / esquema no patrimonial",
        rawJson = """{"error":"Metadatos no compatibles","status":500}"""
    )
}

fun parseHeritageQr(rawJson: String): Result<HeritageQrPayload> = runCatching {
    val element = JsonParser.parseString(rawJson)
    if (!element.isJsonObject) error("El contenido no es un objeto JSON.")
    val obj = element.asJsonObject
    if (!obj.has("inventoryId") || !obj.has("title") || !obj.has("institution")) {
        error("El JSON escaneado no contiene las claves mínimas requeridas de inventario patrimonial (inventoryId, title, institution).")
    }
    HeritageQrPayload(
        inventoryId = obj.get("inventoryId").asString,
        title = obj.get("title").asString,
        institution = obj.get("institution").asString,
        yearOrPeriod = if (obj.has("yearOrPeriod") && !obj.get("yearOrPeriod").isJsonNull) obj.get("yearOrPeriod").asString else "Período no registrado",
        conservationStatus = if (obj.has("conservationStatus") && !obj.get("conservationStatus").isJsonNull) obj.get("conservationStatus").asString else "Estado no registrado",
        catalogItemId = if (obj.has("catalogItemId") && !obj.get("catalogItemId").isJsonNull) obj.get("catalogItemId").asString else null,
        notes = if (obj.has("notes") && !obj.get("notes").isJsonNull) obj.get("notes").asString else "Sin observaciones adicionales",
        rawJson = rawJson
    )
}
