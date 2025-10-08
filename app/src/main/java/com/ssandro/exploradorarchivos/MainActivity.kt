package com.ssandro.exploradorarchivos


import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssandro.exploradorarchivos.databinding.ActivityMainBinding
import java.io.File

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: FileListAdapter
    private lateinit var currentDirectory: File

    // NOTA: Los códigos de solicitud de permisos y la lógica de permisos se movieron a LauncherActivity.

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Habilitar el botón de regreso de la barra de acción para volver al Launcher
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Explorador de Archivos"

        // La lógica de inicialización ahora asume que ya tenemos permisos.
        initializeFileExplorer()

        // Configurar botón para ir hacia atrás (en la interfaz, no la barra de acción)
        binding.btnBack.setOnClickListener {
            navigateUp()
        }

        // Quitar la lógica del menú de opciones, ya que el selector de temas se movió al Launcher
        // Nota: Si quieres mantener otras opciones en el menú, debes mantener el onCreateOptionsMenu.
        // Lo eliminaré por ahora ya que solo contenía lógica de temas.
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        // Eliminada la lógica de cambio de tema del menú de opciones
        return super.onOptionsItemSelected(item)
    }

    private fun initializeFileExplorer() {
        // Comenzar con el directorio principal del almacenamiento interno
        currentDirectory = Environment.getExternalStorageDirectory()

        // Inicializar RecyclerView y adaptador
        adapter = FileListAdapter(mutableListOf()) { file ->
            if (file.isDirectory) {
                // Si es un directorio, navegar a él
                navigateTo(file)
            } else {
                // Si es un archivo, abrirlo
                openFile(file)
            }
        }

        binding.recyclerViewFiles.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewFiles.adapter = adapter

        // Mostrar los archivos en el directorio actual
        loadFiles(currentDirectory)
        updatePathDisplay()
    }

    private fun loadFiles(directory: File) {
        val files = directory.listFiles()

        // Limpiar la lista actual
        adapter.files.clear()

        if (files != null) {
            // Primero agregar directorios, luego archivos (ordenados alfabéticamente)
            val sortedFiles = files.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
            adapter.files.addAll(sortedFiles)
        }

        adapter.notifyDataSetChanged()

        // Mostrar mensaje si no hay archivos
        if (adapter.files.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
        } else {
            binding.tvEmpty.visibility = View.GONE
        }
    }

    private fun navigateTo(directory: File) {
        currentDirectory = directory
        loadFiles(currentDirectory)
        updatePathDisplay()
    }

    private fun navigateUp() {
        val parentFile = currentDirectory.parentFile
        if (parentFile != null && parentFile.canRead()) {
            navigateTo(parentFile)
        } else {
            Toast.makeText(this, "Ya estás en el directorio raíz", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updatePathDisplay() {
        binding.tvCurrentPath.text = currentDirectory.absolutePath
    }

    private fun openFile(file: File) {
        val intent = Intent(this, FileViewerActivity::class.java)
        intent.putExtra("FILE_PATH", file.absolutePath)
        startActivity(intent)
    }
}
