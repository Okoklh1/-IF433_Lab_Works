package oop_00000140219_JasonPedrosa.week13

import java.io.File
import java.io.FileNotFoundException

data class TradeRecord(
    val id: Int,
    val symbol: String,
    val type: String,
    val margin: Double,
    val pnl: Double
)

fun TradeRecord.toCsv(): String = "$id,$symbol,$type,$margin,$pnl"

fun fromCsvTrade(line: String): TradeRecord? {
    return try {
        val parts = line.split(",")
        TradeRecord(
            id = parts[0].toInt(),
            symbol = parts[1],
            type = parts[2],
            margin = parts[3].toDouble(),
            pnl = parts[4].toDouble()
        )
    } catch (e: Exception) {
        println("(Log) Data korup diabaikan: $line")
        null
    }
}

fun saveTrades(trades: List<TradeRecord>, path: String) {
    File(path).printWriter().use { writer ->
        trades.forEach { trade ->
            writer.println(trade.toCsv())
        }
    }
}

fun loadTrades(path: String): List<TradeRecord> {
    return try {
        File(path).readLines().mapNotNull { fromCsvTrade(it) }
    } catch (e: FileNotFoundException) {
        println("Error: File tidak ditemukan!")
        emptyList()
    }
}

fun main() {
    val trades = listOf(
        TradeRecord(1, "BTCUSDT", "Long", 500.0, 125.5),
        TradeRecord(2, "ETHUSDT", "Short", 300.0, -45.0),
        TradeRecord(3, "SOLUSDT", "Long", 200.0, 80.25)
    )

    val filePath = "crypto_trades.csv"
    saveTrades(trades, filePath)

    // Simulasi penambahan baris korup/tidak valid ke dalam file CSV
    File("crypto_trades.csv").appendText("CORRUPT_ID,DOGEUSDT,Hold,XX,YY\n")

    // Menarik histori transaksi dan menghitung PnL bersih
    val loadedData = loadTrades(filePath)
    val netPnl = loadedData.sumOf { it.pnl }

    println("=== LOADED CRYPTO TRADES ===")
    loadedData.forEach { println(it) }
    println("Net PnL: $netPnl")
}

