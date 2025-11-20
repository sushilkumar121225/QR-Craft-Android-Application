//package com.example.qrcraft.data
//
//import androidx.lifecycle.LiveData
//import androidx.room.*
//
//@Dao
//interface ScanDao {
//    @Query("SELECT * FROM scans ORDER BY timestamp DESC")
//    fun getAllScans(): LiveData<List<ScanEntity>>
//
//    @Insert(onConflict = OnConflictStrategy.REPLACE)
//    suspend fun insert(scan: ScanEntity): Long
//
//    @Delete
//    suspend fun delete(scan: ScanEntity)
//
//    @Query("DELETE FROM scans")
//    suspend fun deleteAll()
//}
