package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "transaction_number")
    val transactionNumber: String,
    
    @ColumnInfo(name = "customer_name")
    val customerName: String = "Pelanggan Umum",
    
    @ColumnInfo(name = "transaction_date")
    val transactionDate: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "subtotal")
    val subtotal: Long,
    
    @ColumnInfo(name = "discount")
    val discount: Long = 0,
    
    @ColumnInfo(name = "shipping_fee")
    val shippingFee: Long = 0,
    
    @ColumnInfo(name = "total")
    val total: Long,
    
    @ColumnInfo(name = "payment")
    val payment: Long,
    
    @ColumnInfo(name = "change")
    val change: Long,
    
    @ColumnInfo(name = "payment_method")
    val paymentMethod: String = "Tunai",
    
    @ColumnInfo(name = "notes")
    val notes: String = ""
)
