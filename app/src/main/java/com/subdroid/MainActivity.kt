
package com.subdroid

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.subdroid.core.compatibility.PEAnalyzer

class MainActivity : ComponentActivity() {

    private var gameUri: android.net.Uri? = null
    private lateinit var status: TextView

    private val picker =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION

                contentResolver.takePersistableUriPermission(uri, flags)
                gameUri = uri
                status.text = "Pasta do jogo selecionada"
                analyzeGame()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(7, 20, 38))
        }

        root.addView(TextView(this).apply {
            text = "SUBDROID"
            textSize = 36f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(0, 229, 255))
        })

        status = TextView(this).apply {
            text = "Nenhum jogo selecionado"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }
        root.addView(status)

        addButton(root, "SELECIONAR JOGO") {
            picker.launch(null)
        }

        addButton(root, "ANALISAR ARQUIVOS") {
            analyzeGame()
        }

        addButton(root, "MOTOR DE COMPATIBILIDADE") {
            showReport(
                "Wine: não integrado.\n" +
                "Box64: não integrado.\n\n" +
                "O analisador PE já identifica x86, x64 e ARM64.\n" +
                "A execução Windows ainda precisa do ambiente Wine + Box64."
            )
        }

        addButton(root, "SOBRE") {
            showReport("SubDroid 0.2\nAnalisador de executáveis Windows para Android ARM64.")
        }

        setContentView(root)
    }

    private fun addButton(
        root: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        root.addView(Button(this).apply {
            text = label
            setTextColor(Color.CYAN)
            setBackgroundColor(Color.rgb(15, 48, 75))
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 12
        })
    }

    private fun analyzeGame() {
        val uri = gameUri
        if (uri == null) {
            Toast.makeText(this, "Selecione a pasta do jogo.", Toast.LENGTH_SHORT).show()
            return
        }

        status.text = "Analisando executáveis e bibliotecas..."

        Thread {
            val results = PEAnalyzer.analyze(this, uri)

            val report = buildString {
                appendLine("ANÁLISE SUBDROID")
                appendLine("====================")
                appendLine("Arquivos encontrados: ${results.size}")
                appendLine()

                results.forEach {
                    appendLine(it.name)
                    appendLine("Arquitetura: ${it.architecture}")
                    appendLine("PE: ${it.machine}")
                    appendLine("Válido: ${if (it.valid) "Sim" else "Não"}")
                    appendLine()
                }

                val x86 = results.count { it.architecture.startsWith("x86") }
                val x64 = results.count { it.architecture.startsWith("x64") }
                val arm = results.count { it.architecture == "ARM64" }

                appendLine("RESUMO")
                appendLine("x86: $x86")
                appendLine("x64: $x64")
                appendLine("ARM64: $arm")
                appendLine()
                appendLine("A análise identifica arquiteturas, mas não converte os binários.")
            }

            runOnUiThread {
                status.text = "${results.size} arquivos analisados"
                showReport(report)
            }
        }.start()
    }

    private fun showReport(text: String) {
        AlertDialog.Builder(this)
            .setTitle("SubDroid")
            .setMessage(text)
            .setPositiveButton("OK", null)
            .show()
    }
}
