//package com.example.qrcraft.history
//
//import android.app.Application
//import androidx.lifecycle.AndroidViewModel
//import androidx.lifecycle.LiveData
//import androidx.lifecycle.viewModelScope
//import com.example.qrcraft.data.AppDatabase
//import com.example.qrcraft.data.ScanEntity
//import com.example.qrcraft.data.ScanRepository
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//
//class ScanViewModel(application: Application) : AndroidViewModel(application) {
//    private val repo: ScanRepository
//    val allScans: LiveData<List<ScanEntity>>
//
//    init {
//        val db = AppDatabase.getInstance(application)
//        repo = ScanRepository(db.scanDao())
//        allScans = repo.getAllScans()
//    }
//
//    fun insert(scan: ScanEntity) = viewModelScope.launch(Dispatchers.IO) { repo.insert(scan) }
//    fun delete(scan: ScanEntity) = viewModelScope.launch(Dispatchers.IO) {
//        // remove file first
//        try {
//            val f = java.io.File(scan.imagePath)
//            if (f.exists()) f.delete()
//        } catch (e: Exception) { /* ignore */ }
//        repo.delete(scan)
//    }
//}
