package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "selling_price")
    val sellingPrice: Long,
    
    @ColumnInfo(name = "cost_price")
    val costPrice: Long = 0,
    
    @ColumnInfo(name = "stock")
    val stock: Int = 0,
    
    @ColumnInfo(name = "unit")
    val unit: String = "Pcs",
    
    @ColumnInfo(name = "category")
    val category: String = "Makanan",
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
