package com.ssandro.exploradorarchivos

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import com.ssandro.exploradorarchivos.databinding.ActivityFileViewerBinding
import java.io.BufferedReader
import java.io.File
import java.io.FileReader

class FileViewerActivity : BaseActivity() {

    private lateinit var binding: ActivityFileViewerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFileViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Habilitar botón de regreso en la barra de acción
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Obtener la ruta del archivo desde el intent
        val filePath = intent.getStringExtra("FILE_PATH")
        if (filePath != null) {
            val file = File(filePath)
            openFile(file)
            title = file.name
        } else {
            Toast.makeText(this, "Error: No se pudo abrir el archivo", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun openFile(file: File) {
        try {
            when {
                isImageFile(file) -> {
                    // Abrir como imagen
                    binding.imageView.visibility = View.VISIBLE
                    binding.textViewContent.visibility = View.GONE

                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    binding.imageView.setImageBitmap(bitmap)
                }
                isTextFile(file) -> {
                    // Abrir como texto
                    binding.imageView.visibility = View.GONE
                    binding.textViewContent.visibility = View.VISIBLE

                    val text = readTextFile(file)
                    binding.textViewContent.text = text
                }
                else -> {
                    // Formato no soportado
                    binding.imageView.visibility = View.GONE
                    binding.textViewContent.visibility = View.VISIBLE
                    binding.textViewContent.text = "Este tipo de archivo no puede ser visualizado"
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error al abrir el archivo: ${e.message}", Toast.LENGTH_SHORT).show()
            binding.textViewContent.text = "Error al abrir el archivo: ${e.message}"
        }
    }

    private fun isImageFile(file: File): Boolean {
        val name = file.name.lowercase()
        return name.endsWith(".jpg") || name.endsWith(".jpeg") ||
                name.endsWith(".png") || name.endsWith(".gif") ||
                name.endsWith(".bmp")
    }

    private fun isTextFile(file: File): Boolean {
        val name = file.name.lowercase()
        return name.endsWith(".txt") || name.endsWith(".log") ||
                name.endsWith(".json") || name.endsWith(".xml") ||
                name.endsWith(".html") || name.endsWith(".css") ||
                name.endsWith(".js") || name.endsWith(".md")
    }

    private fun readTextFile(file: File): String {
        return try {
            val reader = BufferedReader(FileReader(file))
            val stringBuilder = StringBuilder()
            var line: String?

            while (reader.readLine().also { line = it } != null) {
                stringBuilder.append(line)
                stringBuilder.append("\n")
            }

            reader.close()
            stringBuilder.toString()
        } catch (e: Exception) {
            "Error al leer el archivo: ${e.message}"
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}