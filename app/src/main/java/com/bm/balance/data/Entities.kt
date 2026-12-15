package com.bm.balance.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "advances",
    indices = [Index(value = ["ref"], unique = true)]
)
data class AdvanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ref: String,
    val amount: Double,
    val dateIso: String,
    val status: String = "open", // "open" | "closed"
    val theme: String = "sapphire", // "sapphire" | "titanium"
    val bonPhotoPath: String? = null
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val advanceId: Long,
    val dateIso: String,
    val categoryKey: String,
    val amount: Double,
    val clientName: String = "",
    val motif: String = "",
    val hasTicket: Boolean = true,
    val receiptPhotoPath: String? = null,
    val deletedAt: Long? = null
)

@Entity(tableName = "settlements")
data class SettlementTxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val advanceId: Long,
    val type: String, // "restitution" | "reimbursement"
    val amount: Double,
    val dateIso: String,
    val mode: String = "Espèces",
    val notes: String = ""
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val key: String,
    val label: String,
    val icon: String,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "clients",
    indices = [Index(value = ["name"], unique = true)]
)
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)
