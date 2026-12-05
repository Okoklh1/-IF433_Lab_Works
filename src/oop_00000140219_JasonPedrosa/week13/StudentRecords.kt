package oop_00000140219_JasonPedrosa.week13

import java.io.File

data class Student(
    val nim: String,
    val nama: String,
    val jurusan: String,
    val ipk: Double
)

object Csv {
    private const val HEADER = "nim,nama,jurusan,ipk"

    private fun escape(field: String): String =
        if (field.any { it == ',' || it == '"' || it == '\n' || it == '\r' })
            "\"" + field.replace("\"", "\"\"") + "\""
        else field

    private fun parseLine(line: String): List<String> {
        val fields = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                inQuotes && c == '"' && i + 1 < line.length && line[i + 1] == '"' -> {
                    sb.append('"'); i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    fields.add(sb.toString()); sb.clear()
                }
                else -> sb.append(c)
            }
            i++
        }
        fields.add(sb.toString())
        return fields
    }

    fun save(file: File, students: List<Student>) {
        file.bufferedWriter().use { w ->
            w.write(HEADER); w.newLine()
            for (s in students) {
                w.write(listOf(s.nim, s.nama, s.jurusan, "%.2f".format(java.util.Locale.US, s.ipk))
                    .joinToString(",") { escape(it) })
                w.newLine()
            }
        }
    }

    fun load(file: File): MutableList<Student> {
        val result = mutableListOf<Student>()
        if (!file.exists()) return result

        file.readLines().drop(1).forEachIndexed { idx, line ->
            if (line.isBlank()) return@forEachIndexed
            val f = parseLine(line)
            val ipk = f.getOrNull(3)?.toDoubleOrNull()
            if (f.size != 4 || ipk == null) {
                println("[!] Baris ${idx + 2} dilewati (format tidak valid): $line")
            } else {
                result.add(Student(f[0], f[1], f[2], ipk))
            }
        }
        return result
    }
}

class StudentRepository(private val file: File) {
    private val students: MutableList<Student> = Csv.load(file)

    fun all(): List<Student> = students
    fun findByNim(nim: String): Student? = students.find { it.nim == nim }
    fun add(s: Student): Boolean {
        if (findByNim(s.nim) != null) return false
        students.add(s); return true
    }
    fun remove(nim: String): Boolean = students.removeIf { it.nim == nim }
    fun save() = Csv.save(file, students)
}

fun prompt(label: String): String {
    while (true) {
        print(label)
        val input = readlnOrNull()?.trim() ?: return ""
        if (input.isNotEmpty()) return input
        println("  Input tidak boleh kosong.")
    }
}

fun promptIpk(): Double {
    while (true) {
        val v = prompt("IPK (0.00 - 4.00): ").replace(',', '.').toDoubleOrNull()
        if (v != null && v in 0.0..4.0) return v
        println("  IPK harus berupa angka antara 0.00 dan 4.00.")
    }
}

fun printTable(list: List<Student>) {
    if (list.isEmpty()) {
        println("Belum ada data mahasiswa."); return
    }
    val wNim = maxOf(3, list.maxOf { it.nim.length })
    val wNama = maxOf(4, list.maxOf { it.nama.length })
    val wJur = maxOf(7, list.maxOf { it.jurusan.length })
    val line = "+-${"-".repeat(wNim)}-+-${"-".repeat(wNama)}-+-${"-".repeat(wJur)}-+------+"
    println(line)
    println("| ${"NIM".padEnd(wNim)} | ${"Nama".padEnd(wNama)} | ${"Jurusan".padEnd(wJur)} | IPK  |")
    println(line)
    for (s in list) {
        println("| ${s.nim.padEnd(wNim)} | ${s.nama.padEnd(wNama)} | ${s.jurusan.padEnd(wJur)} | ${"%.2f".format(java.util.Locale.US, s.ipk)} |")
    }
    println(line)
    println("Total: ${list.size} mahasiswa")
}

fun main() {
    val repo = StudentRepository(File("students.csv"))
    println("Data dimuat: ${repo.all().size} mahasiswa dari students.csv")

    while (true) {
        println(
            """
            |
            |===== MENU DATA MAHASISWA =====
            |1. Tambah mahasiswa
            |2. Lihat semua mahasiswa
            |3. Cari mahasiswa (NIM)
            |4. Hapus mahasiswa
            |5. Simpan & keluar
            """.trimMargin()
        )
        print("Pilih menu: ")
        when (readlnOrNull()?.trim() ?: "5") {
            "1" -> {
                val nim = prompt("NIM: ")
                if (repo.findByNim(nim) != null) {
                    println("[X] NIM $nim sudah terdaftar."); continue
                }
                val s = Student(nim, prompt("Nama: "), prompt("Jurusan: "), promptIpk())
                repo.add(s)
                println("[OK] Mahasiswa ${s.nama} ditambahkan.")
            }
            "2" -> printTable(repo.all())
            "3" -> {
                val s = repo.findByNim(prompt("NIM yang dicari: "))
                if (s == null) println("[X] Mahasiswa tidak ditemukan.") else printTable(listOf(s))
            }
            "4" -> {
                val nim = prompt("NIM yang dihapus: ")
                println(if (repo.remove(nim)) "[OK] Data $nim dihapus." else "[X] NIM $nim tidak ditemukan.")
            }
            "5" -> {
                repo.save()
                println("[OK] ${repo.all().size} data disimpan ke students.csv. Sampai jumpa!")
                return
            }
            else -> println("Pilihan tidak valid.")
        }
    }
}