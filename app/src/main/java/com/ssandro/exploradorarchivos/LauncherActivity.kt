package com.ssandro.exploradorarchivos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.ssandro.exploradorarchivos.databinding.ActivityLauncherBinding

class LauncherActivity : BaseActivity() {

    private lateinit var binding: ActivityLauncherBinding
    private val PERMISSION_REQUEST_CODE = 123
    private val MANAGE_STORAGE_PERMISSION_REQUEST = 456

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLauncherBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // El título de la actividad se actualizará al nombre de la app por defecto

        setupThemeSelector()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        // Verificar permisos cada vez que la actividad se reanuda (por si el usuario los habilita en Settings)
        updatePermissionStatus()
    }

    private fun setupListeners() {
        binding.btnEnterExplorer.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        // Si los permisos no están concedidos, hacer que el botón intente pedirlos
        binding.tvPermissionStatus.setOnClickListener {
            if (!checkPermissions()) {
                requestPermissions()
            }
        }
    }

    /**
     * Configura el Spinner para la selección de tema
     */
    private fun setupThemeSelector() {
        val themeManager = ThemeManager.getInstance(this)
        val themes = listOf("Predeterminado", "Guinda", "Azul") // Nombres de los temas

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, themes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerThemeSelector.adapter = adapter

        // Seleccionar el tema actual
        binding.spinnerThemeSelector.setSelection(themeManager.getCurrentTheme())

        binding.spinnerThemeSelector.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                // position 0 -> THEME_DEFAULT, 1 -> THEME_GUINDA, 2 -> THEME_AZUL
                changeTheme(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // No hacer nada
            }
        }
    }

    /**
     * Verifica si se tienen los permisos necesarios.
     */
    private fun checkPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ (API 30+)
            Environment.isExternalStorageManager()
        } else {
            // Android 10- (API 29-)
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Solicita los permisos necesarios.
     */
    private fun requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Abrir la pantalla de configuración para "Acceso a todos los archivos"
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            intent.data = android.net.Uri.parse("package:${applicationContext.packageName}")
            startActivityForResult(intent, MANAGE_STORAGE_PERMISSION_REQUEST)
        } else {
            // Solicitar READ_EXTERNAL_STORAGE
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                PERMISSION_REQUEST_CODE
            )
        }
    }

    /**
     * Actualiza el estado visual de los permisos y la habilitación del botón.
     */
    private fun updatePermissionStatus() {
        val hasPermissions = checkPermissions()
        binding.btnEnterExplorer.isEnabled = hasPermissions

        if (hasPermissions) {
            binding.tvPermissionStatus.text = "Estado de Permisos: Concedidos"
            // Opcional: Ocultar el estado de permisos si ya están concedidos
            // binding.tvPermissionStatus.visibility = View.GONE
        } else {
            binding.tvPermissionStatus.text = "Estado de Permisos: NO Concedidos. Toca para solicitar."
            // Mostrar un Toast la primera vez que se lanza si no hay permisos
            if (!isFinishing) {
                Toast.makeText(this, "Permiso de almacenamiento requerido", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            updatePermissionStatus()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == MANAGE_STORAGE_PERMISSION_REQUEST) {
            updatePermissionStatus()
        }
    }
}
