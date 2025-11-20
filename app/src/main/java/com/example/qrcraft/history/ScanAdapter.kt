//package com.example.qrcraft.history
//
//import android.content.ClipData
//import android.content.ClipboardManager
//import android.content.Context
//import android.content.Intent
//import android.net.Uri
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ImageButton
//import android.widget.ImageView
//import android.widget.TextView
//import androidx.core.content.FileProvider
//import androidx.recyclerview.widget.DiffUtil
//import androidx.recyclerview.widget.ListAdapter
//import androidx.recyclerview.widget.RecyclerView
//import com.bumptech.glide.Glide
//import com.example.qrcraft.R
//import com.example.qrcraft.data.ScanEntity
//import java.io.File
//
//class ScanAdapter(
//    private val context: Context,
//    private val onDelete: (ScanEntity) -> Unit
//) : ListAdapter<ScanEntity, ScanAdapter.ScanVH>(DiffCallback()) {
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScanVH {
//        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_scan, parent, false)
//        return ScanVH(v)
//    }
//
//    override fun onBindViewHolder(holder: ScanVH, position: Int) {
//        val item = getItem(position)
//        holder.bind(item)
//    }
//
//    inner class ScanVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        private val ivThumb: ImageView = itemView.findViewById(R.id.ivThumb)
//        private val tvText: TextView = itemView.findViewById(R.id.tvText)
//        private val btnShare: ImageButton = itemView.findViewById(R.id.btnShare)
//        private val btnCopy: ImageButton = itemView.findViewById(R.id.btnCopy)
//        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
//
//        fun bind(entity: ScanEntity) {
//            tvText.text = entity.text
//
//            // Load image using Glide from file path
//            Glide.with(context)
//                .load(File(entity.imagePath))
//                .centerCrop()
//                .into(ivThumb)
//
//            btnDelete.setOnClickListener {
//                onDelete(entity)
//            }
//
//            btnCopy.setOnClickListener {
//                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
//                val clip = ClipData.newPlainText("scan_text", entity.text)
//                cm.setPrimaryClip(clip)
//                android.widget.Toast.makeText(context, "Copied to clipboard", android.widget.Toast.LENGTH_SHORT).show()
//            }
//
//            btnShare.setOnClickListener {
//                try {
//                    val file = File(entity.imagePath)
//                    // Use FileProvider for sharing internal file
//                    val uri: Uri = FileProvider.getUriForFile(
//                        context,
//                        context.packageName + ".provider",
//                        file
//                    )
//                    val share = Intent(Intent.ACTION_SEND)
//                    share.type = "image/*"
//                    share.putExtra(Intent.EXTRA_STREAM, uri)
//                    share.putExtra(Intent.EXTRA_TEXT, entity.text)
//                    share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
//                    context.startActivity(Intent.createChooser(share, "Share scan"))
//                } catch (e: Exception) {
//                    android.widget.Toast.makeText(context, "Unable to share", android.widget.Toast.LENGTH_SHORT).show()
//                }
//            }
//        }
//    }
//
//    class DiffCallback : DiffUtil.ItemCallback<ScanEntity>() {
//        override fun areItemsTheSame(oldItem: ScanEntity, newItem: ScanEntity) = oldItem.id == newItem.id
//        override fun areContentsTheSame(oldItem: ScanEntity, newItem: ScanEntity) = oldItem == newItem
//    }
//}
