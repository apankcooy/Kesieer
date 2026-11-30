package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "printer_settings")
data class PrinterSettingEntity(
    @PrimaryKey
    val id: Int = 1,
    
    @ColumnInfo(name = "printer_name")
    val printerName: String? = null,
    
    @ColumnInfo(name = "printer_address")
    val printerAddress: String? = null,
    
    @ColumnInfo(name = "paper_size")
    val paperSize: Int = 58, // 58mm or 80mm
    
    @ColumnInfo(name = "is_connected")
    val isConnected: Boolean = false,
    
    @ColumnInfo(name = "store_name")
    val storeName: String = "KEDAI MAMA AFNAN",
    
    @ColumnInfo(name = "store_description")
    val storeDescription: String = "Makanan Lezat & Sembako Murah Berkualitas",

    @ColumnInfo(name = "store_address")
    val storeAddress: String = "Jl. Raya Utama No. 12, Indonesia",
    
    @ColumnInfo(name = "store_phone")
    val storePhone: String = "0812-3456-7890",
    
    @ColumnInfo(name = "footer_message")
    val footerMessage: String = "Terima kasih sudah belanja di Kedai Mama Afnan",

    @ColumnInfo(name = "store_logo_uri")
    val storeLogoUri: String? = null,

    @ColumnInfo(name = "store_logo_preset")
    val storeLogoPreset: String = "storefront"
)
