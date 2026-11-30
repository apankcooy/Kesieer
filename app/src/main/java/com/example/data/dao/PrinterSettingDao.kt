package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PrinterSettingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrinterSettingDao {
    @Query("SELECT * FROM printer_settings WHERE id = 1 LIMIT 1")
    fun getPrinterSetting(): Flow<PrinterSettingEntity?>

    @Query("SELECT * FROM printer_settings WHERE id = 1 LIMIT 1")
    suspend fun getPrinterSettingDirect(): PrinterSettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(setting: PrinterSettingEntity)

    @Update
    suspend fun update(setting: PrinterSettingEntity)
}
