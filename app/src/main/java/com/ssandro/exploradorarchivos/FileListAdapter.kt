package com.ssandro.exploradorarchivos

import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FileListAdapter(
    val files: MutableList<File>,
    private val onItemClick: (File) -> Unit
) : RecyclerView.Adapter<FileListAdapter.FileViewHolder>() {

    class FileViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivIcon: ImageView = itemView.findViewById(R.id.ivFileIcon)
        val tvFileName: TextView = itemView.findViewById(R.id.tvFileName)
        val tvFileDetails: TextView = itemView.findViewById(R.id.tvFileDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_file, parent, false)
        return FileViewHolder(view)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val file = files[position]
        val context = holder.itemView.context

        holder.tvFileName.text = file.name

        // Obtener el color del tema actual para los iconos
        val typedValue = TypedValue()
        val theme = context.theme

        // Configurar icono según tipo de archivo
        if (file.isDirectory) {
            holder.ivIcon.setImageResource(R.drawable.ic_folder)
            // Aplicar tinte según el tema si el atributo está definido
            if (theme.resolveAttribute(R.attr.folderIconTint, typedValue, true)) {
                holder.ivIcon.setColorFilter(typedValue.data)
            }
            holder.tvFileDetails.text = "${getItemCount(file)} elementos"
        } else {
            // Determinar icono según extensión
            val icon = when {
                file.extension.equals("jpg", true) ||
                        file.extension.equals("jpeg", true) ||
                        file.extension.equals("png", true) ||
                        file.extension.equals("gif", true) -> R.drawable.ic_image
                file.extension.equals("txt", true) ||
                        file.extension.equals("pdf", true) ||
                        file.extension.equals("doc", true) ||
                        file.extension.equals("docx", true) -> R.drawable.ic_document
                else -> R.drawable.ic_file
            }

            holder.ivIcon.setImageResource(icon)

            // Aplicar tinte según el tema
            if (theme.resolveAttribute(R.attr.fileIconTint, typedValue, true)) {
                holder.ivIcon.setColorFilter(typedValue.data)
            }

            // Mostrar tamaño y fecha de modificación
            val sizeStr = formatFileSize(file.length())
            val dateStr = formatDate(file.lastModified())
            holder.tvFileDetails.text = "$sizeStr - $dateStr"
        }

        // Configurar click listener
        holder.itemView.setOnClickListener {
            onItemClick(file)
        }
    }

    override fun getItemCount(): Int = files.size

    private fun getItemCount(directory: File): Int {
        val files = directory.listFiles()
        return files?.size ?: 0
    }

    private fun formatFileSize(size: Long): String {
        if (size <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(size.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format("%.1f %s", size / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}