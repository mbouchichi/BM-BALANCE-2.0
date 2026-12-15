package com.bm.balance.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AdvanceDao {
    @Query("SELECT * FROM advances ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<AdvanceEntity>>

    @Query("SELECT * FROM advances ORDER BY dateIso DESC, id DESC")
    suspend fun getAll(): List<AdvanceEntity>

    @Query("SELECT * FROM advances WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AdvanceEntity?

    @Query("SELECT * FROM advances WHERE LOWER(TRIM(ref)) = LOWER(TRIM(:ref)) AND id != :excludeId LIMIT 1")
    suspend fun findByRefExcluding(ref: String, excludeId: Long): AdvanceEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(advance: AdvanceEntity): Long

    @Update
    suspend fun update(advance: AdvanceEntity)

    @Delete
    suspend fun delete(advance: AdvanceEntity)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY dateIso DESC, id DESC")
    suspend fun getAll(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("UPDATE expenses SET categoryKey = :fallbackKey WHERE categoryKey = :removedKey")
    suspend fun reassignCategory(removedKey: String, fallbackKey: String)

    @Query("DELETE FROM expenses WHERE deletedAt IS NOT NULL AND deletedAt < :cutoffMillis")
    suspend fun purgeOldTrash(cutoffMillis: Long)
}

@Dao
interface SettlementDao {
    @Query("SELECT * FROM settlements ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<SettlementTxEntity>>

    @Query("SELECT * FROM settlements ORDER BY dateIso DESC, id DESC")
    suspend fun getAll(): List<SettlementTxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tx: SettlementTxEntity): Long

    @Delete
    suspend fun delete(tx: SettlementTxEntity)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, label ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, label ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Delete
    suspend fun delete(category: CategoryEntity)
}

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun observeAll(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients ORDER BY name ASC")
    suspend fun getAll(): List<ClientEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(client: ClientEntity): Long

    @Update
    suspend fun update(client: ClientEntity)

    @Delete
    suspend fun delete(client: ClientEntity)
}
