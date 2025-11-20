//package com.example.qrcraft.util
//
//import android.content.Context
//import android.graphics.Bitmap
//import java.io.File
//import java.io.FileOutputStream
//import java.util.*
//
//object FileUtils {
//    // returns absolute path string
//    fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap, prefix: String = "scan"): String {
//        val filename = "$prefix-${UUID.randomUUID()}.jpg"
//        val dir = File(context.filesDir, "scans")
//        if (!dir.exists()) dir.mkdirs()
//        val file = File(dir, filename)
//        FileOutputStream(file).use { out ->
//            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
//            out.flush()
//        }
//        return file.absolutePath
//    }
//}
