
package com.subdroid.core.compatibility

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.io.ByteArrayOutputStream

object PEAnalyzer {

    data class Result(
        val name: String,
        val architecture: String,
        val machine: String,
        val valid: Boolean,
        val size: Long
    )

    fun analyze(context: Context, uri: Uri): List<Result> {
        val root = DocumentFile.fromTreeUri(context, uri)
            ?: return emptyList()

        val results = mutableListOf<Result>()
        scan(context, root, results, 0)
        return results
    }

    private fun scan(
        context: Context,
        folder: DocumentFile,
        results: MutableList<Result>,
        depth: Int
    ) {
        if (depth > 20 || results.size >= 5000) return

        for (file in folder.listFiles()) {
            if (results.size >= 5000) return

            if (file.isDirectory) {
                scan(context, file, results, depth + 1)
            } else {
                val name = file.name ?: continue
                val ext = name.substringAfterLast(".", "").lowercase()

                if (ext == "exe" || ext == "dll") {
                    results.add(analyzeFile(context, file, name))
                }
            }
        }
    }

    private fun analyzeFile(
        context: Context,
        file: DocumentFile,
        name: String
    ): Result {
        return try {
            val input = context.contentResolver.openInputStream(file.uri)
                ?: throw Exception("Não foi possível abrir")

            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0

            input.use { stream ->
                while (total < 1024 * 1024) {
                    val count = stream.read(
                        buffer,
                        0,
                        minOf(buffer.size, 1024 * 1024 - total)
                    )
                    if (count <= 0) break
                    output.write(buffer, 0, count)
                    total += count
                }
            }

            val data = output.toByteArray()

            if (data.size < 64 ||
                data[0] != 0x4D.toByte() ||
                data[1] != 0x5A.toByte()
            ) {
                return Result(name, "Desconhecida", "MZ inválido", false, file.length())
            }

            val peOffset = u32(data, 0x3C).toInt()

            if (peOffset < 0 || peOffset + 6 > data.size) {
                return Result(name, "Desconhecida", "PE inválido", false, file.length())
            }

            if (data[peOffset] != 0x50.toByte() ||
                data[peOffset + 1] != 0x45.toByte() ||
                data[peOffset + 2] != 0.toByte() ||
                data[peOffset + 3] != 0.toByte()
            ) {
                return Result(name, "Desconhecida", "Assinatura PE inválida", false, file.length())
            }

            val machine = u16(data, peOffset + 4)

            val architecture = when (machine) {
                0x014c -> "x86 (32 bits)"
                0x8664 -> "x64 (64 bits)"
                0xAA64 -> "ARM64"
                0x01c4 -> "ARMv7"
                else -> "Desconhecida"
            }

            Result(
                name,
                architecture,
                "0x${machine.toString(16).uppercase()}",
                true,
                file.length()
            )
        } catch (e: Exception) {
            Result(name, "Erro de leitura", e.message ?: "Erro", false, file.length())
        }
    }

    private fun u16(data: ByteArray, offset: Int): Int {
        return (data[offset].toInt() and 0xFF) or
            ((data[offset + 1].toInt() and 0xFF) shl 8)
    }

    private fun u32(data: ByteArray, offset: Int): Long {
        return (data[offset].toLong() and 0xFF) or
            ((data[offset + 1].toLong() and 0xFF) shl 8) or
            ((data[offset + 2].toLong() and 0xFF) shl 16) or
            ((data[offset + 3].toLong() and 0xFF) shl 24)
    }
}
