package oop_00000140219_JasonPedrosa.week14

import java.io.FileOutputStream

// 1. Abstraksi & Implementasi Penyimpanan (SRP & DIP)
interface OrderRepository {
    fun saveOrder(itemName: String, finalPrice: Double, customerType: String)
}

class CsvOrderRepository(private val fileName: String = "orders.csv") : OrderRepository {
    override fun saveOrder(itemName: String, finalPrice: Double, customerType: String) {
        // Menggunakan FileOutputStream(..., true) agar menambah baris (append) + blok .use
        FileOutputStream(fileName, true).bufferedWriter().use { writer ->
            writer.append("$itemName,$finalPrice,$customerType\n")
        }
    }
}

// 2. Abstraksi & Implementasi Notifikasi (SRP & DIP)
interface NotificationService {
    fun sendNotification(message: String)
}

class EmailNotifier : NotificationService {
    override fun sendNotification(message: String) {
        println("Email terkirim: $message")
    }
}

// 3. Abstraksi & Implementasi Strategi Harga (OCP)
interface PricingStrategy {
    fun calculate(price: Double): Double
}

class RegularPricing : PricingStrategy {
    override fun calculate(price: Double): Double = price
}

class VipPricing : PricingStrategy {
    override fun calculate(price: Double): Double = price * 0.90 // Diskon 10%
}

// 4. Class Utama yang sudah mematuhi SRP, OCP, dan DIP
class SafeOrderProcessor(
    private val repo: OrderRepository,
    private val notifier: NotificationService
) {
    fun processOrder(itemName: String, basePrice: Double, pricingStrategy: PricingStrategy) {
        // Kalkulasi harga didelegasikan ke PricingStrategy (tanpa blok when)
        val finalPrice = pricingStrategy.calculate(basePrice)
        val customerType = pricingStrategy::class.simpleName ?: "Unknown"

        println("Memproses pesanan $itemName seharga $finalPrice")

        repo.saveOrder(itemName, finalPrice, customerType)
        notifier.sendNotification("Pesanan $itemName Anda telah dikonfirmasi!")
    }
}

fun main() {
    val repo = CsvOrderRepository()
    val notifier = EmailNotifier()
    val processor = SafeOrderProcessor(repo, notifier)

    processor.processOrder("Laptop Gaming", 15_000_000.0, RegularPricing())
    processor.processOrder("Mechanical Keyboard", 1_000_000.0, VipPricing())
}