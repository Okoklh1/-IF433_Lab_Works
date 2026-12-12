package oop_00000140219_JasonPedrosa.week14

import java.io.File

// 1. Abstraksi & Implementasi Penyimpanan (SRP & DIP)
interface OrderRepository {
    fun saveOrder(itemName: String, finalPrice: Double, customerType: String)
}

class CsvOrderRepository(private val fileName: String = "orders.csv") : OrderRepository {
    override fun saveOrder(itemName: String, finalPrice: Double, customerType: String) {
        // Menggunakan blok safe resource handling (.use)
        File(fileName).bufferedWriter().use { writer ->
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

// 3. Class Utama dengan Dependency Injection via Constructor
class SafeOrderProcessor(
    private val repo: OrderRepository,
    private val notifier: NotificationService
) {
    fun processOrder(itemName: String, basePrice: Double, customerType: String) {
        val finalPrice = when (customerType) {
            "REGULAR" -> basePrice
            "VIP" -> basePrice * 0.90
            else -> basePrice
        }

        println("Memproses pesanan $itemName seharga $finalPrice")

        // Mendelegasikan penyimpanan ke repository
        repo.saveOrder(itemName, finalPrice, customerType)

        // Mendelegasikan pengiriman pesan ke notifier
        notifier.sendNotification("Pesanan $itemName Anda telah dikonfirmasi!")
    }
}