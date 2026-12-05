package oop_00000140219_JasonPedrosa.week13

data class TradeRecord(
    val id: Int,
    val symbol: String,
    val type: String,
    val margin: Double,
    val pnl: Double
)

fun TradeRecord.toCsv(): String = "$id,$symbol,$type,$margin,$pnl"

fun fromCsvTrade(line: String): TradeRecord? {
    val parts = line.split(",")
    if (parts.size != 5) return null

    val id = parts[0].trim().toIntOrNull() ?: return null
    val symbol = parts[1].trim()
    val type = parts[2].trim()
    val margin = parts[3].trim().toDoubleOrNull() ?: return null
    val pnl = parts[4].trim().toDoubleOrNull() ?: return null

    return TradeRecord(
        id = id,
        symbol = symbol,
        type = type,
        margin = margin,
        pnl = pnl
    )
}

